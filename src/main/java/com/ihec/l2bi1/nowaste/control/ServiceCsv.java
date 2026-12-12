package com.ihec.l2bi1.nowaste.control;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Locale;

import com.ihec.l2bi1.nowaste.models.Association;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Exportable;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.PanierFlash;
import com.ihec.l2bi1.nowaste.models.PanierGratuit;
import com.ihec.l2bi1.nowaste.models.PanierReduit;
import com.ihec.l2bi1.nowaste.models.Produit;
import com.ihec.l2bi1.nowaste.models.Recycleur;
import com.ihec.l2bi1.nowaste.models.Reservation;
import com.ihec.l2bi1.nowaste.models.User;

/**
 * Lecture et ecriture des fichiers CSV de donnees et export du bilan d'impact.
 *
 * Regle generale (BNF3) : un fichier absent ou une ligne illisible ne fait jamais planter l'application.
 * Un fichier absent donne une liste vide, une ligne illisible est ignoree et signalee sur System.err.
 *
 * Ordre de chargement obligatoire : utilisateurs, puis paniers (ils referencent les commercants),
 * puis reservations (elles referencent les beneficiaires et les paniers).
 */
public class ServiceCsv {

    private static final String EN_TETE_EXPORT = "Date;Commerce;Type;Poids;Prix;Economie;CO2;Points";

    private static final String EN_TETE_UTILISATEURS =
            "type;id;pseudo;motDePasse;nomCommerce;adresse;points;economies;absences;kgSauves;co2Evite;nbPaniers;dateFinSuspension";
    private static final String EN_TETE_PANIERS =
            "id;idCommercant;type;prixInitial;statut;heureLimite;datePublication;tauxRemise;produits";
    private static final String EN_TETE_RESERVATIONS =
            "id;idUtilisateur;idPanier;dateReservation;dateLimiteRetrait;statut;codeRetrait;prixPaye;dateRetrait";

    private String dossierDonnees;

    public ServiceCsv(String dossierDonnees) {
        if (dossierDonnees == null || dossierDonnees.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du dossier ne peut pas etre vide.");
        }
        this.dossierDonnees = dossierDonnees;
    }

    // ------------------------------------------------------------------ Utilisateurs

    public ArrayList<User> chargerUtilisateurs() {
        ArrayList<User> users = new ArrayList<>();
        for (String ligne : lireFichier(fichier("utilisateurs.csv"))) {
            try {
                String[] c = ligne.split(";", -1);
                if (c.length < 4) {
                    throw new IllegalArgumentException("Nombre de colonnes insuffisant");
                }
                String type = c[0].trim().toUpperCase(Locale.ROOT);
                int id = Integer.parseInt(c[1].trim());
                String pseudo = c[2].trim();
                String motDePasse = c[3]; // pas de trim : un mot de passe peut contenir des espaces

                User user;
                switch (type) {
                    case "CLIENT" -> {
                        Client client = new Client(id, pseudo, motDePasse);
                        client.setPoints(parseInt(colonne(c, 6), 0));
                        client.setEconomies(parseDouble(colonne(c, 7), 0.0));
                        user = client;
                    }
                    case "COMMERCANT" -> user = new Commercant(id, pseudo, motDePasse,
                            colonne(c, 4).trim(), colonne(c, 5).trim());
                    case "ASSOCIATION" -> user = new Association(id, pseudo, motDePasse);
                    case "RECYCLEUR" -> user = new Recycleur(id, pseudo, motDePasse);
                    default -> throw new IllegalArgumentException("Role inconnu : " + type);
                }

                // Impact et suspension : communs a tous les beneficiaires
                if (user instanceof Beneficiaire beneficiaire) {
                    beneficiaire.setAbsences(parseInt(colonne(c, 8), 0));
                    beneficiaire.setKgSauves(parseDouble(colonne(c, 9), 0.0));
                    beneficiaire.setCo2Evite(parseDouble(colonne(c, 10), 0.0));
                    beneficiaire.setNbPaniers(parseInt(colonne(c, 11), 0));
                    beneficiaire.setDateFinSuspension(parseDateTime(colonne(c, 12)));
                }
                users.add(user);
            } catch (Exception e) {
                signaler("utilisateurs.csv", ligne, e);
            }
        }
        return users;
    }

