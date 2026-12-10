package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.models.Association;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Recycleur;
import com.ihec.l2bi1.nowaste.models.User;
import com.ihec.l2bi1.nowaste.models.Valorisable;

import java.util.ArrayList;

public class TestModelesUtilisateurs {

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
        Commercant commercant = new Commercant(1, "essalem", "1234", "Boulangerie Essalem", "Centre-ville");
        Client client = new Client(10, "ali", "1234");
        Association asso = new Association(11, "croissant_rouge", "1234");
        Recycleur recycleur = new Recycleur(12, "green_compost", "1234");

        testerAttributsEtValeursInitiales(commercant, client, asso, recycleur);
        testerPolymorphismeBeneficiaires(client, asso, recycleur);
        testerValorisableEtResumeImpact(client, asso, recycleur);
        testerCollectionUsers(commercant, client, asso, recycleur);

        System.out.println("\n==========================================");
        System.out.println("BILAN MODELES UTILISATEURS : " + testsReussis + " reussis / " + testsEchoues + " echoues");
    }

    private static void testerAttributsEtValeursInitiales(
            Commercant commercant, Client client, Association asso, Recycleur recycleur) {
        System.out.println("=== 1. ATTRIBUTS & VALEURS INITIALES ===");

        verifier(Integer.valueOf(1).equals(commercant.getId()), "Commercant id = 1");
        verifier("essalem".equals(commercant.getPseudo()), "Commercant pseudo = essalem");
        verifier("Boulangerie Essalem".equals(commercant.getNomCommerce()), "Commercant nomCommerce conserve");
        verifier("Centre-ville".equals(commercant.getAdresse()), "Commercant adresse conservee");

        verifier(Integer.valueOf(10).equals(client.getId()) && "ali".equals(client.getPseudo()), "Client initialise correctement");
        verifier(Integer.valueOf(11).equals(asso.getId()) && "croissant_rouge".equals(asso.getPseudo()), "Association initialisee correctement");
        verifier(Integer.valueOf(12).equals(recycleur.getId()) && "green_compost".equals(recycleur.getPseudo()), "Recycleur initialise correctement");

        verifier(Integer.valueOf(0).equals(client.getAbsences()), "Absences initiales du Client = 0");
        verifier(Integer.valueOf(0).equals(client.getNbPaniers()), "Nombre de paniers initial du Client = 0");
        verifier(Math.abs(client.getKgSauves() - 0.0) < 0.001, "Kg sauves initial du Client = 0.0");
        verifier(Math.abs(client.getCo2Evite() - 0.0) < 0.001, "CO2 evite initial du Client = 0.0");
        verifier(client.getDateFinSuspension() == null, "dateFinSuspension initiale = null");
    }

    private static void testerPolymorphismeBeneficiaires(Client client, Association asso, Recycleur recycleur) {
        System.out.println("\n=== 2. POLYMORPHISME BENEFICIAIRES (SANS INSTANCEOF) ===");

        // Circuit public
        verifier(Boolean.TRUE.equals(client.participeAuCircuitPublic()), "Client participe au circuit public");
        verifier(Boolean.FALSE.equals(asso.participeAuCircuitPublic()), "Association ne participe pas au circuit public");
        verifier(Boolean.FALSE.equals(recycleur.participeAuCircuitPublic()), "Recycleur ne participe pas au circuit public");

        // Priorite
        verifier(Boolean.TRUE.equals(asso.estPrioritaire()), "Association est prioritaire");
        verifier(Boolean.FALSE.equals(client.estPrioritaire()), "Client n'est pas prioritaire");
        verifier(Boolean.FALSE.equals(recycleur.estPrioritaire()), "Recycleur n'est pas prioritaire");

        // Collecte des paniers expires
        verifier(Boolean.TRUE.equals(recycleur.collecteExpires()), "Recycleur collecte les paniers expires");
        verifier(Boolean.FALSE.equals(client.collecteExpires()), "Client ne collecte pas les paniers expires");
        verifier(Boolean.FALSE.equals(asso.collecteExpires()), "Association ne collecte pas les paniers expires");

        // Quotas maximaux de reservations
        Integer maxClient = client.getMaxReservations();
        Integer maxAsso = asso.getMaxReservations();
        Integer maxRecycleur = recycleur.getMaxReservations();
        verifier(maxClient != null && maxClient > 0, "Client a un quota max de reservations positif (" + maxClient + ")");
        verifier(maxAsso != null && maxAsso > 0, "Association a un quota max de reservations positif (" + maxAsso + ")");
        verifier(maxRecycleur != null && maxRecycleur > 0, "Recycleur a un quota max de reservations positif (" + maxRecycleur + ")");
    }

    private static void testerValorisableEtResumeImpact(Client client, Association asso, Recycleur recycleur) {
        System.out.println("\n=== 3. INTERFACE VALORISABLE & RESUME D'IMPACT ===");

        ArrayList<Valorisable> valorisables = new ArrayList<>();
        valorisables.add(client);
        valorisables.add(asso);
        valorisables.add(recycleur);

        double totalKg = 0.0;
        double totalCo2 = 0.0;
        for (Valorisable v : valorisables) {
            totalKg += v.calculerKgSauves();
            totalCo2 += v.calculerCO2Evite();
        }

        verifier(Math.abs(totalKg - 0.0) < 0.001, "Total kg sauves initial sur liste Valorisable = 0.0");
        verifier(Math.abs(totalCo2 - 0.0) < 0.001, "Total CO2 evite initial sur liste Valorisable = 0.0");

        client.setNbPaniers(2);
        client.setKgSauves(3.5);
        client.setCo2Evite(8.75);
        String resume = client.getResumeImpact();
        verifier(resume != null && resume.contains("3.5") && resume.contains("8.75"),
                "getResumeImpact() reflète les valeurs mises a jour (" + resume + ")");
    }

    private static void testerCollectionUsers(
            Commercant commercant, Client client, Association asso, Recycleur recycleur) {
        System.out.println("\n=== 4. COLLECTION POLYMORPHE USER ===");

        ArrayList<User> utilisateurs = new ArrayList<>();
        utilisateurs.add(commercant);
        utilisateurs.add(client);
        utilisateurs.add(asso);
        utilisateurs.add(recycleur);

        int nbBeneficiairesPublics = 0;
        for (User u : utilisateurs) {
            if (u instanceof Beneficiaire) {
                Beneficiaire b = (Beneficiaire) u;
                if (Boolean.TRUE.equals(b.participeAuCircuitPublic())) {
                    nbBeneficiairesPublics++;
                }
            }
        }
        // Note : on évite instanceof dans le code métier ; ici le test vérifie juste qu'un seul compte
        // de la liste participe au circuit public (Client).
        verifier(nbBeneficiairesPublics == 1, "Un seul utilisateur de la liste participe au circuit public (Client)");
    }
}