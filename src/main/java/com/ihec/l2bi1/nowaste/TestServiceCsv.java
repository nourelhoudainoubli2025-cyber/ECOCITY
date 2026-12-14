package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.ServiceCsv;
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

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/** Test console de la persistance CSV : sauvegarde, rechargement, fichiers absents ou corrompus, export. */
public class TestServiceCsv {

    private static final String DOSSIER = "data_test_csv";
    private static int testsReussis = 0;
    private static int testsEchoues = 0;

    private static void verifier(boolean condition, String description) {
        if (condition) {
            testsReussis++;
            System.out.println("[OK]   " + description);
        } else {
            testsEchoues++;
            System.err.println("[FAIL] " + description);
        }
    }

    private static void supprimerDossier() {
        File d = new File(DOSSIER);
        File[] fichiers = d.listFiles();
        if (fichiers != null) {
            for (File f : fichiers) {
                f.delete();
            }
        }
        d.delete();
    }

    private static void ajouterLigne(String fichier, String ligne) throws IOException {
        try (FileWriter fw = new FileWriter(new File(DOSSIER, fichier), true)) {
            fw.write(ligne + System.lineSeparator());
        }
    }

    public static void main(String[] args) throws IOException {
        supprimerDossier();
        ServiceCsv csv = new ServiceCsv(DOSSIER);

        // 1. Premier lancement : aucun fichier
        verifier(csv.chargerUtilisateurs().isEmpty(), "dossier absent : liste d'utilisateurs vide, sans exception");
        verifier(csv.chargerPaniers(new ArrayList<>()).isEmpty(), "dossier absent : liste de paniers vide, sans exception");
        verifier(csv.chargerReservations(new ArrayList<>(), new ArrayList<>()).isEmpty(),
                "dossier absent : liste de reservations vide, sans exception");

        // 2. Jeu de donnees
        LocalDateTime maintenant = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        Client client = new Client(1, "hadil", " ab:c#d ");
        client.setPoints(25);
        client.setEconomies(4.5);
        client.setKgSauves(3.2);
        client.setCo2Evite(8.0);
        client.setAbsences(2);
        client.setNbPaniers(3);
        client.setDateFinSuspension(maintenant.plusDays(7));
        Association asso = new Association(2, "croissant_vert", "1234");
        asso.setKgSauves(10.0);
        asso.setCo2Evite(25.0);
        Recycleur recycleur = new Recycleur(3, "compost", "1234");
        recycleur.setKgSauves(6.5);
        Commercant commercant = new Commercant(4, "essalem", "1234", "Boulangerie Essalem", "Rue 1, Tunis");
        ArrayList<User> users = new ArrayList<>();
        users.add(client);
        users.add(asso);
        users.add(recycleur);
        users.add(commercant);

        PanierGratuit gratuit = new PanierGratuit(1, commercant, 8.0, maintenant.plusHours(5), maintenant);
        gratuit.ajouterProduit(new Produit("Baguette: grande", 2, 0.25, LocalDate.now().plusDays(2)));
        PanierReduit reduit = new PanierReduit(2, commercant, 10.0, maintenant.plusHours(8), null, 0.5);
        reduit.ajouterProduit(new Produit("Croissant", 4, 0.1, LocalDate.now().plusDays(1)));
        reduit.ajouterProduit(new Produit("Pain # complet", 1, 0.5, null));
        PanierFlash flash = new PanierFlash(3, commercant, 12.0, maintenant.plusHours(3), maintenant, 0.3);
        flash.ajouterProduit(new Produit("Tarte", 1, 1.2, LocalDate.now().plusDays(3)));
        flash.setStatut(Panier.STATUT_RESERVE);
        ArrayList<Panier> paniers = new ArrayList<>();
        paniers.add(gratuit);
        paniers.add(reduit);
        paniers.add(flash);

        Reservation r1 = new Reservation(1, client, flash, maintenant.minusHours(1), maintenant.plusHours(2), "4821", 8.4);
        Reservation r2 = new Reservation(2, asso, gratuit, maintenant.minusHours(2), maintenant.plusHours(1), "1357", 0.0);
        r2.setStatut(Reservation.STATUT_RECUPEREE);
        r2.setDateRetrait(maintenant.minusMinutes(30));
        ArrayList<Reservation> reservations = new ArrayList<>();
        reservations.add(r1);
        reservations.add(r2);

        csv.sauvegarderUtilisateurs(users);
        csv.sauvegarderPaniers(paniers);
        csv.sauvegarderReservations(reservations);

        // 3. Rechargement dans l'ordre : utilisateurs, paniers, reservations
        ArrayList<User> users2 = csv.chargerUtilisateurs();
        verifier(users2.size() == 4, "4 utilisateurs rechargés");
        Client c2 = (Client) users2.get(0);
        verifier(c2.getRoleLibelle().equals("Client") && users2.get(1) instanceof Association
                && users2.get(2) instanceof Recycleur && users2.get(3) instanceof Commercant,
                "chaque role est recree avec la bonne sous-classe");
        verifier(c2.verifierMotDePasse(" ab:c#d "), "un mot de passe avec espaces, ':' et '#' est relu a l'identique");
        verifier(c2.getPoints() == 25 && c2.getEconomies() == 4.5, "points et economies du client conserves");
        verifier(c2.getKgSauves() == 3.2 && c2.getCo2Evite() == 8.0 && c2.getNbPaniers() == 3,
                "kg sauves, CO2 evite et nombre de paniers conserves");
        verifier(c2.getAbsences() == 2 && maintenant.plusDays(7).equals(c2.getDateFinSuspension()),
                "absences et date de fin de suspension conservees");
        verifier(((Beneficiaire) users2.get(1)).getKgSauves() == 10.0 && ((Beneficiaire) users2.get(2)).getKgSauves() == 6.5,
                "l'impact d'une association et d'un recycleur est conserve");
        Commercant co2 = (Commercant) users2.get(3);
        verifier("Boulangerie Essalem".equals(co2.getNomCommerce()) && "Rue 1, Tunis".equals(co2.getAdresse()),
                "nom du commerce et adresse conserves");

        ArrayList<Panier> paniers2 = csv.chargerPaniers(users2);
        verifier(paniers2.size() == 3, "3 paniers rechargés");
        verifier(paniers2.get(0) instanceof PanierGratuit && paniers2.get(1) instanceof PanierReduit
                && paniers2.get(2) instanceof PanierFlash, "chaque type de panier est recree avec la bonne classe");
        verifier(paniers2.get(0).getCommercant() == users2.get(3), "le panier pointe vers le commercant recharge (meme objet)");
        verifier(paniers2.get(2).getStatut().equals(Panier.STATUT_RESERVE), "le statut du panier est conserve");
        verifier(paniers2.get(0).getHeureLimite().equals(maintenant.plusHours(5))
                        && paniers2.get(1).getDatePublication() == null,
                "heure limite conservee, date de publication absente restee null");
        verifier(paniers2.get(1).getProduits().size() == 2 && paniers2.get(1).getPoidsTotal() == 0.9,
                "les produits sont recharges et le poids total est recalcule");
        verifier(paniers2.get(0).getProduits().get(0).getNom().equals("Baguette- grande")
                        && paniers2.get(1).getProduits().get(1).getNom().equals("Pain - complet"),
                "':' et '#' dans un nom de produit sont remplaces par '-'");
        verifier(paniers2.get(1).getProduits().get(1).getDatePeremption() == null, "produit sans date de peremption relu sans date");
        verifier(paniers2.get(0).calculerPrix().equals(paniers.get(0).calculerPrix())
                        && paniers2.get(1).calculerPrix().equals(paniers.get(1).calculerPrix()),
                "les prix calcules sont identiques apres rechargement");

        ArrayList<Reservation> res2 = csv.chargerReservations(users2, paniers2);
        verifier(res2.size() == 2, "2 reservations rechargees");
        verifier(res2.get(0).getBeneficiaire() == users2.get(0) && res2.get(0).getPanier() == paniers2.get(2),
                "la reservation pointe vers le beneficiaire et le panier recharges (memes objets)");
        verifier("4821".equals(res2.get(0).getCodeRetrait()) && res2.get(0).getPrixPaye() == 8.4
                        && Reservation.STATUT_ACTIVE.equals(res2.get(0).getStatut()),
                "code de retrait, prix paye et statut conserves");
        verifier(Reservation.STATUT_RECUPEREE.equals(res2.get(1).getStatut())
                        && maintenant.minusMinutes(30).equals(res2.get(1).getDateRetrait()),
                "la date de retrait est conservee (elle sert a la colonne Date de l'export)");
        verifier(res2.get(1).toCsv().equals(r2.toCsv()), "la ligne d'export d'une reservation est identique apres rechargement");

        // 4. Sauvegarder a nouveau ce qu'on vient de recharger : fichiers identiques
        String avant = Files.readString(new File(DOSSIER, "utilisateurs.csv").toPath())
                + Files.readString(new File(DOSSIER, "paniers.csv").toPath())
                + Files.readString(new File(DOSSIER, "reservations.csv").toPath());
        csv.sauvegarderUtilisateurs(users2);
        csv.sauvegarderPaniers(paniers2);
        csv.sauvegarderReservations(res2);
        String apres = Files.readString(new File(DOSSIER, "utilisateurs.csv").toPath())
                + Files.readString(new File(DOSSIER, "paniers.csv").toPath())
                + Files.readString(new File(DOSSIER, "reservations.csv").toPath());
        verifier(avant.equals(apres), "sauvegarder puis recharger puis sauvegarder donne des fichiers identiques");
        verifier(!new File(DOSSIER, "utilisateurs.csv.tmp").exists(), "aucun fichier temporaire ne reste");

        // 5. Fichiers corrompus
        ajouterLigne("utilisateurs.csv", "ceci n'est pas une ligne valide");
        ajouterLigne("utilisateurs.csv", "CLIENT;abc;pseudo;mdp");
        ajouterLigne("utilisateurs.csv", "MARTIEN;9;zorg;mdp");
        ajouterLigne("utilisateurs.csv", "CLIENT;10; ;mdp");
        ajouterLigne("paniers.csv", "5;99;GRATUIT;5;DISPONIBLE;2026-12-12T10:00;;0;");
        ajouterLigne("paniers.csv", "6;4;GRATUIT;5;DISPONIBLE;pas-une-date;;0;");
        ajouterLigne("paniers.csv", "7;4;INCONNU;5;DISPONIBLE;2026-12-12T10:00;;0;");
        ajouterLigne("reservations.csv", "8;77;1;2026-12-12T10:00;2026-12-12T12:00;ACTIVE;1111;0");
        ajouterLigne("reservations.csv", "9;1;42;2026-12-12T10:00;2026-12-12T12:00;ACTIVE;1111;0");
        ArrayList<User> users3 = csv.chargerUtilisateurs();
        ArrayList<Panier> paniers3 = csv.chargerPaniers(users3);
        ArrayList<Reservation> res3 = csv.chargerReservations(users3, paniers3);
        verifier(users3.size() == 4, "4 lignes d'utilisateurs corrompues : ignorees, les 4 bonnes sont gardees");
        verifier(paniers3.size() == 3, "3 lignes de paniers corrompues (commercant inconnu, date invalide, type inconnu) : ignorees");
        verifier(res3.size() == 2, "reservations vers un utilisateur ou un panier inconnu : ignorees");
        verifier(csv.chargerPaniers(null).isEmpty() && csv.chargerReservations(null, null).isEmpty(),
                "chargerPaniers et chargerReservations acceptent des listes null");

        // 6. Ancien format a 7 colonnes (avant l'ajout des colonnes d'impact)
        new File(DOSSIER, "utilisateurs.csv").delete();
        File ancien = new File(DOSSIER, "utilisateurs.csv");
        try (FileWriter fw = new FileWriter(ancien)) {
            fw.write("type;id;pseudo;motDePasse;nomCommerce;adresse;points" + System.lineSeparator());
            fw.write("CLIENT;1;ancien;mdp;;;40" + System.lineSeparator());
        }
        ArrayList<User> anciens = csv.chargerUtilisateurs();
        verifier(anciens.size() == 1 && ((Client) anciens.get(0)).getPoints() == 40 && ((Client) anciens.get(0)).getKgSauves() == 0.0,
                "un fichier d'utilisateurs a 7 colonnes se charge encore (impact a zero)");

        // 7. Export du bilan
        ArrayList<Exportable> lignes = new ArrayList<>();
        lignes.add(r1);
        lignes.add(r2);
        lignes.add(null);
        File export = new File(DOSSIER, "bilan.csv");
        csv.exporterBilan(lignes, export.getPath());
        java.util.List<String> sortie = Files.readAllLines(export.toPath());
        verifier(sortie.size() == 3 && sortie.get(0).equals(ServiceCsv.getEnTeteExport())
                        && sortie.get(1).equals(r1.toCsv()),
                "l'export ecrit l'en-tete puis une ligne par reservation (null ignore)");
        verifier(ServiceCsv.getEnTeteExport().equals("Date;Commerce;Type;Poids;Prix;Economie;CO2;Points"),
                "l'en-tete de l'export est celui du cahier");
        boolean refuse = false;
        try {
            csv.exporterBilan(lignes, "");
        } catch (IllegalArgumentException e) {
            refuse = true;
        }
        verifier(refuse, "un chemin d'export vide est refuse");
        boolean dossierRefuse = false;
        try {
            new ServiceCsv("  ");
        } catch (IllegalArgumentException e) {
            dossierRefuse = true;
        }
        verifier(dossierRefuse, "un nom de dossier vide est refuse");

        supprimerDossier();
        System.out.println();
        System.out.println(testsReussis + " reussis, " + testsEchoues + " echoues.");
        if (testsEchoues > 0) {
            System.exit(1);
        }
    }
}