    public void sauvegarderUtilisateurs(ArrayList<User> users) {
        ArrayList<String> lignes = new ArrayList<>();
        lignes.add(EN_TETE_UTILISATEURS);

        if (users != null) {
            for (User u : users) {
                if (u == null) {
                    continue;
                }
                String nomCommerce = "";
                String adresse = "";
                String points = "";
                String economies = "";
                String absences = "";
                String kgSauves = "";
                String co2Evite = "";
                String nbPaniers = "";
                String dateFinSuspension = "";

                if (u instanceof Commercant commercant) {
                    nomCommerce = nettoyer(commercant.getNomCommerce());
                    adresse = nettoyer(commercant.getAdresse());
                }
                if (u instanceof Client client) {
                    points = String.valueOf(client.getPoints() != null ? client.getPoints() : 0);
                    economies = nombre(client.getEconomies());
                }
                if (u instanceof Beneficiaire b) {
                    absences = String.valueOf(b.getAbsences() != null ? b.getAbsences() : 0);
                    kgSauves = nombre(b.getKgSauves());
                    co2Evite = nombre(b.getCo2Evite());
                    nbPaniers = String.valueOf(b.getNbPaniers() != null ? b.getNbPaniers() : 0);
                    dateFinSuspension = dateTexte(b.getDateFinSuspension());
                }

                // Le role vient de la methode polymorphe getRoleLibelle() (Client, Association, Recycleur, Commercant)
                lignes.add(u.getRoleLibelle().toUpperCase(Locale.ROOT) + ";" + u.getId() + ";"
                        + nettoyer(u.getPseudo()) + ";" + nettoyer(u.getMotDePasse()) + ";"
                        + nomCommerce + ";" + adresse + ";" + points + ";" + economies + ";"
                        + absences + ";" + kgSauves + ";" + co2Evite + ";" + nbPaniers + ";" + dateFinSuspension);
            }
        }
        ecrireFichier(fichier("utilisateurs.csv"), lignes);
    }

    // ------------------------------------------------------------------ Paniers

    public ArrayList<Panier> chargerPaniers(ArrayList<User> users) {
        ArrayList<Panier> paniers = new ArrayList<>();

        for (String ligne : lireFichier(fichier("paniers.csv"))) {
            try {
                String[] c = ligne.split(";", -1);
                if (c.length < 6) {
                    throw new IllegalArgumentException("Nombre de colonnes insuffisant");
                }
                int id = Integer.parseInt(c[0].trim());
                int idCommercant = Integer.parseInt(c[1].trim());
                String type = c[2].trim().toUpperCase(Locale.ROOT);
                double prixInitial = parseDouble(c[3], 0.0);
                String statut = c[4].trim();
                LocalDateTime heureLimite = parseDateTime(c[5]);
                LocalDateTime datePublication = parseDateTime(colonne(c, 6));
                double tauxRemise = parseDouble(colonne(c, 7), 0.0);

                if (!(chercherUser(users, idCommercant) instanceof Commercant commercant)) {
                    throw new IllegalArgumentException("commercant " + idCommercant + " introuvable");
                }

                Panier panier;
                switch (type) {
                    case "GRATUIT" -> panier = new PanierGratuit(id, commercant, prixInitial, heureLimite, datePublication);
                    case "FLASH" -> panier = new PanierFlash(id, commercant, prixInitial, heureLimite, datePublication, tauxRemise);
                    case "REDUIT" -> panier = new PanierReduit(id, commercant, prixInitial, heureLimite, datePublication, tauxRemise);
                    default -> throw new IllegalArgumentException("Type de panier inconnu : " + type);
                }
                if (!statut.isEmpty()) {
                    panier.setStatut(statut);
                }
                panier.setProduits(chargerProduits(colonne(c, 8)));
                paniers.add(panier);
            } catch (Exception e) {
                signaler("paniers.csv", ligne, e);
            }
        }
        return paniers;
    }

    public void sauvegarderPaniers(ArrayList<Panier> paniers) {
        ArrayList<String> lignes = new ArrayList<>();
        lignes.add(EN_TETE_PANIERS);

        if (paniers != null) {
            for (Panier p : paniers) {
                if (p == null || p.getCommercant() == null) {
                    continue;
                }
                // PanierFlash herite de PanierReduit : on le teste en premier
                String type = p instanceof PanierGratuit ? "GRATUIT"
                        : p instanceof PanierFlash ? "FLASH"
                        : p instanceof PanierReduit ? "REDUIT"
                        : "PANIER";
                double tauxRemise = p instanceof PanierReduit r && r.getTauxRemise() != null
                        ? r.getTauxRemise() : 0.0;

                StringBuilder produits = new StringBuilder();
                if (p.getProduits() != null) {
                    for (Produit pr : p.getProduits()) {
                        if (pr == null) {
                            continue;
                        }
                        if (produits.length() > 0) {
                            produits.append("#");
                        }
                        produits.append(nettoyerProduit(pr.getNom())).append(":")
                                .append(pr.getQuantite() != null ? pr.getQuantite() : 1).append(":")
                                .append(nombre(pr.getPoidsKg())).append(":")
                                .append(pr.getDatePeremption() != null ? pr.getDatePeremption() : "");
                    }
                }

                lignes.add(p.getId() + ";" + p.getCommercant().getId() + ";" + type + ";"
                        + nombre(p.getPrixInitial()) + ";" + nettoyer(p.getStatut()) + ";"
                        + dateTexte(p.getHeureLimite()) + ";" + dateTexte(p.getDatePublication()) + ";"
                        + nombre(tauxRemise) + ";" + produits);
            }
        }
        ecrireFichier(fichier("paniers.csv"), lignes);
    }

