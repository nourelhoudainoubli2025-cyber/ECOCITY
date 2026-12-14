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

        this.serviceCsv = new ServiceCsv("data");
        GestionUtilisateurs gestionUtilisateurs = new GestionUtilisateurs(this.serviceCsv);
        this.gestionPaniers = new GestionPaniers(this.serviceCsv);
        this.gestionReservations =
                new GestionReservations(this.gestionPaniers, gestionUtilisateurs, this.serviceCsv);

        // 1. Chargement des donnees. L'ordre est obligatoire : les paniers referencent leurs commercants
        //    et les reservations referencent leurs beneficiaires et leurs paniers.
        gestionUtilisateurs.setUtilisateurs(this.serviceCsv.chargerUtilisateurs());
        this.gestionPaniers.setPaniers(this.serviceCsv.chargerPaniers(gestionUtilisateurs.getUtilisateurs()));
        this.gestionReservations.setReservations(this.serviceCsv.chargerReservations(
                gestionUtilisateurs.getUtilisateurs(), this.gestionPaniers.getPaniers()));

        // 2. Mises a jour au lancement : paniers expires, puis reservations non retirees (absences)
        this.gestionPaniers.mettreAJourExpirations();
        this.gestionReservations.traiterAbsences();

        // 3. Ecran de connexion : apres une connexion reussie, MainApp choisit l'ecran a ouvrir
        vueConnexion = new VueConnexionInscription(stage, gestionUtilisateurs, this::ouvrirEspace);
        vueConnexion.afficherConnexion();

        stage.setTitle("NOWASTE");
        stage.show();
    }

    /**
     * Ouvre l'espace de l'utilisateur connecte (Commercant ou Beneficiaire)
     * et relie le bouton de deconnexion a l'ecran de connexion.
     */
    private void ouvrirEspace(User utilisateur) {
        if ("Commercant".equals(utilisateur.getRoleLibelle())) {
            VueEspaceCommercant vueCommercant = new VueEspaceCommercant(
                    gestionPaniers, gestionReservations, (Commercant) utilisateur);
            vueCommercant.setSurDeconnexion(vueConnexion::afficherConnexion);
            vueCommercant.afficher(stage);
        } else {
            VueEspaceBeneficiaire vueBeneficiaire = new VueEspaceBeneficiaire(
                    gestionPaniers, gestionReservations, (Beneficiaire) utilisateur, serviceCsv);
            vueBeneficiaire.setSurDeconnexion(vueConnexion::afficherConnexion);
            vueBeneficiaire.afficher(stage);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}