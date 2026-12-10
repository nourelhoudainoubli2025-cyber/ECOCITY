package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.GestionPaniers;
import com.ihec.l2bi1.nowaste.control.GestionReservations;
import com.ihec.l2bi1.nowaste.control.GestionUtilisateurs;
import com.ihec.l2bi1.nowaste.control.IGestionPaniers;
import com.ihec.l2bi1.nowaste.control.IGestionReservations;
import com.ihec.l2bi1.nowaste.control.IGestionUtilisateurs;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.view.VueConnexionInscription;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        ServiceCsv serviceCsv = new ServiceCsv("data");
        IGestionUtilisateurs gestionUtilisateurs = new GestionUtilisateurs(serviceCsv);
        IGestionPaniers gestionPaniers = new GestionPaniers(serviceCsv);
        IGestionReservations gestionReservations =
                new GestionReservations(gestionPaniers, gestionUtilisateurs, serviceCsv);

        // TODO (Hadil) : charger les donnees, puis afficher la vue de connexion dans le Stage
        VueConnexionInscription vue = new VueConnexionInscription(gestionUtilisateurs);
        vue.afficherConnexion();

        stage.setTitle("NOWASTE");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
