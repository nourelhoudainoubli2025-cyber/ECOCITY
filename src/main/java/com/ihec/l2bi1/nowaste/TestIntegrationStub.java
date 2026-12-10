package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.GestionPaniers;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.Association;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.PanierGratuit;
import com.ihec.l2bi1.nowaste.models.PanierReduit;
import com.ihec.l2bi1.nowaste.models.Produit;
import com.ihec.l2bi1.nowaste.models.Recycleur;
import com.ihec.l2bi1.nowaste.models.Valorisable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestIntegrationStub {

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

    /**
     * Bouchon minimal en memoire simulant le module Reservations en attendant la branche de Nour.
     */
    private static class StubReservations {
        private final Map<Integer, Beneficiaire> reservationsParPanier = new HashMap<>();

        boolean reserver(Panier panier, Beneficiaire beneficiaire) {
            if (panier == null || beneficiaire == null) {
                return false;
            }
            if (!Boolean.TRUE.equals(panier.estReservablePar(beneficiaire))) {
                return false;
            }
            if (reservationsParPanier.containsKey(panier.getId())) {
                return false;
            }
            panier.setStatut(Panier.STATUT_RESERVE);
            reservationsParPanier.put(panier.getId(), beneficiaire);
            return true;
        }

        boolean annuler(Panier panier) {
            if (panier == null || !reservationsParPanier.containsKey(panier.getId())) {
                return false;
            }
            reservationsParPanier.remove(panier.getId());
            if (Panier.STATUT_RESERVE.equals(panier.getStatut())) {
                panier.setStatut(Panier.STATUT_DISPONIBLE);
            }
            return true;
        }

        boolean confirmerRecuperation(Panier panier) {
            if (panier == null || !reservationsParPanier.containsKey(panier.getId())) {
                return false;
            }
            Beneficiaire b = reservationsParPanier.get(panier.getId());
            panier.setStatut(Panier.STATUT_RECUPERE);
            double kg = panier.calculerKgSauves();
            double co2 = panier.calculerCO2Evite();
            b.setNbPaniers(b.getNbPaniers() + 1);
            b.setKgSauves(b.getKgSauves() + kg);
            b.setCo2Evite(b.getCo2Evite() + co2);
            return true;
        }

        boolean collecterExpire(Panier panier, Recycleur recycleur) {
            if (panier == null || recycleur == null) {
                return false;
            }
            panier.verifierExpiration();
            if (!Boolean.TRUE.equals(panier.estReservablePar(recycleur))) {
                return false;
            }
            panier.setStatut(Panier.STATUT_RECUPERE);
            double kg = panier.calculerKgSauves();
            double co2 = panier.calculerCO2Evite();
            recycleur.setNbPaniers(recycleur.getNbPaniers() + 1);
            recycleur.setKgSauves(recycleur.getKgSauves() + kg);
            recycleur.setCo2Evite(recycleur.getCo2Evite() + co2);
            return true;
        }
    }

    static void main(String[] args) {
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDate demain = LocalDate.now().plusDays(1);

        Commercant boulangerie = new Commercant(1, "essalem", "1234", "Boulangerie Essalem", "Centre-ville");
        Client client = new Client(10, "ali", "1234");
        Association asso = new Association(11, "croissant_rouge", "1234");
        Recycleur recycleur = new Recycleur(12, "green_compost", "1234");

        GestionPaniers gestion = new GestionPaniers(new ServiceCsv("data_test"));
        StubReservations stubRes = new StubReservations();

        PanierReduit panierClient = simulerReservationEtAnnulation(gestion, stubRes, boulangerie, client, asso, maintenant, demain);
        PanierReduit panierRecupere = simulerReservationEtRecuperation(gestion, stubRes, boulangerie, client, maintenant, demain);
        PanierGratuit panierExpire = simulerExpirationEtCollecteRecycleur(gestion, stubRes, boulangerie, recycleur, maintenant, demain);

        List<Panier> paniersTest = List.of(panierClient, panierRecupere, panierExpire);
        simulerCalculGlobalImpact(paniersTest, client, recycleur);

        System.out.println("\n==========================================");
        System.out.println("BILAN INTEGRATION STUB : " + testsReussis + " reussis / " + testsEchoues + " echoues");
    }

    private static PanierReduit simulerReservationEtAnnulation(
            GestionPaniers gestion, StubReservations stubRes,
            Commercant boulangerie, Client client, Association asso,
            LocalDateTime maintenant, LocalDate demain) {
        System.out.println("=== 1. RESERVATION & ANNULATION ===");

        PanierReduit panierClient = new PanierReduit(701, boulangerie, 12.0, maintenant.plusHours(4), maintenant, 0.50);
        panierClient.ajouterProduit(new Produit("Pain de mie", 2, 0.5, demain)); // 1.0 kg
        gestion.ajouter(panierClient);

        verifier(!stubRes.reserver(panierClient, asso), "Association refusee sur PanierReduit");
        verifier(stubRes.reserver(panierClient, client), "Client peut reserver un PanierReduit disponible");
        verifier(Panier.STATUT_RESERVE.equals(panierClient.getStatut()), "Statut passe bien a RESERVE");
        verifier(!gestion.listerReservablesPar(client).contains(panierClient), "Panier RESERVE retire des reservables");

        verifier(stubRes.annuler(panierClient), "Annulation de reservation reussie");
        verifier(Panier.STATUT_DISPONIBLE.equals(panierClient.getStatut()), "Statut revient a DISPONIBLE apres annulation");
        verifier(gestion.listerReservablesPar(client).contains(panierClient), "Panier de nouveau visible pour le Client");

        return panierClient;
    }

    private static PanierReduit simulerReservationEtRecuperation(
            GestionPaniers gestion, StubReservations stubRes,
            Commercant boulangerie, Client client,
            LocalDateTime maintenant, LocalDate demain) {
        System.out.println("\n=== 2. RESERVATION & CONFIRMATION RECUPERATION ===");

        PanierReduit panier = new PanierReduit(702, boulangerie, 10.0, maintenant.plusHours(3), maintenant, 0.40);
        panier.ajouterProduit(new Produit("Brioches", 4, 0.25, demain)); // 1.0 kg -> 2.5 kg CO2
        gestion.ajouter(panier);

        verifier(stubRes.reserver(panier, client), "Reservation confirmee pour le Client");
        verifier(stubRes.confirmerRecuperation(panier), "Recuperation confirmee par le Client");
        verifier(Panier.STATUT_RECUPERE.equals(panier.getStatut()), "Statut final = RECUPERE");
        verifier(Math.abs(client.getKgSauves() - 1.0) < 0.001, "Client cumule +1.0 kg sauve");
        verifier(Math.abs(client.getCo2Evite() - 2.5) < 0.001, "Client cumule +2.5 kg de CO2 evite");

        return panier;
    }

    private static PanierGratuit simulerExpirationEtCollecteRecycleur(
            GestionPaniers gestion, StubReservations stubRes,
            Commercant boulangerie, Recycleur recycleur,
            LocalDateTime maintenant, LocalDate demain) {
        System.out.println("\n=== 3. EXPIRATION & COLLECTE RECYCLEUR ===");

        PanierGratuit panierExpire = new PanierGratuit(703, boulangerie, 6.0, maintenant.minusMinutes(15), maintenant.minusHours(5));
        panierExpire.ajouterProduit(new Produit("Legumes varies", 2, 1.5, demain)); // 3.0 kg -> 7.5 kg CO2
        gestion.ajouter(panierExpire);

        verifier(stubRes.collecterExpire(panierExpire, recycleur), "Recycleur collecte le panier expire");
        verifier(Panier.STATUT_RECUPERE.equals(panierExpire.getStatut()), "Panier expire passe a RECUPERE apres collecte");
        verifier(Math.abs(recycleur.getKgSauves() - 3.0) < 0.001, "Recycleur cumule +3.0 kg collectes");
        verifier(Math.abs(recycleur.getCo2Evite() - 7.5) < 0.001, "Recycleur cumule +7.5 kg de CO2 evite");

        return panierExpire;
    }

    private static void simulerCalculGlobalImpact(List<Panier> paniersTest, Client client, Recycleur recycleur) {
        System.out.println("\n=== 4. CALCUL GLOBAL D'IMPACT (VALORISABLE) ===");

        ArrayList<Valorisable> elements = new ArrayList<>(paniersTest);
        elements.add(client);
        elements.add(recycleur);

        double totalKg = 0.0;
        double totalCo2 = 0.0;
        for (Valorisable v : elements) {
            totalKg += v.calculerKgSauves();
            totalCo2 += v.calculerCO2Evite();
        }

        verifier(totalKg > 0.0, "Total global kg sauves positif (" + totalKg + " kg)");
        verifier(Math.abs(totalCo2 - (totalKg * Valorisable.FACTEUR_CO2_PAR_KG)) < 0.01,
                "CO2 global coherent avec le facteur de conversion (" + totalCo2 + " kg CO2)");
    }
}