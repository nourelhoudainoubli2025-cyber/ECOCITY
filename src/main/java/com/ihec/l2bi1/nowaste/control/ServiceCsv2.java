package com.ihec.l2bi1.nowaste.control;

import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

import com.ihec.l2bi1.nowaste.model.*;

public class ServiceCsv {
    private static final String DOSSIER = "data";
    private static final String FICHIER_USERS = "data/utilisateurs.csv";
    private static final String FICHIER_PANIERS = "data/paniers.csv";
    private static final String FICHIER_RESERVATIONS = "data/reservations.csv";

    public ArrayList<User> chargerUtilisateurs() {
        ArrayList<User> users = new ArrayList<User>();
        ArrayList<String> lignes = lireFichier(FICHIER_USERS);

        for (int i = 0; i < lignes.size(); i++) {
            try {
                String[] c = lignes.get(i).split(";");
                String type = c[0];
                int id = Integer.parseInt(c[1]);
                String nom = c[2];
                String email = c[3];
                String mdp = c[4];
                String adresse = c[5];
                int points = Integer.parseInt(c[6]);

                if (type.equals("CLIENT")) {
                    users.add(new Client(id, nom, email, mdp, points));}
                else if (type.equals("COMMERCANT")) {
                    users.add(new Commercant(id, nom, email, mdp, adresse));}
                else if (type.equals("ASSOCIATION")) {
                    users.add(new Association(id, nom, email, mdp, points));}
                else if (type.equals("RECYCLEUR")) {
                    users.add(new Recycleur(id, nom, email, mdp));}}
            catch (Exception e) {
                System.out.println("Ligne utilisateur ignorée : " + lignes.get(i));}
        }
        return users;
    }

    public void sauvegarderUtilisateurs(ArrayList<User> users) {
        ArrayList<String> lignes = new ArrayList<String>();
        lignes.add("type;id;nom;email;motDePasse;adresse;points");

        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            String type = "";
            String adresse = "";
            int points = 0;

            if (u instanceof Client) {
                type = "CLIENT";
                Client c = (Client) u;
                points = c.getPoints();}
            else if (u instanceof Commercant) {
                type = "COMMERCANT";
                Commercant c = (Commercant) u;
                adresse = c.getAdresse();}
            else if (u instanceof Association) {
                type = "ASSOCIATION";
                Association a = (Association) u;
                points = a.getPoints();}
            else if (u instanceof Recycleur) {
                type = "RECYCLEUR";}

            lignes.add(type + ";" + u.getId() + ";" + nettoyer(u.getNom()) + ";"
                    + nettoyer(u.getEmail()) + ";" + nettoyer(u.getMotDePasse()) + ";"
                    + nettoyer(adresse) + ";" + points);
        }
        ecrireFichier(FICHIER_USERS, lignes);
    }



    public ArrayList<Panier> chargerPaniers(ArrayList<User> users) {
        ArrayList<Panier> paniers = new ArrayList<Panier>();
        ArrayList<String> lignes = lireFichier(FICHIER_PANIERS);

        for (int i = 0; i < lignes.size(); i++) {
            try {
                String[] c = lignes.get(i).split(";");
                int id = Integer.parseInt(c[0]);
                int idCommercant = Integer.parseInt(c[1]);
                String type = c[2];
                double prix = Double.parseDouble(c[3]);
                String statut = c[4];
                LocalDateTime dateLimite = LocalDateTime.parse(c[5]);

                User u = chercherUser(users, idCommercant);

                if (u instanceof Commercant) {
                    Commercant commercant = (Commercant) u;

                    ArrayList<Produit> produits = new ArrayList<Produit>();
                    if (c.length > 6) {
                        String[] listeProduits = c[6].split("#");
                        for (int j = 0; j < listeProduits.length; j++) {
                            String[] p = listeProduits[j].split(":");
                            String nomProduit = p[0];
                            double poids = Double.parseDouble(p[1]);
                            double prixProduit = Double.parseDouble(p[2]);
                            produits.add(new Produit(nomProduit, poids, prixProduit));
                        }
                    }
                    paniers.add(new Panier(id, commercant, type, prix, statut, dateLimite, produits));
                } else {
                    System.out.println("Panier " + id + " ignoré : commerçant introuvable");
                }
            } catch (Exception e) {
                System.out.println("Ligne panier ignorée : " + lignes.get(i));
            }
        }
        return paniers;
    }

    }
public void sauvegarderPaniers(ArrayList<Panier> paniers) {
    ArrayList<String> lignes = new ArrayList<String>();
    lignes.add("id;idCommercant;type;prix;statut;dateLimite;produits");

    for (int i = 0; i < paniers.size(); i++) {
        Panier p = paniers.get(i);

        String produits = "";
        for (int j = 0; j < p.getProduits().size(); j++) {
            Produit pr = p.getProduits().get(j);
            if (j > 0) {
                produits = produits + "#";
            }
            produits = produits + nettoyer(pr.getNom()) + ":" + pr.getPoids() + ":" + pr.getPrix();
        }

        lignes.add(p.getId() + ";" + p.getCommercant().getId() + ";" + p.getType() + ";"
                + p.getPrix() + ";" + p.getStatut() + ";" + p.getDateLimite() + ";" + produits);
    }
    ecrireFichier(FICHIER_PANIERS, lignes);
}

