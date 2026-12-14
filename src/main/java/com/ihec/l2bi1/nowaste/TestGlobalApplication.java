package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.GestionPaniers;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.Association;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.PanierFlash;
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

public class TestGlobalApplication {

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

    private static boolean classeDisponible(String nomComplet) {
        try {
            Class.forName(nomComplet);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * Simulation locale du flux applicatif complet :
     * publication -> reservation -> recuperation / expiration / recyclage -> bilan CO2.
     */
    private static class FluxGlobalSimule {
        private final Map<Integer, Beneficiaire> reservations = new HashMap<>();

        boolean reserver(Panier panier, Beneficiaire beneficiaire) {
            if (panier == null || beneficiaire == null) {
                return false;
            }
            panier.verifierExpiration();
            if (!Boolean.TRUE.equals(panier.estReservablePar(beneficiaire))) {
                return false;
            }
            if (!Panier.STATUT_DISPONIBLE.equals(panier.getStatut()) || reservations.containsKey(panier.getId())) {
                return false;
            }
            panier.setStatut(Panier.STATUT_RESERVE);
            reservations.put(panier.getId(), beneficiaire);
            return true;
        }

        boolean annulerReservation(Panier panier) {
            if (panier == null || !reservations.containsKey(panier.getId())) {
                return false;
            }
            reservations.remove(panier.getId());
            if (Panier.STATUT_RESERVE.equals(panier.getStatut())) {
                panier.setStatut(Panier.STATUT_DISPONIBLE);
            }
            return true;
        }

        boolean finaliserRecuperation(Panier panier) {
            if (panier == null || !reservations.containsKey(panier.getId())) {
                return false;
            }
            Beneficiaire beneficiaire = reservations.get(panier.getId());
            panier.setStatut(Panier.STATUT_RECUPERE);
            beneficiaire.setNbPaniers(beneficiaire.getNbPaniers() + 1);
            beneficiaire.setKgSauves(beneficiaire.getKgSauves() + panier.calculerKgSauves());
            beneficiaire.setCo2Evite(beneficiaire.getCo2Evite() + panier.calculerCO2Evite());
            return true;
        }

        boolean recyclerPanierExpire(Panier panier, Recycleur recycleur) {
            if (panier == null || recycleur == null) {
                return false;
            }
            panier.verifierExpiration();
            if (!Boolean.TRUE.equals(panier.estReservablePar(recycleur))) {
                return false;
            }
            panier.setStatut(Panier.STATUT_RECUPERE);
            recycleur.setNbPaniers(recycleur.getNbPaniers() + 1);
            recycleur.setKgSauves(recycleur.getKgSauves() + panier.calculerKgSauves());
            recycleur.setCo2Evite(recycleur.getCo2Evite() + panier.calculerCO2Evite());
            return true;
        }
    }

    static void main(String[] args) {
        if (args.length > 0) {
            System.out.println("Arguments recus : " + String.join(", ", args));
        }

        LocalDateTime maintenant = LocalDateTime.now();
        LocalDate demain = LocalDate.now().plusDays(1);

        verifierModulesProjet();

        Commercant commercant = new Commercant(1, "essalem", "1234", "Boulangerie Essalem", "Centre-ville");
        Client client = new Client(10, "ali", "1234");
        Association association = new Association(11, "croissant_rouge", "1234");
        Recycleur recycleur = new Recycleur(12, "green_compost", "1234");

        GestionPaniers gestion = new GestionPaniers(new ServiceCsv("data_global_test"));
        FluxGlobalSimule flux = new FluxGlobalSimule();

        List<Panier> catalogueGlobal = simulerScenarioGlobal(
                gestion, flux, commercant, client, association, recycleur, maintenant, demain
        );
        simulerTableauDeBordImpact(catalogueGlobal, client, association, recycleur);

        System.out.println("\n==========================================");
        System.out.println("BILAN TEST GLOBAL : " + testsReussis + " reussis / " + testsEchoues + " echoues");
    }

    private static void verifierModulesProjet() {
        System.out.println("=== 1. VERIFICATION ARCHITECTURE & POINT D'ENTREE ===");
        verifier(classeDisponible("com.ihec.l2bi1.nowaste.MainApp"), "Point d'entree JavaFX MainApp present");
        verifier(classeDisponible("com.ihec.l2bi1.nowaste.control.GestionPaniers"), "Controleur GestionPaniers present");
        verifier(classeDisponible("com.ihec.l2bi1.nowaste.control.ServiceCsv"), "ServiceCsv present");
        verifier(classeDisponible("com.ihec.l2bi1.nowaste.models.Valorisable"), "Interface Valorisable presente");
    }

    private static List<Panier> simulerScenarioGlobal(
            GestionPaniers gestion, FluxGlobalSimule flux,
            Commercant commercant, Client client, Association association, Recycleur recycleur,
            LocalDateTime maintenant, LocalDate demain) {
        System.out.println("\n=== 2. SCENARIO GLOBAL DE BOUT EN BOUT ===");

        // A. Panier reduit reserve puis annule, puis reserve et recupere par le client
        PanierReduit panierReduit = new PanierReduit(901, commercant, 14.0, maintenant.plusHours(4), maintenant, 0.50);
        panierReduit.ajouterProduit(new Produit("Pain de campagne", 2, 0.75, demain)); // 1.5 kg
        gestion.ajouter(panierReduit);

        verifier(flux.reserver(panierReduit, client), "Client reserve le PanierReduit");
        verifier(flux.annulerReservation(panierReduit), "Client annule sa reservation");
        verifier(Panier.STATUT_DISPONIBLE.equals(panierReduit.getStatut()), "PanierReduit redevenu DISPONIBLE");
        verifier(flux.reserver(panierReduit, client), "Client re-reserve le PanierReduit");
        verifier(flux.finaliserRecuperation(panierReduit), "Client recupere le PanierReduit");
        verifier(Panier.STATUT_RECUPERE.equals(panierReduit.getStatut()), "Statut final PanierReduit = RECUPERE");

        // B. Panier flash en periode active (fenetre 2h -> heureLimite dans 1h)
        PanierFlash panierFlash = new PanierFlash(902, commercant, 20.0, maintenant.plusHours(1), maintenant, 0.40);
        panierFlash.ajouterProduit(new Produit("Viennoiseries", 4, 0.25, demain)); // 1.0 kg
        gestion.ajouter(panierFlash);

        verifier(Boolean.TRUE.equals(panierFlash.estEnPeriodeFlash()), "PanierFlash bien actif");
        verifier(Math.abs(panierFlash.calculerPrix() - 8.0) < 0.001, "Prix PanierFlash = 8.0 (remise 0.40 + 0.20)");
        verifier(flux.reserver(panierFlash, client), "Client reserve le PanierFlash");
        verifier(flux.finaliserRecuperation(panierFlash), "Client recupere le PanierFlash");

        // C. Panier gratuit prioritaire pour Association (< 2h)
        PanierGratuit panierGratuit = new PanierGratuit(903, commercant, 10.0, maintenant.plusHours(3), maintenant.minusMinutes(20));
        panierGratuit.ajouterProduit(new Produit("Fruits de saison", 2, 1.0, demain)); // 2.0 kg
        gestion.ajouter(panierGratuit);

        verifier(!flux.reserver(panierGratuit, client), "Client bloque pendant la priorite Association (< 2h)");
        verifier(flux.reserver(panierGratuit, association), "Association reserve le PanierGratuit prioritaire");
        verifier(flux.finaliserRecuperation(panierGratuit), "Association recupere le PanierGratuit");

        // D. Panier expire collecte par le recycleur
        PanierGratuit panierExpire = new PanierGratuit(904, commercant, 8.0, maintenant.minusMinutes(20), maintenant.minusHours(4));
        panierExpire.ajouterProduit(new Produit("Invendus legumerie", 3, 1.0, demain)); // 3.0 kg
        gestion.ajouter(panierExpire);

        verifier(flux.recyclerPanierExpire(panierExpire, recycleur), "Recycleur collecte le panier expire");
        verifier(Panier.STATUT_RECUPERE.equals(panierExpire.getStatut()), "Panier expire passe a RECUPERE apres recyclage");

        return List.of(panierReduit, panierFlash, panierGratuit, panierExpire);
    }

    private static void simulerTableauDeBordImpact(
            List<Panier> paniers, Client client, Association association, Recycleur recycleur) {
        System.out.println("\n=== 3. BILAN GLOBAL IMPACT & BENEFICIAIRES ===");

        List<Valorisable> tousLesValorisables = new ArrayList<>(paniers);
        tousLesValorisables.add(client);
        tousLesValorisables.add(association);
        tousLesValorisables.add(recycleur);

        double kgCumules = 0.0;
        double co2Cumule = 0.0;
        for (Valorisable v : tousLesValorisables) {
            kgCumules += v.calculerKgSauves();
            co2Cumule += v.calculerCO2Evite();
        }

        verifier(client.getNbPaniers() == 2, "Client a bien recupere 2 paniers (obtenu " + client.getNbPaniers() + ")");
        verifier(association.getNbPaniers() == 1, "Association a bien recupere 1 panier (obtenu " + association.getNbPaniers() + ")");
        verifier(recycleur.getNbPaniers() == 1, "Recycleur a bien collecte 1 panier (obtenu " + recycleur.getNbPaniers() + ")");
        verifier(kgCumules > 0.0, "Poids global valorise positif (" + kgCumules + " kg)");
        verifier(Math.abs(co2Cumule - (kgCumules * Valorisable.FACTEUR_CO2_PAR_KG)) < 0.01,
                "CO2 global coherent (" + co2Cumule + " kg CO2)");
    }
}