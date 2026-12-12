package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.GestionUtilisateurs;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.Association;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Recycleur;
import com.ihec.l2bi1.nowaste.models.User;

import java.util.ArrayList;

/** Test console de l'inscription, de la connexion et de la hierarchie des utilisateurs. */
public class TestUtilisateurs {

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

    private static boolean refuse(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        GestionUtilisateurs gestion = new GestionUtilisateurs(new ServiceCsv("data_test"));

        Client hadil = new Client(null, "Hadil", "abcd");
        Association croissant = new Association(null, "croissant_vert", "1234");
        Recycleur compost = new Recycleur(null, "compost_sfax", "1234");
        Commercant boulangerie = new Commercant(null, "essalem", "1234", "Boulangerie Essalem", "Centre-ville");

        // Inscription
        gestion.ajouter(hadil);
        gestion.ajouter(croissant);
        gestion.ajouter(compost);
        gestion.ajouter(boulangerie);
        verifier(gestion.lister().size() == 4, "4 utilisateurs inscrits (un par role)");
        verifier(hadil.getId() == 1 && boulangerie.getId() == 4, "les identifiants sont generes dans l'ordre");
        verifier(refuse(() -> gestion.ajouter(new Client(null, "HADIL", "autre"))),
                "un pseudo deja pris est refuse, meme avec d'autres majuscules");
        verifier(refuse(() -> gestion.ajouter(null)), "un utilisateur null est refuse");
        verifier(refuse(() -> gestion.ajouter(new Client(1, "nouveau", "1234"))), "un identifiant deja utilise est refuse");
        verifier(gestion.lister().size() == 4, "les inscriptions refusees ne modifient pas la liste");
        verifier(gestion.pseudoExiste("essalem") && gestion.pseudoExiste("  Essalem "), "pseudoExiste trouve un pseudo existant");
        verifier(!gestion.pseudoExiste("inconnu") && !gestion.pseudoExiste(null) && !gestion.pseudoExiste("  "),
                "pseudoExiste est faux pour un pseudo inconnu, null ou vide");

        // Controles dans User
        verifier(refuse(() -> new Client(null, "", "1234")), "un pseudo vide est refuse");
        verifier(refuse(() -> new Client(null, "a;b", "1234")), "un pseudo avec ';' est refuse (casserait le CSV)");
        verifier(refuse(() -> new Client(null, "bob", "  ")), "un mot de passe vide est refuse");
        verifier(refuse(() -> hadil.setPseudo(null)), "setPseudo(null) est refuse");
        verifier("Hadil".equals(new Client(null, "  Hadil ", "x").getPseudo()), "le pseudo est nettoye des espaces autour");
        verifier(hadil.verifierMotDePasse("abcd") && !hadil.verifierMotDePasse("ABCD") && !hadil.verifierMotDePasse(null),
                "verifierMotDePasse est sensible a la casse et accepte null");

        // Connexion
        User connecte = gestion.seConnecter("hadil", "abcd");
        verifier(connecte == hadil, "seConnecter retourne l'objet stocke (pas une copie)");
        verifier(gestion.seConnecter("hadil", "faux") == null, "mauvais mot de passe : null");
        verifier(gestion.seConnecter("inconnu", "abcd") == null, "pseudo inconnu : null");
        verifier(gestion.seConnecter(null, null) == null, "connexion avec null : null");

        // Polymorphisme
        ArrayList<User> tous = gestion.lister();
        verifier("Client".equals(tous.get(0).getRoleLibelle()) && "Association".equals(tous.get(1).getRoleLibelle())
                && "Recycleur".equals(tous.get(2).getRoleLibelle()) && "Commercant".equals(tous.get(3).getRoleLibelle()),
                "getRoleLibelle differe selon la sous-classe");
        verifier(((Beneficiaire) tous.get(0)).getMaxReservations() == 3
                        && ((Beneficiaire) tous.get(1)).getMaxReservations() == 5
                        && ((Beneficiaire) tous.get(2)).getMaxReservations() == Integer.MAX_VALUE,
                "limites de reservation : client 3, association 5, recycleur illimite");

        // Modification, suppression, copie de la liste
        verifier(refuse(() -> croissant.setPseudo("essalem")) == false, "setPseudo seul ne verifie pas l'unicite (c'est modifier qui le fait)");
        croissant.setPseudo("essalem");
        verifier(refuse(() -> gestion.modifier(croissant)), "modifier refuse un pseudo deja pris par un autre compte");
        croissant.setPseudo("croissant_vert");
        gestion.modifier(croissant);
        verifier(gestion.rechercher(2) == croissant, "modifier sur place garde le meme objet dans la liste");
        Client remplacant = new Client(1, "hadil_b", "abcd");
        gestion.modifier(remplacant);
        verifier(gestion.rechercher(1) == remplacant && !gestion.pseudoExiste("hadil"), "modifier remplace l'objet de meme id");
        verifier(refuse(() -> gestion.modifier(new Client(99, "x", "y"))), "modifier refuse un identifiant inconnu");
        ArrayList<User> copie = gestion.lister();
        copie.clear();
        verifier(gestion.lister().size() == 4, "lister retourne une copie : vider la copie ne vide pas la liste");
        gestion.supprimer(3);
        verifier(gestion.rechercher(3) == null && gestion.lister().size() == 3, "supprimer retire l'utilisateur");
        gestion.supprimer(42);
        gestion.supprimer(null);
        verifier(gestion.lister().size() == 3, "supprimer un identifiant inconnu ou null ne fait rien");
        Client apres = new Client(null, "nouveau", "1234");
        gestion.ajouter(apres);
        verifier(apres.getId() == 5, "l'identifiant suivant ne reutilise pas un identifiant deja pris (max + 1)");

        // Liste chargee depuis un fichier contenant un null
        ArrayList<User> chargee = new ArrayList<>();
        chargee.add(null);
        chargee.add(new Client(7, "charge", "1234"));
        gestion.setUtilisateurs(chargee);
        verifier(gestion.seConnecter("charge", "1234") != null && gestion.seConnecter("zzz", "1") == null,
                "une liste contenant un null ne fait pas planter la connexion");
        gestion.setUtilisateurs(null);
        verifier(gestion.lister().isEmpty(), "setUtilisateurs(null) donne une liste vide");

        System.out.println();
        System.out.println(testsReussis + " reussis, " + testsEchoues + " echoues.");
        if (testsEchoues > 0) {
            System.exit(1);
        }
    }
}
