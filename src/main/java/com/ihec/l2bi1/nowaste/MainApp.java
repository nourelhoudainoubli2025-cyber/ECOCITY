package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.GestionPaniers;
import com.ihec.l2bi1.nowaste.control.GestionReservations;
import com.ihec.l2bi1.nowaste.control.GestionUtilisateurs;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.User;
import com.ihec.l2bi1.nowaste.view.VueConnexionInscription;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage stage;
    private VueConnexionInscription vueConnexion;

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        ServiceCsv serviceCsv = new ServiceCsv("data");
        GestionUtilisateurs gestionUtilisateurs = new GestionUtilisateurs(serviceCsv);
        GestionPaniers gestionPaniers = new GestionPaniers(serviceCsv);
        GestionReservations gestionReservations =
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
     * Ouvre l'espace de l'utilisateur connecte.
     *
     * Provisoire : les ecrans de reservation et de publication ne sont pas encore prets. Quand ils le seront,
     * remplacer le contenu de cette methode par l'ouverture de VueEspaceCommercant si
     * "Commercant".equals(utilisateur.getRoleLibelle()), sinon de VueEspaceBeneficiaire, en leur passant
     * gestionPaniers, gestionReservations et l'utilisateur (converti en Commercant ou en Beneficiaire).
     */
    private void ouvrirEspace(User utilisateur) {
        Label bienvenue = new Label("Bienvenue " + utilisateur.getPseudo() + " (" + utilisateur.getRoleLibelle() + ")");
        bienvenue.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label information = new Label("Votre espace s'affichera ici dès que les écrans de réservation "
                + "et de publication seront prêts.");
        information.setWrapText(true);
        Button deconnexion = new Button("Se déconnecter");
        deconnexion.setOnAction(e -> vueConnexion.afficherConnexion());

        VBox racine = new VBox(15, bienvenue, information, deconnexion);
        racine.setAlignment(Pos.CENTER);
        racine.setPadding(new Insets(30));
        stage.setScene(new Scene(racine, 420, 480));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
