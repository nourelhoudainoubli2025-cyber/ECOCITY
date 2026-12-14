package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.GestionPaniers;
import com.ihec.l2bi1.nowaste.control.GestionReservations;
import com.ihec.l2bi1.nowaste.control.GestionUtilisateurs;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.PanierReduit;
import com.ihec.l2bi1.nowaste.models.Produit;
import com.ihec.l2bi1.nowaste.models.Reservation;
import com.ihec.l2bi1.nowaste.models.User;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Vérifie que chaque action des gestionnaires est écrite dans les fichiers CSV.
 * Principe : après chaque action, on relit les fichiers avec un NOUVEAU ServiceCsv.
 * Si l'information est là, c'est que la sauvegarde a bien été faite.
 */
public class TestSauvegardeAuto {

    private static final String DOSSIER = "data_test_sauvegarde";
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

    private static Panier nouveauPanier(int id, Commercant c) {
        PanierReduit p = new PanierReduit(id, c, 10.0, LocalDateTime.now().plusHours(5), LocalDateTime.now(), 0.5);
        p.ajouterProduit(new Produit("Pain", 2, 1.2, LocalDate.now().plusDays(3)));
        return p;
    }

    public static void main(String[] args) throws Exception {
        supprimerDossier();

        ServiceCsv csv = new ServiceCsv(DOSSIER);
        GestionUtilisateurs gu = new GestionUtilisateurs(csv);
        GestionPaniers gp = new GestionPaniers(csv);
        GestionReservations gr = new GestionReservations(gp, gu, csv);

        // Chaque verification relit les fichiers avec un ServiceCsv tout neuf
        Commercant boulangerie = new Commercant(null, "essalem", "1234", "Boulangerie Essalem", "Centre-ville");
        Client ali = new Client(null, "ali", "1234");

        System.out.println("=== 1. UTILISATEURS ===");
        gu.ajouter(boulangerie);
        gu.ajouter(ali);
        ArrayList<User> users = new ServiceCsv(DOSSIER).chargerUtilisateurs();
        verifier(users.size() == 2, "ajouter() sauvegarde les utilisateurs (2 relus)");

        ali.setPseudo("ali_modifie");
        gu.modifier(ali);
        users = new ServiceCsv(DOSSIER).chargerUtilisateurs();
        verifier(users.size() == 2 && "ali_modifie".equals(users.get(1).getPseudo()),
                "modifier() sauvegarde le nouveau pseudo");

        Client temporaire = new Client(null, "temporaire", "1234");
        gu.ajouter(temporaire);
        gu.supprimer(temporaire.getId());
        users = new ServiceCsv(DOSSIER).chargerUtilisateurs();
        verifier(users.size() == 2, "supprimer() sauvegarde la suppression (2 relus)");

        System.out.println("\n=== 2. PANIERS ===");
        Panier p1 = nouveauPanier(1, boulangerie);
        gp.ajouter(p1);
        ArrayList<Panier> paniers = new ServiceCsv(DOSSIER).chargerPaniers(new ServiceCsv(DOSSIER).chargerUtilisateurs());
        verifier(paniers.size() == 1, "GestionPaniers.ajouter() sauvegarde le panier");

        Panier p2 = nouveauPanier(2, boulangerie);
        gp.ajouter(p2);
        gp.supprimer(2);
        paniers = new ServiceCsv(DOSSIER).chargerPaniers(new ServiceCsv(DOSSIER).chargerUtilisateurs());
        verifier(paniers.size() == 1, "GestionPaniers.supprimer() sauvegarde la suppression");

        System.out.println("\n=== 3. RESERVATION ===");
        Reservation r1 = gr.reserver(ali, p1);
        ServiceCsv relecture = new ServiceCsv(DOSSIER);
        ArrayList<User> u2 = relecture.chargerUtilisateurs();
        ArrayList<Panier> pa2 = relecture.chargerPaniers(u2);
        ArrayList<Reservation> re2 = relecture.chargerReservations(u2, pa2);
        verifier(re2.size() == 1, "reserver() sauvegarde la reservation");
        verifier(Panier.STATUT_RESERVE.equals(pa2.get(0).getStatut()),
                "reserver() sauvegarde AUSSI le statut RESERVE du panier");

        System.out.println("\n=== 4. RETRAIT ===");
        boolean ok = gr.confirmerRetrait(r1, r1.getCodeRetrait(), boulangerie);
        verifier(ok, "confirmerRetrait() accepte le bon code");
        relecture = new ServiceCsv(DOSSIER);
        u2 = relecture.chargerUtilisateurs();
        pa2 = relecture.chargerPaniers(u2);
        re2 = relecture.chargerReservations(u2, pa2);
        verifier(Reservation.STATUT_RECUPEREE.equals(re2.get(0).getStatut()),
                "confirmerRetrait() sauvegarde le statut RECUPEREE de la reservation");
        verifier(Panier.STATUT_RECUPERE.equals(pa2.get(0).getStatut()),
                "confirmerRetrait() sauvegarde le statut RECUPERE du panier");
        Client aliRelu = (Client) u2.get(1);
        verifier(aliRelu.getNbPaniers() == 1 && aliRelu.getPoints() > 0,
                "confirmerRetrait() sauvegarde AUSSI les points et l'impact du client");

        System.out.println("\n=== 5. ANNULATION ===");
        Panier p3 = nouveauPanier(3, boulangerie);
        gp.ajouter(p3);
        Reservation r3 = gr.reserver(ali, p3);
        gr.annulerReservation(r3);
        relecture = new ServiceCsv(DOSSIER);
        u2 = relecture.chargerUtilisateurs();
        pa2 = relecture.chargerPaniers(u2);
        re2 = relecture.chargerReservations(u2, pa2);
        boolean annuleeTrouvee = false;
        boolean panierDisponible = false;
        for (int i = 0; i < re2.size(); i++) {
            if (re2.get(i).getId() == r3.getId()) {
                annuleeTrouvee = Reservation.STATUT_ANNULEE.equals(re2.get(i).getStatut());
            }
        }
        for (int i = 0; i < pa2.size(); i++) {
            if (pa2.get(i).getId() == 3) {
                panierDisponible = Panier.STATUT_DISPONIBLE.equals(pa2.get(i).getStatut());
            }
        }
        verifier(annuleeTrouvee, "annulerReservation() sauvegarde le statut ANNULEE");
        verifier(panierDisponible, "annulerReservation() sauvegarde le panier redevenu DISPONIBLE");

        System.out.println("\n=== 6. ABSENCES ===");
        Client sami = new Client(null, "sami", "1234");
        gu.ajouter(sami);
        Panier p4 = nouveauPanier(4, boulangerie);
        gp.ajouter(p4);
        Reservation r4 = gr.reserver(sami, p4);
        r4.setDateLimiteRetrait(LocalDateTime.now().minusMinutes(1));
        gr.traiterAbsences();
        relecture = new ServiceCsv(DOSSIER);
        u2 = relecture.chargerUtilisateurs();
        pa2 = relecture.chargerPaniers(u2);
        re2 = relecture.chargerReservations(u2, pa2);
        boolean absenteTrouvee = false;
        for (int i = 0; i < re2.size(); i++) {
            if (re2.get(i).getId() == r4.getId()) {
                absenteTrouvee = Reservation.STATUT_ABSENTE.equals(re2.get(i).getStatut());
            }
        }
        int absencesRelues = -1;
        for (int i = 0; i < u2.size(); i++) {
            if ("sami".equals(u2.get(i).getPseudo())) {
                absencesRelues = ((Client) u2.get(i)).getAbsences();
            }
        }
        verifier(absenteTrouvee, "traiterAbsences() sauvegarde le statut ABSENTE");
        verifier(absencesRelues == 1, "traiterAbsences() sauvegarde AUSSI le compteur d'absences (obtenu " + absencesRelues + ")");

        System.out.println();
        System.out.println(testsReussis + " reussis, " + testsEchoues + " echoues.");
        supprimerDossier();
        if (testsEchoues > 0) {
            System.exit(1);
        }
    }
}