// ================= RESERVATIONS =================
// une ligne : id;idUtilisateur;idPanier;date;statut;codeRetrait

public ArrayList<Reservation> chargerReservations(ArrayList<User> users, ArrayList<Panier> paniers) {
    ArrayList<Reservation> reservations = new ArrayList<Reservation>();
    ArrayList<String> lignes = lireFichier(FICHIER_RESERVATIONS);

    for (int i = 0; i < lignes.size(); i++) {
        try {
            String[] c = lignes.get(i).split(";");
            int id = Integer.parseInt(c[0]);
            int idUser = Integer.parseInt(c[1]);
            int idPanier = Integer.parseInt(c[2]);
            LocalDateTime date = LocalDateTime.parse(c[3]);
            String statut = c[4];
            String code = c[5];

            User user = chercherUser(users, idUser);
            Panier panier = chercherPanier(paniers, idPanier);

            if (user != null && panier != null) {
                reservations.add(new Reservation(id, user, panier, date, statut, code));
            } else {
                System.out.println("Réservation " + id + " ignorée : utilisateur ou panier introuvable");
            }
        } catch (Exception e) {
            System.out.println("Ligne réservation ignorée : " + lignes.get(i));
        }
    }
    return reservations;
}

public void sauvegarderReservations(ArrayList<Reservation> reservations) {
    ArrayList<String> lignes = new ArrayList<String>();
    lignes.add("id;idUtilisateur;idPanier;date;statut;codeRetrait");

    for (int i = 0; i < reservations.size(); i++) {
        Reservation r = reservations.get(i);
        lignes.add(r.getId() + ";" + r.getBeneficiaire().getId() + ";" + r.getPanier().getId() + ";"
                + r.getDate() + ";" + r.getStatut() + ";" + nettoyer(r.getCodeRetrait()));
    }
    ecrireFichier(FICHIER_RESERVATIONS, lignes);
}


public void exporterBilan(ArrayList<Exportable> lignes, String chemin) {
    try {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        PrintWriter pw = new PrintWriter(chemin);
        pw.println("Date;Commerce;Type;Poids;Prix;Economie;CO2;Points");

        for (int i = 0; i < lignes.size(); i++) {
            Exportable e = lignes.get(i);
            LocalDate date = e.getDate();
            pw.println(date.format(format) + ";" + nettoyer(e.getCommerce()) + ";"
                    + nettoyer(e.getType()) + ";" + virgule(e.getPoids()) + ";"
                    + virgule(e.getPrix()) + ";" + virgule(e.getEconomie()) + ";"
                    + virgule(e.getCo2()) + ";" + e.getPoints());
        }
        pw.close();
    } catch (Exception e) {
        System.out.println("Erreur pendant l'export du bilan : " + e.getMessage());
    }
}


private ArrayList<String> lireFichier(String chemin) {
    ArrayList<String> lignes = new ArrayList<String>();
    try {
        Scanner sc = new Scanner(new File(chemin));
        if (sc.hasNextLine()) {
            sc.nextLine();
        }
        while (sc.hasNextLine()) {
            String ligne = sc.nextLine();
            if (!ligne.trim().equals("")) {
                lignes.add(ligne);
            }}
        sc.close();}
    catch (Exception e) {
        System.out.println("Fichier " + chemin + " absent ou illisible, liste vide");
        lignes = new ArrayList<String>();}
    return lignes;
}

private void ecrireFichier(String chemin, ArrayList<String> lignes) {
    try {
        File dossier = new File(DOSSIER);
        dossier.mkdir();
        PrintWriter pw = new PrintWriter(chemin);
        for (int i = 0; i < lignes.size(); i++) {
            pw.println(lignes.get(i));}
        pw.close();}
    catch (Exception e) {
        System.out.println("Erreur pendant la sauvegarde de " + chemin + " : " + e.getMessage());
    }}

private User chercherUser(ArrayList<User> users, int id) {
    for (int i = 0; i < users.size(); i++) {
        if (users.get(i).getId() == id) {
            return users.get(i);}}
    return null;
}

private Panier chercherPanier(ArrayList<Panier> paniers, int id) {
    for (int i = 0; i < paniers.size(); i++) {
        if (paniers.get(i).getId() == id) {
            return paniers.get(i);}}
    return null;
}

private String nettoyer(String texte) {
    if (texte == null) {
        return "";}
    texte = texte.replace(";", ",");
    texte = texte.replace("#", "-");
    texte = texte.replace(":", "-");
    return texte;
}

private String virgule(double nombre) {
    String s = "" + nombre;
    return s.replace(".", ",");}
