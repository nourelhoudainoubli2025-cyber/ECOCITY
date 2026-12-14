package com.ihec.l2bi1.nowaste.view;

import java.util.ArrayList;
import java.util.Objects;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import com.ihec.l2bi1.nowaste.control.IGestionPaniers;
import com.ihec.l2bi1.nowaste.control.IGestionReservations;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.Reservation;

/**
 * Espace commun au client, à l'association et au recycleur : consultation des
 * paniers réservables, réservation, annulation et accès au tableau d'impact.
 *
 * La vue ne contient aucune règle métier : elle affiche et transmet les actions
 * aux gestionnaires. Elle ne teste jamais le type du bénéficiaire (pas de
 * instanceof) : les paniers proposés et les limites viennent des gestionnaires.
 */
public class VueEspaceBeneficiaire {

    private final Beneficiaire beneficiaire;
    private final IGestionPaniers gestionPaniers;
    private final IGestionReservations gestionReservations;
    private final ServiceCsv serviceCsv;

    private final TableView<Panier> tablePaniers = new TableView<>();
    private final TableView<Reservation> tableReservations = new TableView<>();
    private final Label labelMessage = new Label();
    private final Label labelSuspension = new Label();

    private Stage stage;
    private Runnable surDeconnexion;

    public VueEspaceBeneficiaire(IGestionPaniers gestionPaniers, IGestionReservations gestionReservations,
            Beneficiaire beneficiaire, ServiceCsv serviceCsv) {
        this.gestionPaniers = Objects.requireNonNull(gestionPaniers, "gestionPaniers");
        this.gestionReservations = Objects.requireNonNull(gestionReservations, "gestionReservations");
        this.beneficiaire = Objects.requireNonNull(beneficiaire, "beneficiaire");
        this.serviceCsv = Objects.requireNonNull(serviceCsv, "serviceCsv");
    }

    /** Action exécutée au clic sur « Se déconnecter » (ouvrir l'écran de connexion). */
    public void setSurDeconnexion(Runnable surDeconnexion) {
        this.surDeconnexion = surDeconnexion;
    }

    /** Construit l'écran dans la fenêtre donnée et l'affiche. */
    public void afficher(Stage stage) {
        this.stage = stage;

        BorderPane racine = new BorderPane();
        racine.setTop(creerEntete());
        racine.setCenter(creerOnglets());
        racine.setBottom(creerBarreMessage());

        stage.setTitle("NOWASTE - Espace " + beneficiaire.getRoleLibelle().toLowerCase());
        stage.setScene(new Scene(racine, 1020, 640));
        stage.show();

        actualiser();
    }

    // ---------- Construction de l'écran ----------

    private VBox creerEntete() {
        Label titre = OutilsVue.titre("Espace " + beneficiaire.getRoleLibelle().toLowerCase()
                + " : " + beneficiaire.getPseudo());

        Button boutonImpact = new Button("Mon impact");
        boutonImpact.setOnAction(e -> ouvrirImpact());

        Button boutonDeconnexion = new Button("Se déconnecter");
        boutonDeconnexion.setOnAction(e -> {
            if (surDeconnexion != null) {
                surDeconnexion.run();
            }
        });
        boutonDeconnexion.setVisible(true);

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        HBox ligne = new HBox(10, titre, espace, boutonImpact, boutonDeconnexion);
        ligne.setAlignment(Pos.CENTER_LEFT);

        labelSuspension.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
        labelSuspension.setVisible(false);
        labelSuspension.setManaged(false);

        VBox entete = new VBox(6, ligne, labelSuspension);
        entete.setPadding(new Insets(12, 14, 6, 14));
        return entete;
    }

    private TabPane creerOnglets() {
        Tab ongletPaniers = new Tab("Paniers disponibles", creerPanneauPaniers());
        ongletPaniers.setClosable(false);
        Tab ongletReservations = new Tab("Mes réservations", creerPanneauReservations());
        ongletReservations.setClosable(false);
        return new TabPane(ongletPaniers, ongletReservations);
    }