    // ------------------------------------------------------------------ Reservations

    public ArrayList<Reservation> chargerReservations(ArrayList<User> users, ArrayList<Panier> paniers) {
        ArrayList<Reservation> reservations = new ArrayList<>();

        for (String ligne : lireFichier(fichier("reservations.csv"))) {
            try {
                String[] c = ligne.split(";", -1);
                if (c.length < 6) {
                    throw new IllegalArgumentException("Nombre de colonnes insuffisant");
                }
                int id = Integer.parseInt(c[0].trim());
                int idUser = Integer.parseInt(c[1].trim());
                int idPanier = Integer.parseInt(c[2].trim());
                LocalDateTime dateReservation = parseDateTime(c[3]);

                LocalDateTime dateLimite;
                String statut;
                String code;
                double prixPaye;
                if (c.length >= 8) {
                    dateLimite = parseDateTime(c[4]);
                    statut = c[5].trim();
                    code = c[6].trim();
                    prixPaye = parseDouble(c[7], 0.0);
                } else { // ancien format sans date limite ni prix
                    dateLimite = dateReservation;
                    statut = c[4].trim();
                    code = c[5].trim();
                    prixPaye = 0.0;
                }

                Panier panier = chercherPanier(paniers, idPanier);
                if (!(chercherUser(users, idUser) instanceof Beneficiaire beneficiaire) || panier == null) {
                    throw new IllegalArgumentException("utilisateur ou panier introuvable");
                }
                Reservation reservation = new Reservation(id, beneficiaire, panier,
                        dateReservation, dateLimite, code, prixPaye);
                if (!statut.isEmpty()) {
                    reservation.setStatut(statut);
                }
                reservation.setDateRetrait(parseDateTime(colonne(c, 8)));
                reservations.add(reservation);
            } catch (Exception e) {
                signaler("reservations.csv", ligne, e);
            }
        }
        return reservations;
    }

    public void sauvegarderReservations(ArrayList<Reservation> reservations) {
        ArrayList<String> lignes = new ArrayList<>();
        lignes.add(EN_TETE_RESERVATIONS);

        if (reservations != null) {
            for (Reservation r : reservations) {
                if (r == null || r.getBeneficiaire() == null || r.getPanier() == null) {
                    continue;
                }
                lignes.add(r.getId() + ";" + r.getBeneficiaire().getId() + ";" + r.getPanier().getId() + ";"
                        + dateTexte(r.getDateReservation()) + ";" + dateTexte(r.getDateLimiteRetrait()) + ";"
                        + nettoyer(r.getStatut()) + ";" + nettoyer(r.getCodeRetrait()) + ";"
                        + nombre(r.getPrixPaye()) + ";" + dateTexte(r.getDateRetrait()));
            }
        }
        ecrireFichier(fichier("reservations.csv"), lignes);
    }

    // ------------------------------------------------------------------ Export du bilan

