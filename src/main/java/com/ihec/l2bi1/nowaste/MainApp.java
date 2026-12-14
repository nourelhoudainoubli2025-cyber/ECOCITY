package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.GestionPaniers;
import com.ihec.l2bi1.nowaste.control.GestionReservations;
import com.ihec.l2bi1.nowaste.control.GestionUtilisateurs;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.User;
import com.ihec.l2bi1.nowaste.view.VueConnexionInscription;
import com.ihec.l2bi1.nowaste.view.VueEspaceBeneficiaire;
import com.ihec.l2bi1.nowaste.view.VueEspaceCommercant;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage stage;
    private VueConnexionInscription vueConnexion;
    private ServiceCsv serviceCsv;
    private GestionPaniers gestionPaniers;
    private GestionReservations gestionReservations;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        serviceCsv = new ServiceCsv("data");
        GestionUtilisateurs gestionUtilisateurs = new GestionUtilisateurs(serviceCsv);
        gestionPaniers = new GestionPaniers(serviceCsv);
        gestionReservations =
                new GestionReservations(gestionPaniers, gestionUtilisateurs, serviceCsv);

        // 1. Chargement des donnees. L'ordre est obligatoire : les paniers referencent leurs commercants
        //    et les reservations referencent leurs beneficiaires et leurs paniers.
        gestionUtilisateurs.setUtilisateurs(serviceCsv.chargerUtilisateurs());
        gestionPaniers.setPaniers(serviceCsv.chargerPaniers(gestionUtilisateurs.getUtilisateurs()));
        gestionReservations.setReservations(serviceCsv.chargerReservations(
                gestionUtilisateurs.getUtilisateurs(), gestionPaniers.getPaniers()));

        // 2. Mises a jour au lancement : paniers expires, puis reservations non retirees (absences)
        gestionPaniers.mettreAJourExpirations();
        gestionReservations.traiterAbsences();

        // 3. Ecran de connexion : apres une connexion reussie, MainApp choisit l'ecran a ouvrir
        vueConnexion = new VueConnexionInscription(stage, gestionUtilisateurs, this::ouvrirEspace);
        vueConnexion.afficherConnexion();

        stage.setTitle("NOWASTE");
        stage.show();
    }

    /**
     * Ouvre l'espace de l'utilisateur connecte : espace commercant pour un commercant,
     * espace beneficiaire pour un client, une association ou un recycleur.
     * Le bouton « Se deconnecter » de chaque espace revient a l'ecran de connexion.
     */
    private void ouvrirEspace(User utilisateur) {
        Runnable retourConnexion = () -> vueConnexion.afficherConnexion();
        if ("Commercant".equals(utilisateur.getRoleLibelle())) {
            VueEspaceCommercant espace =
                    new VueEspaceCommercant(gestionPaniers, gestionReservations, (Commercant) utilisateur);
            espace.setSurDeconnexion(retourConnexion);
            espace.afficher(stage);
        } else {
            VueEspaceBeneficiaire espace = new VueEspaceBeneficiaire(
                    gestionPaniers, gestionReservations, (Beneficiaire) utilisateur, serviceCsv);
            espace.setSurDeconnexion(retourConnexion);
            espace.afficher(stage);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