    private VBox creerPanneauPaniers() {
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Commerce", 190, OutilsVue::nomCommerce));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Type", 90, OutilsVue::typePanier));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Prix", 100, p -> OutilsVue.montant(p.calculerPrix())));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Poids", 90, p -> OutilsVue.poids(p.calculerKgSauves())));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Heure limite", 160, p -> OutilsVue.dateHeure(p.getHeureLimite())));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Statut", 110, p -> OutilsVue.libelleStatutPanier(p.getStatut())));
        tablePaniers.setPlaceholder(new Label("Aucun panier réservable pour le moment."));
        VBox.setVgrow(tablePaniers, Priority.ALWAYS);

        Button boutonActualiser = new Button("Actualiser");
        boutonActualiser.setOnAction(e -> actualiser());

        Button boutonReserver = new Button("Réserver le panier sélectionné");
        boutonReserver.setStyle("-fx-background-color: " + OutilsVue.VERT + "; -fx-text-fill: white;");
        boutonReserver.disableProperty().bind(tablePaniers.getSelectionModel().selectedItemProperty().isNull());
        boutonReserver.setOnAction(e -> reserver(tablePaniers.getSelectionModel().getSelectedItem()));

        HBox boutons = new HBox(10, boutonReserver, boutonActualiser);
        VBox panneau = new VBox(10, OutilsVue.sousTitre("Paniers que vous pouvez réserver"), tablePaniers, boutons);
        panneau.setPadding(new Insets(12));
        return panneau;
    }

    private VBox creerPanneauReservations() {
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Commerce", 180, r -> OutilsVue.nomCommerce(r.getPanier())));
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Type", 90, r -> OutilsVue.typePanier(r.getPanier())));
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Prix payé", 100, r -> OutilsVue.montant(r.getPrixPaye())));
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Statut", 110, r -> OutilsVue.libelleStatutReservation(r.getStatut())));
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Code de retrait", 120, r -> estActive(r) ? r.getCodeRetrait() : ""));
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Retrait avant le", 160, r -> OutilsVue.dateHeure(r.getDateLimiteRetrait())));
        tableReservations.setPlaceholder(new Label("Aucune réservation."));
        VBox.setVgrow(tableReservations, Priority.ALWAYS);

        Button boutonAnnuler = new Button("Annuler la réservation sélectionnée");
        boutonAnnuler.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Reservation selection = tableReservations.getSelectionModel().getSelectedItem();
            return selection == null || !estActive(selection);
        }, tableReservations.getSelectionModel().selectedItemProperty()));
        boutonAnnuler.setOnAction(e -> annulerReservation(tableReservations.getSelectionModel().getSelectedItem()));

        VBox panneau = new VBox(10, OutilsVue.sousTitre("Vos réservations"), tableReservations, boutonAnnuler);
        panneau.setPadding(new Insets(12));
        return panneau;
    }

    private HBox creerBarreMessage() {
        labelMessage.setWrapText(true);
        HBox barre = new HBox(labelMessage);
        barre.setPadding(new Insets(8, 14, 10, 14));
        return barre;
    }

    // ---------- Actions ----------

    /** Met à jour les expirations et les absences, puis recharge les deux listes. */
    private void actualiser() {
        try {
            gestionPaniers.mettreAJourExpirations();
            gestionReservations.traiterAbsences();
            afficherPaniers(gestionPaniers.listerReservablesPar(beneficiaire));
            tableReservations.setItems(FXCollections.observableArrayList(
                    gestionReservations.listerParBeneficiaire(beneficiaire)));
            mettreAJourSuspension();
        } catch (Exception e) {
            afficherMessage("Impossible d'actualiser : " + OutilsVue.motif(e));
        }
    }

    /** Affiche la liste des paniers réservables par ce bénéficiaire. */
    public void afficherPaniers(ArrayList<Panier> liste) {
        tablePaniers.setItems(FXCollections.observableArrayList(liste));
    }

    /** Demande la réservation du panier ; le gestionnaire vérifie toutes les règles. */
    public void reserver(Panier panier) {
        if (panier == null) {
            afficherMessage("Sélectionnez d'abord un panier.");
            return;
        }
        try {
            Reservation reservation = gestionReservations.reserver(beneficiaire, panier);
            actualiser();
            if (reservation == null) {
                OutilsVue.erreur("Réservation refusée", "La réservation n'a pas pu être effectuée.");
                return;
            }
            afficherMessage("Réservation confirmée.");
            OutilsVue.info("Réservation confirmée",
                    "Panier de " + OutilsVue.nomCommerce(panier) + " réservé.\n\n"
                    + "Code de retrait : " + reservation.getCodeRetrait() + "\n"
                    + "Prix à payer : " + OutilsVue.montant(reservation.getPrixPaye()) + "\n"
                    + "À retirer avant le " + OutilsVue.dateHeure(reservation.getDateLimiteRetrait()) + "\n\n"
                    + "Communiquez ce code au commerçant lors du retrait.");
        } catch (Exception e) {
            actualiser();
            String motif = OutilsVue.motif(e);
            afficherMessage("Réservation refusée : " + motif);
            OutilsVue.erreur("Réservation refusée", motif);
        }
    }

    /** Annule une réservation active, après confirmation. */
    public void annulerReservation(Reservation reservation) {
        if (reservation == null) {
            afficherMessage("Sélectionnez d'abord une réservation.");
            return;
        }
        if (!estActive(reservation)) {
            afficherMessage("Seule une réservation active peut être annulée.");
            return;
        }
        if (!OutilsVue.confirmer("Annuler la réservation",
                "Annuler la réservation du panier de " + OutilsVue.nomCommerce(reservation.getPanier()) + " ?")) {
            return;
        }
        try {
            gestionReservations.annulerReservation(reservation);
            actualiser();
            afficherMessage("Réservation annulée.");
        } catch (Exception e) {
            actualiser();
            String motif = OutilsVue.motif(e);
            afficherMessage("Annulation impossible : " + motif);
            OutilsVue.erreur("Annulation impossible", motif);
        }
    }

    /** Ouvre le tableau de bord d'impact dans une nouvelle fenêtre. */
    public void ouvrirImpact() {
        Stage fenetre = new Stage();
        if (stage != null) {
            fenetre.initOwner(stage);
        }
        new VueTableauBordImpact(gestionReservations, serviceCsv).afficher(fenetre, beneficiaire);
    }

    /** Affiche un message d'information ou d'erreur en bas de l'écran. */
    public void afficherMessage(String message) {
        labelMessage.setText(message == null ? "" : message);
    }

    // ---------- Outils internes ----------

    private void mettreAJourSuspension() {
        boolean suspendu = beneficiaire.estSuspendu();
        labelSuspension.setText(suspendu
                ? "Compte suspendu : vous ne pouvez plus réserver de panier pour le moment (3 absences)."
                : "");
        labelSuspension.setVisible(suspendu);
        labelSuspension.setManaged(suspendu);
    }

    private static boolean estActive(Reservation reservation) {
        return Reservation.STATUT_ACTIVE.equals(reservation.getStatut());
    }
}
