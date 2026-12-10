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

public class TestPaniers {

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
        LocalDate hier = LocalDate.now().minusDays(1);

        Commercant boulangerie = new Commercant(1, "essalem", "1234", "Boulangerie Essalem", "Centre-ville");
        Commercant primeur = new Commercant(2, "bio_sfax", "1234", "Primeur Bio", "Avenue Habib Bourguiba");

        Client client = new Client(10, "ali", "1234");
        Association asso = new Association(11, "croissant_rouge", "1234");
        Recycleur recycleur = new Recycleur(12, "green_compost", "1234");

        System.out.println("=== 1. TESTS PRODUIT & VALIDATIONS ===");
        Produit baguette = new Produit("Baguette", 4, 0.25, demain);
        Produit yaourtPerime = new Produit("Yaourt", 2, 0.125, hier);

        verifier(!baguette.estPerime(), "Produit frais non perime");
        verifier(yaourtPerime.estPerime(), "Produit avec date passee detecte comme perime");
        verifier(Math.abs(baguette.calculerPoidsTotal() - 1.0) < 0.001, "Poids total produit = 4 * 0.25 = 1.0 kg");

        PanierReduit panierTest = new PanierReduit(1, boulangerie, 10.0, maintenant.plusHours(4), maintenant, 0.40);
        panierTest.ajouterProduit(baguette);
        verifier(Math.abs(panierTest.calculerKgSauves() - 1.0) < 0.001, "Poids total panier = 1.0 kg");
        verifier(Math.abs(panierTest.calculerCO2Evite() - 2.5) < 0.001, "CO2 evite = 1.0 * 2.5 = 2.5 kg");

        boolean exceptionPerime = false;
        try {
            panierTest.ajouterProduit(yaourtPerime);
        } catch (IllegalArgumentException e) {
            exceptionPerime = true;
        }
        verifier(exceptionPerime, "Refus d'ajouter un produit perime dans un panier");

        boolean exceptionQuantite = false;
        try {
            panierTest.ajouterProduit(new Produit("Croissant", 0, 0.1, demain));
        } catch (IllegalArgumentException e) {
            exceptionQuantite = true;
        }
        verifier(exceptionQuantite, "Refus d'ajouter un produit avec quantite <= 0");

        boolean exceptionDateDepassee = false;
        try {
            PanierReduit panierLimiteTropTard = new PanierReduit(99, boulangerie, 8.0, maintenant.plusDays(3), maintenant, 0.30);
            panierLimiteTropTard.ajouterProduit(baguette); // expire demain < dans 3 jours
        } catch (IllegalArgumentException e) {
            exceptionDateDepassee = true;
        }
        verifier(exceptionDateDepassee, "Refus si heureLimite depasse datePeremption du produit");

        System.out.println("\n=== 2. TESTS POLYMORPHISME PRIX & REMISE FLASH ===");
        PanierGratuit pGratuit = new PanierGratuit(2, boulangerie, 6.0, maintenant.plusHours(4), maintenant.minusMinutes(30));
        pGratuit.ajouterProduit(new Produit("Pain complet", 2, 0.5, demain));
        verifier(Math.abs(pGratuit.calculerPrix() - 0.0) < 0.001, "PanierGratuit : calculerPrix() == 0.0 (prixInitial conserve = 6.0)");

        verifier(Math.abs(panierTest.calculerPrix() - 6.0) < 0.001, "PanierReduit : 10.0 DT - 40% = 6.0 DT");

        PanierFlash pFlashHorsFenetre = new PanierFlash(3, boulangerie, 5.0, maintenant.plusHours(4), maintenant, 0.50);
        pFlashHorsFenetre.ajouterProduit(new Produit("Viennoiseries", 6, 0.2, demain));
        verifier(!pFlashHorsFenetre.estEnPeriodeFlash(), "PanierFlash hors fenetre (> 2h avant limite)");
        verifier(Math.abs(pFlashHorsFenetre.calculerPrix() - 2.50) < 0.001, "PanierFlash hors fenetre : 5.0 - 50% = 2.50 DT");

