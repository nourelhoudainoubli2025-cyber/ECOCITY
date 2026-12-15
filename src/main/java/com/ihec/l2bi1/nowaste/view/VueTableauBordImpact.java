package com.ihec.l2bi1.nowaste.view;

import java.io.File;
import java.util.ArrayList;
import java.util.Objects;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import com.ihec.l2bi1.nowaste.control.IGestionReservations;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Exportable;
import com.ihec.l2bi1.nowaste.models.Reservation;
import com.ihec.l2bi1.nowaste.models.Valorisable;

/**
 * Tableau de bord d'impact d'un bénéficiaire : kilos sauvés ou valorisés, CO2
 * évité, nombre de paniers, absences et, pour les clients seulement, points et
 * économies. Permet d'exporter le bilan au format CSV (BF11, BF12, BF15).
 */
public class VueTableauBordImpact {

    private final IGestionReservations gestionReservations;
    private final ServiceCsv serviceCsv;

    private final GridPane grilleIndicateurs = new GridPane();
    private final TableView<Reservation> tableHistorique = new TableView<>();
    private final Label labelMessage = new Label();

    private Beneficiaire beneficiaire;
    private Stage stage;

    public VueTableauBordImpact(IGestionReservations gestionReservations, ServiceCsv serviceCsv) {
        this.gestionReservations = Objects.requireNonNull(gestionReservations, "gestionReservations");
        this.serviceCsv = Objects.requireNonNull(serviceCsv, "serviceCsv");
    }

    /** Construit l'écran dans la fenêtre donnée, l'affiche et charge l'impact du bénéficiaire. */
    public void afficher(Stage stage, Beneficiaire beneficiaire) {
        this.stage = stage;
        this.beneficiaire = Objects.requireNonNull(beneficiaire, "beneficiaire");

        Label titre = OutilsVue.titre("Mon impact : " + beneficiaire.getPseudo());

        grilleIndicateurs.setHgap(30);
        grilleIndicateurs.setVgap(10);
        grilleIndicateurs.setPadding(new Insets(10, 0, 10, 0));

        creerHistorique();

        Button boutonExporter = new Button("Exporter mon bilan (.csv / .txt)");
        boutonExporter.setStyle("-fx-background-color: " + OutilsVue.VERT + "; -fx-text-fill: white;");
        boutonExporter.setOnAction(e -> choisirFichierEtExporter());

        Button boutonFermer = new Button("Fermer");
        boutonFermer.setOnAction(e -> stage.close());

        HBox boutons = new HBox(10, boutonExporter, boutonFermer);
        boutons.setAlignment(Pos.CENTER_LEFT);

        labelMessage.setWrapText(true);

        VBox contenu = new VBox(10, titre, grilleIndicateurs, OutilsVue.sousTitre("Paniers récupérés"),
                tableHistorique, boutons, labelMessage);
        contenu.setPadding(new Insets(14));
        VBox.setVgrow(tableHistorique, Priority.ALWAYS);

        BorderPane racine = new BorderPane(contenu);
        stage.setTitle("NOWASTE - Tableau de bord d'impact");
        stage.setScene(new Scene(racine, 820, 600));
        stage.show();

        afficherImpact(beneficiaire);
    }

    private void creerHistorique() {
        tableHistorique.getColumns().add(OutilsVue.<Reservation>colonne("Date de retrait", 150,
                r -> OutilsVue.dateHeure(r.getDateRetrait())));
        tableHistorique.getColumns().add(OutilsVue.<Reservation>colonne("Commerce", 170,
                r -> OutilsVue.nomCommerce(r.getPanier())));
        tableHistorique.getColumns().add(OutilsVue.<Reservation>colonne("Type", 80,
                r -> OutilsVue.typePanier(r.getPanier())));
        tableHistorique.getColumns().add(OutilsVue.<Reservation>colonne("Poids", 80,
                r -> OutilsVue.poids(r.calculerKgSauves())));
        tableHistorique.getColumns().add(OutilsVue.<Reservation>colonne("Prix payé", 90,
                r -> OutilsVue.montant(r.getPrixPaye())));
        tableHistorique.getColumns().add(OutilsVue.<Reservation>colonne("CO2 évité", 90,
                r -> OutilsVue.poids(r.calculerCO2Evite())));
        tableHistorique.setPlaceholder(new Label("Aucun panier récupéré pour le moment."));
    }

