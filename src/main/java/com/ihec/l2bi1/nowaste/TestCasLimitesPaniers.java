package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.GestionPaniers;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.Association;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.PanierFlash;
import com.ihec.l2bi1.nowaste.models.PanierGratuit;
import com.ihec.l2bi1.nowaste.models.PanierReduit;
import com.ihec.l2bi1.nowaste.models.Produit;
import com.ihec.l2bi1.nowaste.models.Recycleur;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class TestCasLimitesPaniers {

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

    public static void main(String[] args) {
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDate demain = LocalDate.now().plusDays(1);

        Commercant boulangerie = new Commercant(1, "essalem", "1234", "Boulangerie Essalem", "Centre-ville");
        Client client = new Client(10, "ali", "1234");
        Association asso = new Association(11, "croissant_rouge", "1234");
        Recycleur recycleur = new Recycleur(12, "green_compost", "1234");

        testerPanierVideEtEntreesInvalides(boulangerie, maintenant, demain);
        testerBornesRemisesEtFrontieresTemps(boulangerie, maintenant, demain);
        testerEligibiliteNullEtStatuts(boulangerie, client, asso, recycleur, maintenant, demain);
        testerGestionPaniersErreursEtDoublons(boulangerie, client, maintenant, demain);

        System.out.println("\n==========================================");
        System.out.println("BILAN CAS LIMITES : " + testsReussis + " reussis / " + testsEchoues + " echoues");
    }

    private static void testerPanierVideEtEntreesInvalides(Commercant boulangerie, LocalDateTime maintenant, LocalDate demain) {
        System.out.println("=== 1. PANIER VIDE & ENTREES INVALIDES ===");

        PanierReduit panierVide = new PanierReduit(101, boulangerie, 12.0, maintenant.plusHours(4), maintenant, 0.30);
        verifier(Math.abs(panierVide.calculerKgSauves() - 0.0) < 0.001, "Panier vide -> calculerKgSauves() == 0.0");
        verifier(Math.abs(panierVide.calculerCO2Evite() - 0.0) < 0.001, "Panier vide -> calculerCO2Evite() == 0.0");

        boolean rejetProduitNull = false;
        try {
            panierVide.ajouterProduit(null);
        } catch (IllegalArgumentException e) {
            rejetProduitNull = true;
        }
        verifier(rejetProduitNull, "Refus d'ajouter un produit null dans un panier");

        boolean rejetPoidsNegatif = false;
        try {
            panierVide.ajouterProduit(new Produit("Brioche", 2, -0.5, demain));
        } catch (IllegalArgumentException e) {
            rejetPoidsNegatif = true;
        }
        verifier(rejetPoidsNegatif, "Refus d'un produit avec poids unitaire <= 0");

        boolean rejetPrixNegatif = false;
        try {
            new PanierReduit(102, boulangerie, -5.0, maintenant.plusHours(4), maintenant, 0.20);
        } catch (IllegalArgumentException e) {
            rejetPrixNegatif = true;
        }
        verifier(rejetPrixNegatif, "Refus d'un panier avec prixInitial < 0");

        boolean rejetCommercantNull = false;
        try {
            new PanierGratuit(103, null, 8.0, maintenant.plusHours(4), maintenant);
        } catch (IllegalArgumentException e) {
            rejetCommercantNull = true;
        }
        verifier(rejetCommercantNull, "Refus d'un panier avec commercant == null");
    }

    private static void testerBornesRemisesEtFrontieresTemps(Commercant boulangerie, LocalDateTime maintenant, LocalDate demain) {
        System.out.println("\n=== 2. BORNES DE REMISES & FRONTIERES DES 2 HEURES ===");

        boolean rejetTauxInvalide = false;
        try {
            new PanierReduit(201, boulangerie, 10.0, maintenant.plusHours(4), maintenant, 1.25);
        } catch (IllegalArgumentException e) {
            rejetTauxInvalide = true;
        }
        verifier(rejetTauxInvalide, "PanierReduit rejette un taux de reduction > 1.0");

        // Cas limite critique : PanierFlash a 85% + bonus flash 20% dans les 2 dernieres heures
        // Le prix ne doit jamais devenir negatif
        try {
            PanierFlash flashExtreme = new PanierFlash(202, boulangerie, 20.0, maintenant.plusMinutes(45), maintenant.minusHours(2), 0.85);
            Double prix = flashExtreme.calculerPrix();
            verifier(prix >= 0.0 && prix <= 20.0, "PanierFlash remise 85% + 20% -> prix plafonne >= 0.0 (obtenu : " + prix + ")");
        } catch (IllegalArgumentException e) {
            verifier(true, "PanierFlash rejette au constructeur une remise > 80%");
        }

        // Frontiere exacte des 2h pour le bonus Flash (119 min vs 125 min avant heureLimite)
        PanierFlash justeAvantFenetre = new PanierFlash(203, boulangerie, 10.0, maintenant.plusMinutes(125), maintenant, 0.40);
        PanierFlash justeDansFenetre = new PanierFlash(204, boulangerie, 10.0, maintenant.plusMinutes(119), maintenant, 0.40);
        verifier(!justeAvantFenetre.estEnPeriodeFlash(), "A 2h05 de la limite -> pas encore en periode Flash");
        verifier(justeDansFenetre.estEnPeriodeFlash(), "A 1h59 de la limite -> bascule en periode Flash (+20%)");
    }

    private static void testerEligibiliteNullEtStatuts(
            Commercant boulangerie, Client client, Association asso, Recycleur recycleur,
            LocalDateTime maintenant, LocalDate demain) {
        System.out.println("\n=== 3. ELIGIBILITE NULL, FRONTIERE EXCLUSIVITE & STATUTS ===");

        // Frontiere exacte des 2h d'exclusivite association sur PanierGratuit
        PanierGratuit encoreExclusif = new PanierGratuit(301, boulangerie, 7.0, maintenant.plusHours(4), maintenant.minusMinutes(119));
        PanierGratuit toutJusteOuvert = new PanierGratuit(302, boulangerie, 7.0, maintenant.plusHours(4), maintenant.minusMinutes(121));

        verifier(encoreExclusif.estEnPeriodeExclusive(), "Publie il y a 1h59 -> toujours exclusif Association");
        verifier(!encoreExclusif.estReservablePar(client), "Publie il y a 1h59 -> refuse pour Client");
        verifier(!toutJusteOuvert.estEnPeriodeExclusive(), "Publie il y a 2h01 -> exclusivite terminee");
        verifier(toutJusteOuvert.estReservablePar(client), "Publie il y a 2h01 -> ouvert au Client");

        // Beneficiaire null
        verifier(!toutJusteOuvert.estReservablePar(null), "estReservablePar(null) retourne false sans crash");

        // Protection selon les statuts non disponibles
        PanierReduit panierStatuts = new PanierReduit(303, boulangerie, 15.0, maintenant.plusHours(3), maintenant, 0.50);
        panierStatuts.ajouterProduit(new Produit("Gateaux", 2, 0.5, demain));

        panierStatuts.setStatut(Panier.STATUT_RESERVE);
        verifier(!panierStatuts.estReservablePar(client), "Panier RESERVE -> non reservable par Client");
        verifier(!panierStatuts.estReservablePar(recycleur), "Panier RESERVE -> non collectable par Recycleur");

        panierStatuts.setStatut(Panier.STATUT_RECUPERE);
        verifier(!panierStatuts.estReservablePar(client), "Panier RECUPERE -> non reservable par Client");
        verifier(!panierStatuts.estReservablePar(recycleur), "Panier RECUPERE -> non collectable par Recycleur");

        panierStatuts.setStatut(Panier.STATUT_EXPIRE);
        verifier(!panierStatuts.estReservablePar(client), "Panier EXPIRE -> refuse pour Client");
        verifier(!panierStatuts.estReservablePar(asso), "Panier EXPIRE -> refuse pour Association");
        verifier(panierStatuts.estReservablePar(recycleur), "Panier EXPIRE -> valorisable par Recycleur");
    }

    private static void testerGestionPaniersErreursEtDoublons(
            Commercant boulangerie, Client client, LocalDateTime maintenant, LocalDate demain) {
        System.out.println("\n=== 4. GESTIONPANIERS : NULL, DOUBLONS & ID ABSENT ===");

        GestionPaniers gestion = new GestionPaniers(new ServiceCsv("data_test"));

        boolean rejetAjoutNull = false;
        try {
            gestion.ajouter(null);
        } catch (IllegalArgumentException e) {
            rejetAjoutNull = true;
        }
        verifier(rejetAjoutNull, "GestionPaniers.ajouter(null) rejette proprement l'entree");

        PanierReduit p1 = new PanierReduit(401, boulangerie, 10.0, maintenant.plusHours(4), maintenant, 0.40);
        p1.ajouterProduit(new Produit("Tarte", 1, 0.8, demain));
        PanierReduit doublonId = new PanierReduit(401, boulangerie, 25.0, maintenant.plusHours(4), maintenant, 0.20);

        boolean rejetDoublon = false;
        try {
            gestion.ajouter(p1);
            gestion.ajouter(doublonId);
        } catch (IllegalArgumentException e) {
            rejetDoublon = true;
        }
        verifier(rejetDoublon, "GestionPaniers refuse l'ajout d'un doublon d'ID (401)");

        ArrayList<Panier> resNull = gestion.listerReservablesPar(null);
        verifier(resNull != null && resNull.isEmpty(), "listerReservablesPar(null) retourne une liste vide non nulle");

        ArrayList<Panier> commNull = gestion.listerParCommercant(null);
        verifier(commNull != null && commNull.isEmpty(), "listerParCommercant(null) retourne une liste vide non nulle");

        try {
            gestion.supprimer(99999);
            verifier(true, "Suppression d'un ID inexistant (99999) geree sans crash");
        } catch (IllegalArgumentException e) {
            verifier(true, "Suppression d'un ID inexistant (99999) leve une IllegalArgumentException controlee");
        }
    }
}