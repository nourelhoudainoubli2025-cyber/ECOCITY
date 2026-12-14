package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.GestionPaniers;
import com.ihec.l2bi1.nowaste.control.GestionReservations;
import com.ihec.l2bi1.nowaste.control.GestionUtilisateurs;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.exceptions.ReservationRefuseeException;
import com.ihec.l2bi1.nowaste.models.Association;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.PanierGratuit;
import com.ihec.l2bi1.nowaste.models.PanierReduit;
import com.ihec.l2bi1.nowaste.models.Produit;
import com.ihec.l2bi1.nowaste.models.Recycleur;
import com.ihec.l2bi1.nowaste.models.Reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;

//Tests console du moteur (reservations, retrait, absences, suspension)
//Lancer la methode main : chaque regle de gestion affiche "OK" ou "FAIL"

public class TestReservations {

    private static int testsReussis = 0;
    private static int testsEchoues = 0;
    private static int prochainIdPanier = 1;

    private static void verifier(boolean condition, String description) {
        if (condition) {
            testsReussis++;
            System.out.println("[OK]   " + description);
        } else {
            testsEchoues++;
            System.err.println("[FAIL] " + description);
        }
    }

    private static boolean proche(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    //Panier reduit de 10 DT (50 % => 5 DT) contenant 2 x 1,2 kg = 2,4 kg
    private static Panier panierReduit(GestionPaniers gp, Commercant c, LocalDateTime limite) {
        Panier p = new PanierReduit(prochainIdPanier++, c, 10.0, limite, LocalDateTime.now(), 0.5);
        p.ajouterProduit(new Produit("Pain", 2, 1.2, LocalDate.now().plusDays(3)));
        gp.ajouter(p);
        return p;
    }

    private static Panier panierGratuit(GestionPaniers gp, Commercant c, LocalDateTime limite) {
        Panier p = new PanierGratuit(prochainIdPanier++, c, 8.0, limite, LocalDateTime.now());
        p.ajouterProduit(new Produit("Legumes", 1, 2.0, LocalDate.now().plusDays(2)));
        gp.ajouter(p);
        return p;
    }

    public static void main(String[] args) throws Exception {
        ServiceCsv csv = new ServiceCsv(System.getProperty("java.io.tmpdir") + "/nowaste-test");
        GestionPaniers gp = new GestionPaniers(csv);
        GestionUtilisateurs gu = new GestionUtilisateurs(csv);
        GestionReservations gr = new GestionReservations(gp, gu, csv);

        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime dansCinqHeures = maintenant.plusHours(5);

        Commercant boulangerie = new Commercant(1, "essalem", "1234", "Boulangerie Essalem", "Centre-ville");
        Commercant primeur = new Commercant(2, "bio_sfax", "1234", "Primeur Bio", "Avenue Habib Bourguiba");
        Client client = new Client(10, "ali", "1234");
        Association asso = new Association(11, "croissant_rouge", "1234");
        Recycleur recycleur = new Recycleur(12, "green_compost", "1234");

        System.out.println("1. RESERVATION ET CODE DE RETRAIT ");
        Panier p1 = panierReduit(gp, boulangerie, dansCinqHeures);
        Reservation r1 = gr.reserver(client, p1);
        verifier(r1.getCodeRetrait().matches("\\d{4}"), "Le code de retrait contient 4 chiffres");
        verifier(Reservation.STATUT_ACTIVE.equals(r1.getStatut()), "La reservation est ACTIVE");
        verifier(Panier.STATUT_RESERVE.equals(p1.getStatut()), "Le panier passe au statut RESERVE");
        verifier(proche(r1.getPrixPaye(), 5.0), "Le prix paye est fige a 5 DT");
        verifier(gr.compterActives(client) == 1, "Le client a 1 reservation active");

        System.out.println("2. UN PANIER N'A QU'UN SEUL BENEFICIAIRE ");
        boolean refuse = false;
        try {
            gr.reserver(asso, p1);
        } catch (ReservationRefuseeException e) {
            refuse = true;
        }
        verifier(refuse, "Un panier deja reserve ne peut pas etre reserve une 2e fois");

        System.out.println("3. RETRAIT PAR CODE");
        verifier(!gr.confirmerRetrait(r1, "abcd", boulangerie), "Un code incorrect refuse la validation");
        verifier(!gr.confirmerRetrait(r1, r1.getCodeRetrait(), primeur), "Un autre commercant ne peut pas valider");
        verifier(Reservation.STATUT_ACTIVE.equals(r1.getStatut()), "La reservation reste ACTIVE apres les refus");
        verifier(gr.confirmerRetrait(r1, r1.getCodeRetrait(), boulangerie), "Le bon code du bon commercant est accepte");
        verifier(Reservation.STATUT_RECUPEREE.equals(r1.getStatut()), "La reservation passe a RECUPEREE");
        verifier(Panier.STATUT_RECUPERE.equals(p1.getStatut()), "Le panier passe a RECUPERE");
        verifier(client.getPoints() == 12, "Points client = 10 + 2 kg arrondis = 12");
        verifier(proche(client.getEconomies(), 5.0), "Economies client = 5 DT");
        verifier(proche(client.getKgSauves(), 2.4) && client.getNbPaniers() == 1, "Impact client : 2.4 kg, 1 panier");
        verifier(!gr.confirmerRetrait(r1, r1.getCodeRetrait(), boulangerie), "Un retrait deja valide ne peut pas etre rejoue");

        System.out.println("4. LIMITE DE 3 RESERVATIONS ACTIVES (CLIENT)");
        for (int i = 0; i < 3; i++) {
            gr.reserver(client, panierReduit(gp, boulangerie, dansCinqHeures));
        }
        verifier(gr.compterActives(client) == 3, "Le client a 3 reservations actives");
        refuse = false;
        try {
            gr.reserver(client, panierReduit(gp, boulangerie, dansCinqHeures));
        } catch (ReservationRefuseeException e) {
            refuse = true;
        }
        verifier(refuse, "La 4e reservation active est refusee");

        System.out.println("5. ANNULATION");
        Reservation aAnnuler = gr.listerParBeneficiaire(client).get(1);
        gr.annulerReservation(aAnnuler);
        verifier(Reservation.STATUT_ANNULEE.equals(aAnnuler.getStatut()), "La reservation passe a ANNULEE");
        verifier(Panier.STATUT_DISPONIBLE.equals(aAnnuler.getPanier().getStatut()),
                "Le panier redevient DISPONIBLE avant l'heure limite");
        verifier(client.getAbsences() == 0, "Une annulation volontaire ne donne pas d'absence");
        verifier(gr.compterActives(client) == 2, "Le client n'a plus que 2 reservations actives");

        System.out.println("6. ABSENCES ET SUSPENSION (3 absences => 7 jours) ");
        Client retardataire = new Client(20, "sami", "1234");
        for (int i = 0; i < 3; i++) {
            Reservation r = gr.reserver(retardataire, panierReduit(gp, boulangerie, dansCinqHeures));
            r.setDateLimiteRetrait(maintenant.minusMinutes(1)); // simulation d' un retrait depasse
        }
        gr.traiterAbsences();
        verifier(retardataire.getAbsences() == 3, "3 absences enregistrees");
        verifier(Reservation.STATUT_ABSENTE.equals(gr.listerParBeneficiaire(retardataire).get(0).getStatut()),
                "Les reservations non retirees passent a ABSENTE");
        verifier(Panier.STATUT_EXPIRE.equals(gr.listerParBeneficiaire(retardataire).get(0).getPanier().getStatut()),
                "Le panier non retire passe a EXPIRE");
        verifier(retardataire.estSuspendu(), "Le client est suspendu apres 3 absences");
        refuse = false;
        try {
            gr.reserver(retardataire, panierReduit(gp, boulangerie, dansCinqHeures));
        } catch (ReservationRefuseeException e) {
            refuse = true;
        }
        verifier(refuse, "Un client suspendu ne peut pas reserver");
        retardataire.setDateFinSuspension(LocalDateTime.now().minusMinutes(1)); // fin de suspension simulee
        verifier(!retardataire.estSuspendu(), "La suspension prend fin apres 7 jours");
        verifier(retardataire.getAbsences() == 0, "Les absences sont remises a 0 a la fin de la suspension");

        System.out.println("7. ASSOCIATION : PANIERS GRATUITS ET EXCLUSIVITE 2 H ");
        Panier gratuit = panierGratuit(gp, boulangerie, dansCinqHeures);
        refuse = false;
        try {
            gr.reserver(client, gratuit);
        } catch (ReservationRefuseeException e) {
            refuse = true;
        }
        verifier(refuse, "Un client ne peut pas reserver un panier gratuit pendant les 2 h d'exclusivite");
        Reservation rAsso = gr.reserver(asso, gratuit);
        verifier(proche(rAsso.getPrixPaye(), 0.0), "Le panier gratuit coute 0 DT");
        refuse = false;
        try {
            gr.reserver(asso, panierReduit(gp, boulangerie, dansCinqHeures));
        } catch (ReservationRefuseeException e) {
            refuse = true;
        }
        verifier(refuse, "Une association ne peut pas reserver un panier reduit");
        verifier(gr.confirmerRetrait(rAsso, rAsso.getCodeRetrait(), boulangerie), "Retrait de l'association valide");
        verifier(proche(asso.getKgSauves(), 2.0) && asso.getNbPaniers() == 1, "Impact association : 2.0 kg, 1 panier");
        verifier(rAsso.toCsv().endsWith(";0"), "Une association n'a aucun point dans l'export");

        System.out.println("8. RECYCLEUR : PANIERS EXPIRES ");
        Panier expire = gr.listerParBeneficiaire(retardataire).get(0).getPanier();
        refuse = false;
        try {
            gr.reserver(client, expire);
        } catch (ReservationRefuseeException e) {
            refuse = true;
        }
        verifier(refuse, "Un client ne peut pas reserver un panier EXPIRE");
        Reservation rRec = gr.reserver(recycleur, expire);
        verifier(proche(rRec.getPrixPaye(), 0.0), "Le recycleur ne paie rien");
        verifier(rRec.getDateLimiteRetrait().isAfter(LocalDateTime.now().plusHours(23)),
                "Le recycleur dispose de 24 h pour collecter");
        verifier(gr.confirmerRetrait(rRec, rRec.getCodeRetrait(), boulangerie), "Collecte du recycleur validee");
        verifier(proche(recycleur.getKgSauves(), 2.4) && proche(recycleur.getCo2Evite(), 6.0),
                "Impact recycleur : 2.4 kg valorises, 6.0 kg de CO2");

        System.out.println("9. LIGNE D'EXPORT CSV ");
        String ligne = r1.toCsv();
        verifier(ligne.endsWith(";Reduit;2,4;5,00;5,00;6,0;12"), "Format de la ligne CSV : " + ligne);
        verifier(ligne.contains("Boulangerie Essalem"), "La ligne contient le nom du commerce");

        System.out.println();
        System.out.println("Resultat : " + testsReussis + " reussis, " + testsEchoues + " echoues.");
    }
}