    /** Affiche les indicateurs d'impact du bénéficiaire et la liste de ses paniers récupérés. */
    public void afficherImpact(Beneficiaire b) {
        this.beneficiaire = Objects.requireNonNull(b, "b");
        grilleIndicateurs.getChildren().clear();
        int colonne = 0;
        ajouterIndicateur(colonne++, b.collecteExpires() ? "Nourriture valorisée" : "Nourriture sauvée",
                OutilsVue.poids(b.calculerKgSauves()));
        ajouterIndicateur(colonne++, "CO2 évité", OutilsVue.poids(b.calculerCO2Evite()));
        ajouterIndicateur(colonne++, "Paniers récupérés", String.valueOf(b.getNbPaniers()));
        ajouterIndicateur(colonne++, "Absences", String.valueOf(b.getAbsences()));

        // Les points et les économies n'existent que pour les clients : c'est
        // participeAuCircuitPublic() qui l'indique, sans tester le rôle.
        if (b.participeAuCircuitPublic()) {
            Client client = (Client) b;
            ajouterIndicateur(colonne++, "Points", String.valueOf(client.getPoints()));
            ajouterIndicateur(colonne++, "Économies", OutilsVue.montant(client.getEconomies()));
        }

        try {
            ArrayList<Reservation> liste = listerRecuperees();
            tableHistorique.setItems(FXCollections.observableArrayList(liste));

            double totalKg = 0.0;
            double totalCo2 = 0.0;
            for (Valorisable v : liste) {
                totalKg += v.calculerKgSauves();
                totalCo2 += v.calculerCO2Evite();
            }
            afficherMessage("Total de la liste : " + OutilsVue.poids(totalKg)
                    + " | CO2 évité : " + OutilsVue.poids(totalCo2));
        } catch (Exception e) {
            afficherMessage("Impossible de charger l'historique : " + OutilsVue.motif(e));
        }
    }

    /** Exporte le bilan du bénéficiaire (une ligne par panier récupéré) dans le fichier CSV donné. */
    public void exporterBilan(String chemin) {
        if (beneficiaire == null) {
            afficherMessage("Aucun bénéficiaire sélectionné : il n'y a rien à exporter.");
            return;
        }
        try {
            ArrayList<Reservation> recuperees = listerRecuperees();
            if (recuperees.isEmpty()) {
                afficherMessage("Aucun panier récupéré : il n'y a rien à exporter pour le moment.");
                return;
            }
            ArrayList<Exportable> lignes = new ArrayList<>(recuperees);
            serviceCsv.exporterBilan(lignes, chemin);
            afficherMessage("Bilan exporté dans : " + chemin);
            OutilsVue.info("Export réussi", "Votre bilan a été enregistré dans :\n" + chemin);
        } catch (Exception e) {
            String motif = OutilsVue.motif(e);
            afficherMessage("Export impossible : " + motif);
            OutilsVue.erreur("Export impossible", motif);
        }
    }

    // ---------- Outils internes ----------

    private void choisirFichierEtExporter() {
        FileChooser choix = new FileChooser();
        choix.setTitle("Exporter mon bilan d'impact");
        choix.setInitialFileName("bilan-impact");
        FileChooser.ExtensionFilter filtreCsv = new FileChooser.ExtensionFilter("Fichier CSV (*.csv)", "*.csv");
        FileChooser.ExtensionFilter filtreTxt = new FileChooser.ExtensionFilter("Fichier texte (*.txt)", "*.txt");
        choix.getExtensionFilters().addAll(filtreCsv, filtreTxt);
        File fichier = choix.showSaveDialog(stage);
        if (fichier == null) {
            return;
        }
        String chemin = fichier.getAbsolutePath();
        String minuscules = chemin.toLowerCase();
        if (!minuscules.endsWith(".csv") && !minuscules.endsWith(".txt")) {
            chemin = chemin + (choix.getSelectedExtensionFilter() == filtreTxt ? ".txt" : ".csv");
        }
        exporterBilan(chemin);
    }

    private ArrayList<Reservation> listerRecuperees() {
        ArrayList<Reservation> recuperees = new ArrayList<>();
        for (Reservation reservation : gestionReservations.listerParBeneficiaire(beneficiaire)) {
            if (Reservation.STATUT_RECUPEREE.equals(reservation.getStatut())) {
                recuperees.add(reservation);
            }
        }
        return recuperees;
    }

    private void ajouterIndicateur(int colonne, String libelle, String valeur) {
        Label valeurLabel = new Label(valeur);
        valeurLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + OutilsVue.VERT + ";");
        Label libelleLabel = new Label(libelle);
        libelleLabel.setStyle("-fx-text-fill: #555555;");
        VBox carte = new VBox(2, valeurLabel, libelleLabel);
        carte.setPadding(new Insets(10, 14, 10, 14));
        carte.setStyle("-fx-background-color: #f1f6ec; -fx-background-radius: 8;");
        grilleIndicateurs.add(carte, colonne, 0);
    }

    private void afficherMessage(String message) {
        labelMessage.setText(message == null ? "" : message);
    }
}