    public void exporterBilan(ArrayList<Exportable> lignes, String chemin) {
        if (chemin == null || chemin.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier d'export ne peut pas etre vide.");
        }
        try (PrintWriter pw = new PrintWriter(chemin, StandardCharsets.UTF_8)) {
            pw.println(EN_TETE_EXPORT);
            if (lignes != null) {
                for (Exportable ligne : lignes) {
                    if (ligne != null) {
                        pw.println(ligne.toCsv());
                    }
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Erreur pendant l'export du bilan", e);
        }
    }

    // ------------------------------------------------------------------ Lecture / ecriture de fichiers

    private String fichier(String nom) {
        return new File(this.dossierDonnees, nom).getPath();
    }

    /** Retourne les lignes de donnees (sans l'en-tete). Fichier absent ou illisible : liste vide. */
    private ArrayList<String> lireFichier(String chemin) {
        ArrayList<String> lignes = new ArrayList<>();
        File f = new File(chemin);
        if (!f.exists()) {
            return lignes; // premier lancement : rien a charger
        }
        try {
            ArrayList<String> toutes = new ArrayList<>(Files.readAllLines(f.toPath(), StandardCharsets.UTF_8));
            for (int i = 1; i < toutes.size(); i++) { // la ligne 0 est l'en-tete
                if (!toutes.get(i).trim().isEmpty()) {
                    lignes.add(toutes.get(i));
                }
            }
        } catch (IOException e) {
            System.err.println("Fichier " + chemin + " illisible, il est ignore : " + e.getMessage());
            lignes.clear();
        }
        return lignes;
    }

    /** Ecrit dans un fichier temporaire puis le renomme : une coupure pendant l'ecriture ne detruit pas l'ancien fichier. */
    private void ecrireFichier(String chemin, ArrayList<String> lignes) {
        try {
            File dossier = new File(this.dossierDonnees);
            if (!dossier.exists() && !dossier.mkdirs()) {
                throw new IOException("Impossible de creer le dossier " + this.dossierDonnees);
            }
            Path cible = new File(chemin).toPath();
            Path temporaire = new File(chemin + ".tmp").toPath();
            try (PrintWriter pw = new PrintWriter(temporaire.toFile(), StandardCharsets.UTF_8)) {
                for (String ligne : lignes) {
                    pw.println(ligne);
                }
            }
            Files.move(temporaire, cible, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erreur pendant la sauvegarde de " + chemin, e);
        }
    }

    private void signaler(String fichier, String ligne, Exception e) {
        System.err.println("[" + fichier + "] ligne ignoree (" + e.getMessage() + ") : " + ligne);
    }

    // ------------------------------------------------------------------ Recherche d'objets par identifiant

    private User chercherUser(ArrayList<User> users, int id) {
        if (users == null) {
            return null;
        }
        for (User u : users) {
            if (u != null && u.getId() != null && u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    private Panier chercherPanier(ArrayList<Panier> paniers, int id) {
        if (paniers == null) {
            return null;
        }
        for (Panier p : paniers) {
            if (p != null && p.getId() != null && p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ Produits : nom:quantite:poids:peremption separes par #

    private ArrayList<Produit> chargerProduits(String texte) {
        ArrayList<Produit> produits = new ArrayList<>();
        if (texte == null || texte.trim().isEmpty()) {
            return produits;
        }
        for (String element : texte.split("#")) {
            try {
                String[] p = element.split(":", -1);
                if (p.length < 3) {
                    continue;
                }
                String nom = p[0];
                int quantite = p.length >= 4 ? parseInt(p[1], 1) : 1;
                String poidsTexte = p.length >= 4 ? p[2] : p[1];
                LocalDate datePeremption = p.length >= 4 && !p[3].trim().isEmpty()
                        ? LocalDate.parse(p[3].trim()) : null;
                produits.add(new Produit(nom, quantite, parseDouble(poidsTexte, 0.0), datePeremption));
            } catch (Exception e) {
                System.err.println("[paniers.csv] produit ignore (" + e.getMessage() + ") : " + element);
            }
        }
        return produits;
    }

    // ------------------------------------------------------------------ Conversions texte <-> valeurs

    private String colonne(String[] colonnes, int index) {
        return index < colonnes.length ? colonnes[index] : "";
    }

    /** Une date vide ou "null" donne null ; un format invalide leve une exception (la ligne sera ignoree). */
    private LocalDateTime parseDateTime(String texte) {
        if (texte == null || texte.trim().isEmpty() || "null".equals(texte.trim())) {
            return null;
        }
        return LocalDateTime.parse(texte.trim());
    }

    private String dateTexte(LocalDateTime date) {
        return date != null ? date.toString() : "";
    }

    private double parseDouble(String texte, double defaut) {
        if (texte == null || texte.trim().isEmpty()) {
            return defaut;
        }
        try {
            return Double.parseDouble(texte.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return defaut;
        }
    }

    private int parseInt(String texte, int defaut) {
        if (texte == null || texte.trim().isEmpty()) {
            return defaut;
        }
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            return defaut;
        }
    }

    /** Nombre ecrit avec une virgule decimale (lisible dans Excel), comme dans le fichier d'export. */
    private String nombre(Double valeur) {
        if (valeur == null) {
            return "0";
        }
        return String.valueOf(valeur).replace(".", ",");
    }

    /**
     * Neutralise les caracteres qui casseraient le format : le separateur de colonnes et les sauts de ligne.
     * Les autres caracteres (':' et '#' compris) sont conserves : un mot de passe doit etre relu a l'identique.
     */
    private String nettoyer(String texte) {
        if (texte == null) {
            return "";
        }
        return texte.replace(";", ",").replace("\n", " ").replace("\r", " ");
    }

    /** Pour les noms de produits : ':' et '#' servent de separateurs a l'interieur de la colonne produits. */
    private String nettoyerProduit(String texte) {
        return nettoyer(texte).replace("#", "-").replace(":", "-");
    }

    public String getDossierDonnees() { return dossierDonnees; }
    public void setDossierDonnees(String dossierDonnees) {
        if (dossierDonnees == null || dossierDonnees.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du dossier ne peut pas etre vide.");
        }
        this.dossierDonnees = dossierDonnees;
    }
    public static String getEnTeteExport() { return EN_TETE_EXPORT; }
}
