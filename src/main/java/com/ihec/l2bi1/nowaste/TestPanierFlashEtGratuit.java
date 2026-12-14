package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.models.Association;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.PanierFlash;
import com.ihec.l2bi1.nowaste.models.PanierGratuit;
import com.ihec.l2bi1.nowaste.models.Produit;
import com.ihec.l2bi1.nowaste.models.Recycleur;
import com.ihec.l2bi1.nowaste.models.Valorisable;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TestPanierFlashEtGratuit {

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

    static void main(String[] args) {
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDate demain = LocalDate.now().plusDays(1);

        Commercant commercant = new Commercant(1, "essalem", "1234", "Boulangerie Essalem", "Centre-ville");
        Client client = new Client(10, "ali", "1234");
        Association asso = new Association(11, "croissant_rouge", "1234");
        Recycleur recycleur = new Recycleur(12, "green_compost", "1234");

        testerPanierFlash(commercant, client, asso, recycleur, maintenant, demain);
        testerPanierGratuit(commercant, client, asso, recycleur, maintenant, demain);
        testerProduitsEtImpact(commercant, maintenant, demain);

        System.out.println("\n==========================================");
        System.out.println("BILAN PANIER FLASH & GRATUIT : " + testsReussis + " reussis / " + testsEchoues + " echoues");
    }

    private static void testerPanierFlash(
            Commercant commercant, Client client, Association asso, Recycleur recycleur,
            LocalDateTime maintenant, LocalDate demain) {
        System.out.println("=== 1. PANIER FLASH ===");

        // heureLimite dans 1h (fenetre par defaut 2h -> bien en periode flash)
        PanierFlash flash = new PanierFlash(801, commercant, 20.0, maintenant.plusHours(1), maintenant, 0.50);
        flash.ajouterProduit(new Produit("Croissants", 5, 0.2, demain)); // 1.0 kg

        verifier(Boolean.TRUE.equals(flash.estEnPeriodeFlash()), "PanierFlash bien en periode flash");
        verifier(flash.calculerPrix() >= 0.0, "Prix calcule PanierFlash non negatif (" + flash.calculerPrix() + ")");
        // 20.0 * (1 - min(1.0, 0.50 + 0.20)) = 20.0 * 0.30 = 6.0
        verifier(Math.abs(flash.calculerPrix() - 6.0) < 0.001,
                "Remise totale plafonnee appliquee en periode flash (attendu 6.0, obtenu " + flash.calculerPrix() + ")");

        // Hors periode flash : heureLimite dans 5h (debutFlash dans 3h) -> retombe sur super.calculerPrix() (20 * 0.5 = 10.0)
        PanierFlash horsFlash = new PanierFlash(802, commercant, 20.0, maintenant.plusHours(5), maintenant, 0.50);
        verifier(Boolean.FALSE.equals(horsFlash.estEnPeriodeFlash()), "PanierFlash hors periode flash detecte");
        verifier(Math.abs(horsFlash.calculerPrix() - 10.0) < 0.001,
                "Hors periode flash, prix = prix reduit de base (attendu 10.0, obtenu " + horsFlash.calculerPrix() + ")");

        // Plafond a 0.0 si remise totale >= 1.0
        PanierFlash flashZero = new PanierFlash(803, commercant, 15.0, maintenant.plusHours(1), maintenant, 0.90);
        verifier(Math.abs(flashZero.calculerPrix() - 0.0) < 0.001,
                "Prix PanierFlash borne a 0.0 quand remise totale atteint 1.0");

        verifier(Boolean.TRUE.equals(flash.estReservablePar(client)), "Client peut reserver un PanierFlash actif");
        verifier(Boolean.FALSE.equals(flash.estReservablePar(asso)), "Association ne peut pas reserver un PanierFlash");
        verifier(Boolean.FALSE.equals(flash.estReservablePar(recycleur)), "Recycleur ne peut pas reserver un PanierFlash actif");
    }

    private static void testerPanierGratuit(
            Commercant commercant, Client client, Association asso, Recycleur recycleur,
            LocalDateTime maintenant, LocalDate demain) {
        System.out.println("\n=== 2. PANIER GRATUIT & FENETRE 2H ===");

        // Panier gratuit recent (publie il y a 30 min -> dans la fenetre de priorite de 2h)
        PanierGratuit gratuitRecent = new PanierGratuit(804, commercant, 8.0, maintenant.plusHours(3), maintenant.minusMinutes(30));
        gratuitRecent.ajouterProduit(new Produit("Pain complet", 2, 1.0, demain)); // 2.0 kg

        verifier(Math.abs(gratuitRecent.calculerPrix() - 0.0) < 0.001, "Prix calcule PanierGratuit = 0.0");
        verifier(Boolean.TRUE.equals(gratuitRecent.estReservablePar(asso)), "Association prioritaire pendant les 2 premieres heures");
        verifier(Boolean.FALSE.equals(gratuitRecent.estReservablePar(client)), "Client bloque pendant les 2 premieres heures de priorite");

        // Panier gratuit plus ancien (publie il y a 3h -> fenetre de 2h depassee)
        PanierGratuit gratuitAncien = new PanierGratuit(805, commercant, 8.0, maintenant.plusHours(3), maintenant.minusHours(3));
        gratuitAncien.ajouterProduit(new Produit("Baguettes", 3, 0.5, demain)); // 1.5 kg

        verifier(Boolean.TRUE.equals(gratuitAncien.estReservablePar(client)), "Client peut reserver un PanierGratuit apres 2h");
        verifier(Boolean.TRUE.equals(gratuitAncien.estReservablePar(asso)), "Association peut toujours reserver un PanierGratuit");
        verifier(Boolean.FALSE.equals(gratuitAncien.estReservablePar(recycleur)), "Recycleur ne collecte pas un panier non expire");
    }

    private static void testerProduitsEtImpact(Commercant commercant, LocalDateTime maintenant, LocalDate demain) {
        System.out.println("\n=== 3. PRODUIT NUL & CALCUL VALORISABLE ===");

        PanierGratuit panier = new PanierGratuit(806, commercant, 10.0, maintenant.plusHours(2), maintenant);
        boolean exceptionLevee = false;
        try {
            panier.ajouterProduit(null);
        } catch (IllegalArgumentException e) {
            exceptionLevee = true;
        }
        verifier(exceptionLevee, "ajouterProduit(null) rejette proprement avec IllegalArgumentException");

        panier.ajouterProduit(new Produit("Pommes", 4, 0.5, demain)); // 2.0 kg
        verifier(Math.abs(panier.calculerKgSauves() - 2.0) < 0.001, "Poids conserve = 2.0 kg");
        verifier(Math.abs(panier.calculerCO2Evite() - (2.0 * Valorisable.FACTEUR_CO2_PAR_KG)) < 0.001,
                "CO2 calcule correctement via Valorisable");

        PanierGratuit expire = new PanierGratuit(807, commercant, 5.0, maintenant.minusMinutes(10), maintenant.minusHours(4));
        expire.verifierExpiration();
        verifier(Panier.STATUT_EXPIRE.equals(expire.getStatut()), "Panier passe bien au statut EXPIRE quand l'echeance est depassee");
    }
}