        PanierFlash pFlashActif = new PanierFlash(4, boulangerie, 5.0, maintenant.plusHours(1), maintenant.minusHours(2), 0.50);
        pFlashActif.ajouterProduit(new Produit("Patisseries", 6, 0.2, demain));
        verifier(pFlashActif.estEnPeriodeFlash(), "PanierFlash actif (dans les 2 dernieres heures)");
        verifier(Math.abs(pFlashActif.calculerPrix() - 1.50) < 0.001, "PanierFlash actif : 5.0 - (50% + 20%) = 1.50 DT");

        System.out.println("\n=== 3. TESTS EXCLUSIVITE 2H & ELIGIBILITE ===");
        verifier(pGratuit.estEnPeriodeExclusive(), "PanierGratuit publie il y a 30 min est en periode exclusive");
        verifier(pGratuit.estReservablePar(asso), "Association peut reserver PanierGratuit en periode exclusive");
        verifier(!pGratuit.estReservablePar(client), "Client NE PEUT PAS reserver PanierGratuit en periode exclusive");
        verifier(!pGratuit.estReservablePar(recycleur), "Recycleur NE PEUT PAS reserver PanierGratuit disponible");

        PanierGratuit pGratuitOuvert = new PanierGratuit(5, primeur, 8.0, maintenant.plusHours(2), maintenant.minusHours(3));
        pGratuitOuvert.ajouterProduit(new Produit("Tomates", 3, 1.0, demain));
        verifier(!pGratuitOuvert.estEnPeriodeExclusive(), "PanierGratuit publie il y a 3h n'est plus exclusif");
        verifier(pGratuitOuvert.estReservablePar(asso), "Association peut toujours reserver PanierGratuit ouvert");
        verifier(pGratuitOuvert.estReservablePar(client), "Client peut reserver PanierGratuit apres les 2h");

        verifier(panierTest.estReservablePar(client), "Client peut reserver PanierReduit");
        verifier(!panierTest.estReservablePar(asso), "Association NE PEUT PAS reserver PanierReduit");
        verifier(!panierTest.estReservablePar(recycleur), "Recycleur NE PEUT PAS reserver PanierReduit non expire");

        System.out.println("\n=== 4. TESTS GESTIONPANIERS & EXPIRATION ===");
        GestionPaniers gestion = new GestionPaniers(new ServiceCsv("data_test"));
        gestion.ajouter(panierTest);
        gestion.ajouter(pGratuit);
        gestion.ajouter(pGratuitOuvert);
        gestion.ajouter(pFlashActif);

        PanierReduit pBientotExpire = new PanierReduit(6, primeur, 12.0, maintenant.minusMinutes(5), maintenant.minusHours(5), 0.50);
        pBientotExpire.ajouterProduit(new Produit("Fraises", 4, 0.5, demain));
        gestion.ajouter(pBientotExpire);

        ArrayList<Panier> pourClient = gestion.listerReservablesPar(client);
        verifier(pourClient.size() == 3, "Client voit 3 paniers reservables (Reduit, Gratuit ouvert, Flash)");
        verifier(Panier.STATUT_EXPIRE.equals(pBientotExpire.getStatut()), "Mise a jour automatique vers EXPIRE");

        ArrayList<Panier> pourAsso = gestion.listerReservablesPar(asso);
        verifier(pourAsso.size() == 2, "Association voit 2 paniers gratuits reservables");

        ArrayList<Panier> pourRecycleur = gestion.listerReservablesPar(recycleur);
        verifier(pourRecycleur.size() == 1 && pourRecycleur.get(0).getId().equals(6), "Recycleur voit uniquement le panier EXPIRE");

        verifier(gestion.listerParCommercant(boulangerie).size() == 3, "Boulangerie Essalem possede 3 paniers");
        verifier(gestion.listerParCommercant(primeur).size() == 2, "Primeur Bio possede 2 paniers");

        pFlashActif.setStatut(Panier.STATUT_RESERVE);
        boolean blocageSuppression = false;
        try {
            gestion.supprimer(pFlashActif.getId());
        } catch (IllegalStateException e) {
            blocageSuppression = true;
        }
        verifier(blocageSuppression, "Interdiction de supprimer un panier au statut RESERVE");

        System.out.println("\n==========================================");
        System.out.println("RESULTAT : " + testsReussis + " reussis / " + testsEchoues + " echoues");
    }
}