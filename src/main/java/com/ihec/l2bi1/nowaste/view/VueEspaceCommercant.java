package com.ihec.l2bi1.nowaste.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Objects;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import com.ihec.l2bi1.nowaste.control.IGestionPaniers;
import com.ihec.l2bi1.nowaste.control.IGestionReservations;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.PanierFlash;
import com.ihec.l2bi1.nowaste.models.PanierGratuit;
import com.ihec.l2bi1.nowaste.models.PanierReduit;
import com.ihec.l2bi1.nowaste.models.Produit;
import com.ihec.l2bi1.nowaste.models.Reservation;

/**
 * Espace du commerçant : publication, modification et retrait de ses paniers,
 * consultation des réservations d'un panier et confirmation du retrait par le
 * code à 4 chiffres (BF3 à BF7).
 *
 * Les règles de gestion restent dans les gestionnaires : la vue contrôle
 * seulement la saisie (champs vides, nombres invalides) et affiche les motifs
 * de refus.
 */
public class VueEspaceCommercant {

    private static final String TYPE_GRATUIT = "Gratuit";
    private static final String TYPE_REDUIT = "Réduit";
    private static final String TYPE_FLASH = "Flash";

    private final Commercant commercant;
    private final IGestionPaniers gestionPaniers;
    private final IGestionReservations gestionReservations;

    private final TableView<Panier> tablePaniers = new TableView<>();
    private final TableView<Reservation> tableReservations = new TableView<>();
    private final TextField champCode = new TextField();
    private final Label labelMessage = new Label();
    private final Label labelReservations = OutilsVue.sousTitre("Réservations du panier sélectionné");

    private Stage stage;
    private Runnable surDeconnexion;

    public VueEspaceCommercant(IGestionPaniers gestionPaniers, IGestionReservations gestionReservations,
            Commercant commercant) {
        this.gestionPaniers = Objects.requireNonNull(gestionPaniers, "gestionPaniers");
        this.gestionReservations = Objects.requireNonNull(gestionReservations, "gestionReservations");
        this.commercant = Objects.requireNonNull(commercant, "commercant");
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

        SplitPane centre = new SplitPane(creerPanneauPaniers(), creerPanneauReservations());
        centre.setOrientation(Orientation.VERTICAL);
        centre.setDividerPositions(0.5);
        racine.setCenter(centre);

        labelMessage.setWrapText(true);
        HBox barre = new HBox(labelMessage);
        barre.setPadding(new Insets(8, 14, 10, 14));
        racine.setBottom(barre);

        stage.setTitle("NOWASTE - Espace commerçant");
        stage.setScene(new Scene(racine, 1020, 700));
        stage.show();

        afficherMesPaniers();
    }

    // ---------- Construction de l'écran ----------

    private HBox creerEntete() {
        Label titre = OutilsVue.titre("Espace commerçant : " + commercant.getNomCommerce());

        Button boutonDeconnexion = new Button("Se déconnecter");
        boutonDeconnexion.setOnAction(e -> {
            if (surDeconnexion != null) {
                surDeconnexion.run();
            }
        });

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        HBox entete = new HBox(10, titre, espace, boutonDeconnexion);
        entete.setAlignment(Pos.CENTER_LEFT);
        entete.setPadding(new Insets(12, 14, 6, 14));
        return entete;
    }

    private VBox creerPanneauPaniers() {
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Type", 80, OutilsVue::typePanier));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Produits", 230, p -> resumeProduits(p)));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Prix initial", 100, p -> OutilsVue.montant(p.getPrixInitial())));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Prix actuel", 100, p -> OutilsVue.montant(p.calculerPrix())));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Poids", 80, p -> OutilsVue.poids(p.calculerKgSauves())));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Heure limite", 150, p -> OutilsVue.dateHeure(p.getHeureLimite())));
        tablePaniers.getColumns().add(OutilsVue.<Panier>colonne("Statut", 100, p -> OutilsVue.libelleStatutPanier(p.getStatut())));
        tablePaniers.setPlaceholder(new Label("Vous n'avez publié aucun panier."));
        VBox.setVgrow(tablePaniers, Priority.ALWAYS);

        tablePaniers.getSelectionModel().selectedItemProperty()
                .addListener((observable, ancien, nouveau) -> afficherReservations(nouveau));

        Button boutonPublier = new Button("Publier un panier");
        boutonPublier.setStyle("-fx-background-color: " + OutilsVue.VERT + "; -fx-text-fill: white;");
        boutonPublier.setOnAction(e -> publierPanier());

        Button boutonModifier = new Button("Modifier");
        boutonModifier.disableProperty().bind(tablePaniers.getSelectionModel().selectedItemProperty().isNull());
        boutonModifier.setOnAction(e -> modifierPanier(tablePaniers.getSelectionModel().getSelectedItem()));

        Button boutonRetirer = new Button("Retirer");
        boutonRetirer.disableProperty().bind(tablePaniers.getSelectionModel().selectedItemProperty().isNull());
        boutonRetirer.setOnAction(e -> retirerPanier(tablePaniers.getSelectionModel().getSelectedItem()));

        Button boutonActualiser = new Button("Actualiser");
        boutonActualiser.setOnAction(e -> afficherMesPaniers());

        HBox boutons = new HBox(10, boutonPublier, boutonModifier, boutonRetirer, boutonActualiser);
        VBox panneau = new VBox(10, OutilsVue.sousTitre("Mes paniers"), tablePaniers, boutons);
        panneau.setPadding(new Insets(12));
        return panneau;
    }

    private VBox creerPanneauReservations() {
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Bénéficiaire", 200, r -> libelleBeneficiaire(r)));
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Statut", 100, r -> OutilsVue.libelleStatutReservation(r.getStatut())));
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Réservé le", 150, r -> OutilsVue.dateHeure(r.getDateReservation())));
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Retrait avant le", 150, r -> OutilsVue.dateHeure(r.getDateLimiteRetrait())));
        tableReservations.getColumns().add(OutilsVue.<Reservation>colonne("Prix payé", 100, r -> OutilsVue.montant(r.getPrixPaye())));
        tableReservations.setPlaceholder(new Label("Sélectionnez un panier pour voir ses réservations."));
        VBox.setVgrow(tableReservations, Priority.ALWAYS);

        champCode.setPromptText("Code à 4 chiffres");
        champCode.setPrefColumnCount(10);

        Button boutonConfirmer = new Button("Confirmer le retrait");
        boutonConfirmer.setStyle("-fx-background-color: " + OutilsVue.VERT + "; -fx-text-fill: white;");
        boutonConfirmer.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            Reservation selection = tableReservations.getSelectionModel().getSelectedItem();
            return selection == null || !Reservation.STATUT_ACTIVE.equals(selection.getStatut());
        }, tableReservations.getSelectionModel().selectedItemProperty()));
        boutonConfirmer.setOnAction(e ->
                confirmerRetrait(tableReservations.getSelectionModel().getSelectedItem(), champCode.getText()));

        HBox confirmation = new HBox(10, new Label("Code donné par le client :"), champCode, boutonConfirmer);
        confirmation.setAlignment(Pos.CENTER_LEFT);

        VBox panneau = new VBox(10, labelReservations, tableReservations, confirmation);
        panneau.setPadding(new Insets(12));
        return panneau;
    }

    // ---------- Actions ----------

    /** Recharge la liste des paniers du commerçant (après mise à jour des expirations et des absences). */
    public void afficherMesPaniers() {
        Panier selection = tablePaniers.getSelectionModel().getSelectedItem();
        Integer idSelection = selection == null ? null : selection.getId();
        try {
            gestionPaniers.mettreAJourExpirations();
            gestionReservations.traiterAbsences();
            ArrayList<Panier> paniers = gestionPaniers.listerParCommercant(commercant);
            tablePaniers.setItems(FXCollections.observableArrayList(paniers));
            if (idSelection != null) {
                for (Panier panier : tablePaniers.getItems()) {
                    if (Objects.equals(panier.getId(), idSelection)) {
                        tablePaniers.getSelectionModel().select(panier);
                        break;
                    }
                }
            }
            afficherReservations(tablePaniers.getSelectionModel().getSelectedItem());
        } catch (Exception e) {
            afficherMessage("Impossible d'actualiser : " + OutilsVue.motif(e));
        }
    }

    /** Affiche les réservations (historique compris) du panier donné. */
    public void afficherReservations(Panier panier) {
        champCode.clear();
        if (panier == null) {
            tableReservations.getItems().clear();
            labelReservations.setText("Réservations du panier sélectionné");
            return;
        }
        labelReservations.setText("Réservations du panier " + OutilsVue.typePanier(panier).toLowerCase()
                + " (limite " + OutilsVue.dateHeure(panier.getHeureLimite()) + ")");
        try {
            tableReservations.setItems(FXCollections.observableArrayList(gestionReservations.listerParPanier(panier)));
        } catch (Exception e) {
            afficherMessage("Impossible de charger les réservations : " + OutilsVue.motif(e));
        }
    }

    /** Ouvre le formulaire de publication puis enregistre le nouveau panier. */
    public void publierPanier() {
        FormulairePanier formulaire = new FormulairePanier(null);
        if (!ouvrirFormulaire("Publier un panier", formulaire)) {
            return;
        }
        try {
            gestionPaniers.ajouter(formulaire.creerPanier(commercant));
            afficherMesPaniers();
            afficherMessage("Panier publié : il est visible des bénéficiaires autorisés.");
        } catch (Exception e) {
            String motif = OutilsVue.motif(e);
            afficherMessage("Publication impossible : " + motif);
            OutilsVue.erreur("Publication impossible", motif);
        }
    }

    /** Modifie un panier non réservé (prix initial, heure limite et produits). */
    public void modifierPanier(Panier panier) {
        if (panier == null) {
            afficherMessage("Sélectionnez d'abord un panier.");
            return;
        }
        if (!Panier.STATUT_DISPONIBLE.equals(panier.getStatut())) {
            afficherMessage("Seul un panier disponible peut être modifié (un panier réservé est verrouillé).");
            return;
        }
        FormulairePanier formulaire = new FormulairePanier(panier);
        if (!ouvrirFormulaire("Modifier un panier", formulaire)) {
            return;
        }
        try {
            formulaire.appliquer(panier);
            gestionPaniers.modifier(panier);
            afficherMesPaniers();
            afficherMessage("Panier modifié.");
        } catch (Exception e) {
            afficherMesPaniers();
            String motif = OutilsVue.motif(e);
            afficherMessage("Modification impossible : " + motif);
            OutilsVue.erreur("Modification impossible", motif);
        }
    }

    /** Retire un panier non réservé, après confirmation. */
    public void retirerPanier(Panier panier) {
        if (panier == null) {
            afficherMessage("Sélectionnez d'abord un panier.");
            return;
        }
        if (!Panier.STATUT_DISPONIBLE.equals(panier.getStatut())) {
            afficherMessage("Seul un panier disponible peut être retiré (un panier réservé est verrouillé).");
            return;
        }
        if (!OutilsVue.confirmer("Retirer le panier", "Retirer ce panier " + OutilsVue.typePanier(panier).toLowerCase()
                + " de la vente ?")) {
            return;
        }
        try {
            gestionPaniers.supprimer(panier.getId());
            afficherMesPaniers();
            afficherMessage("Panier retiré.");
        } catch (Exception e) {
            String motif = OutilsVue.motif(e);
            afficherMessage("Retrait du panier impossible : " + motif);
            OutilsVue.erreur("Retrait du panier impossible", motif);
        }
    }

    /** Valide le retrait d'une réservation avec le code à 4 chiffres donné par le client. */
    public void confirmerRetrait(Reservation reservation, String code) {
        if (reservation == null) {
            afficherMessage("Sélectionnez d'abord une réservation.");
            return;
        }
        if (code == null || code.trim().isEmpty()) {
            afficherMessage("Saisissez le code de retrait donné par le client.");
            return;
        }
        try {
            boolean valide = Boolean.TRUE.equals(gestionReservations.confirmerRetrait(reservation, code.trim(), commercant));
            if (valide) {
                afficherMesPaniers();
                afficherMessage("Retrait confirmé.");
                OutilsVue.info("Retrait confirmé", "Le retrait a été validé. L'impact est ajouté au bénéficiaire.");
            } else {
                afficherMessage("Code incorrect : le retrait n'est pas validé.");
                OutilsVue.erreur("Code incorrect", "Le code saisi ne correspond pas à cette réservation.");
            }
        } catch (Exception e) {
            afficherMesPaniers();
            String motif = OutilsVue.motif(e);
            afficherMessage("Confirmation impossible : " + motif);
            OutilsVue.erreur("Confirmation impossible", motif);
        }
    }

    /** Affiche un message d'information ou d'erreur en bas de l'écran. */
    public void afficherMessage(String message) {
        labelMessage.setText(message == null ? "" : message);
    }

    // ---------- Outils internes ----------

    private boolean ouvrirFormulaire(String titre, FormulairePanier formulaire) {
        Dialog<ButtonType> dialogue = new Dialog<>();
        dialogue.setTitle(titre);
        dialogue.initOwner(stage);
        dialogue.setResizable(true);
        dialogue.getDialogPane().setContent(formulaire.contenu());
        dialogue.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button boutonOk = (Button) dialogue.getDialogPane().lookupButton(ButtonType.OK);
        boutonOk.setText("Enregistrer");
        Button boutonAnnuler = (Button) dialogue.getDialogPane().lookupButton(ButtonType.CANCEL);
        boutonAnnuler.setText("Annuler");
        boutonOk.addEventFilter(ActionEvent.ACTION, evenement -> {
            String erreur = formulaire.valider();
            if (erreur != null) {
                formulaire.afficherErreur(erreur);
                evenement.consume();
            }
        });

        return dialogue.showAndWait().filter(bouton -> bouton == ButtonType.OK).isPresent();
    }

    private static String resumeProduits(Panier panier) {
        StringBuilder texte = new StringBuilder();
        for (Produit produit : panier.getProduits()) {
            if (texte.length() > 0) {
                texte.append(", ");
            }
            texte.append(produit.getQuantite()).append(" x ").append(produit.getNom());
        }
        return texte.toString();
    }

    private static String libelleBeneficiaire(Reservation reservation) {
        if (reservation.getBeneficiaire() == null) {
            return "";
        }
        return reservation.getBeneficiaire().getPseudo() + " (" + reservation.getBeneficiaire().getRoleLibelle() + ")";
    }

    // ---------- Formulaire de saisie d'un panier ----------

    /**
     * Formulaire de publication (panier == null) ou de modification d'un panier.
     * Il contrôle la saisie, puis crée ou met à jour le panier ; les règles de
     * gestion restent celles des gestionnaires.
     */
    private static final class FormulairePanier {

        private final Panier existant;
        private final ComboBox<String> choixType = new ComboBox<>();
        private final TextField champPrix = new TextField();
        private final TextField champRemise = new TextField();
        private final DatePicker choixDateLimite = new DatePicker(LocalDate.now());
        private final TextField champHeureLimite = new TextField("20:00");
        private final ObservableList<Produit> produits = FXCollections.observableArrayList();
        private final ListView<Produit> listeProduits = new ListView<>(produits);
        private final TextField champNom = new TextField();
        private final TextField champQuantite = new TextField();
        private final TextField champPoids = new TextField();
        private final DatePicker choixPeremption = new DatePicker();
        private final Label labelErreur = new Label();

        private double prixInitial;
        private double tauxRemise;
        private LocalDateTime heureLimite;

        FormulairePanier(Panier existant) {
            this.existant = existant;
            choixType.getItems().addAll(TYPE_GRATUIT, TYPE_REDUIT, TYPE_FLASH);
            if (existant == null) {
                choixType.setValue(TYPE_GRATUIT);
            } else {
                choixType.setValue(OutilsVue.typePanier(existant));
                choixType.setDisable(true);
                champPrix.setText(String.valueOf(existant.getPrixInitial()));
                if (existant.getHeureLimite() != null) {
                    choixDateLimite.setValue(existant.getHeureLimite().toLocalDate());
                    champHeureLimite.setText(existant.getHeureLimite().toLocalTime().withSecond(0).withNano(0).toString());
                }
                produits.addAll(existant.getProduits());
            }
            champRemise.setPromptText("ex. 30");
            champRemise.disableProperty().bind(Bindings.createBooleanBinding(
                    () -> existant != null || TYPE_GRATUIT.equals(choixType.getValue()), choixType.valueProperty()));
            champPrix.setPromptText("prix avant remise, en DT");
            champHeureLimite.setPromptText("HH:mm");
            champNom.setPromptText("Nom du produit");
            champQuantite.setPromptText("Quantité");
            champPoids.setPromptText("Poids unitaire (kg)");
            choixPeremption.setPromptText("Date de péremption");
            labelErreur.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
            labelErreur.setWrapText(true);

            listeProduits.setPrefHeight(120);
            listeProduits.setCellFactory(liste -> new ListCell<Produit>() {
                @Override
                protected void updateItem(Produit produit, boolean vide) {
                    super.updateItem(produit, vide);
                    setText(vide || produit == null ? null : produit.getQuantite() + " x " + produit.getNom()
                            + " (" + OutilsVue.poids(produit.getPoidsKg()) + " pièce, à consommer avant le "
                            + OutilsVue.date(produit.getDatePeremption()) + ")");
                }
            });
        }

        VBox contenu() {
            GridPane haut = new GridPane();
            haut.setHgap(10);
            haut.setVgap(8);
            haut.add(new Label("Type de panier"), 0, 0);
            haut.add(choixType, 1, 0);
            haut.add(new Label("Prix initial (DT)"), 0, 1);
            haut.add(champPrix, 1, 1);
            haut.add(new Label("Remise (%)"), 0, 2);
            haut.add(champRemise, 1, 2);
            haut.add(new Label("Date limite de retrait"), 0, 3);
            haut.add(choixDateLimite, 1, 3);
            haut.add(new Label("Heure limite (HH:mm)"), 0, 4);
            haut.add(champHeureLimite, 1, 4);

            GridPane ajout = new GridPane();
            ajout.setHgap(8);
            ajout.setVgap(8);
            ajout.add(champNom, 0, 0);
            ajout.add(champQuantite, 1, 0);
            ajout.add(champPoids, 2, 0);
            ajout.add(choixPeremption, 3, 0);
            Button boutonAjouter = new Button("Ajouter le produit");
            boutonAjouter.setOnAction(e -> ajouterProduit());
            Button boutonRetirer = new Button("Retirer le produit sélectionné");
            boutonRetirer.disableProperty().bind(listeProduits.getSelectionModel().selectedItemProperty().isNull());
            boutonRetirer.setOnAction(e -> produits.remove(listeProduits.getSelectionModel().getSelectedItem()));
            HBox boutonsProduits = new HBox(10, boutonAjouter, boutonRetirer);

            VBox contenu = new VBox(10, haut, OutilsVue.sousTitre("Produits du panier"), listeProduits, ajout,
                    boutonsProduits, labelErreur);
            contenu.setPadding(new Insets(10));
            contenu.setPrefWidth(640);
            return contenu;
        }

        void afficherErreur(String message) {
            labelErreur.setText(message == null ? "" : message);
        }

        private void ajouterProduit() {
            try {
                String nom = champNom.getText() == null ? "" : champNom.getText().trim();
                if (nom.isEmpty()) {
                    throw new IllegalArgumentException("Le nom du produit est obligatoire.");
                }
                int quantite = OutilsVue.lireEntier(champQuantite.getText(), "Quantité");
                if (quantite <= 0) {
                    throw new IllegalArgumentException("La quantité doit être strictement positive.");
                }
                double poids = OutilsVue.lireDouble(champPoids.getText(), "Poids unitaire");
                if (poids <= 0) {
                    throw new IllegalArgumentException("Le poids doit être strictement positif.");
                }
                LocalDate peremption = choixPeremption.getValue();
                if (peremption == null) {
                    throw new IllegalArgumentException("La date de péremption est obligatoire.");
                }
                Produit produit = new Produit(nom, quantite, poids, peremption);
                if (produit.estPerime()) {
                    throw new IllegalArgumentException("Un produit périmé ne peut pas être publié.");
                }
                produits.add(produit);
                champNom.clear();
                champQuantite.clear();
                champPoids.clear();
                choixPeremption.setValue(null);
                afficherErreur("");
            } catch (IllegalArgumentException e) {
                afficherErreur(e.getMessage());
            }
        }

        /** Contrôle la saisie ; renvoie un message d'erreur, ou null si tout est valide. */
        String valider() {
            try {
                prixInitial = OutilsVue.lireDouble(champPrix.getText(), "Prix initial");
                if (prixInitial < 0) {
                    return "Le prix initial ne peut pas être négatif.";
                }
                tauxRemise = 0;
                if (existant == null && !TYPE_GRATUIT.equals(choixType.getValue())) {
                    double pourcentage = OutilsVue.lireDouble(champRemise.getText(), "Remise");
                    if (pourcentage <= 0 || pourcentage >= 100) {
                        return "La remise doit être comprise entre 0 et 100 %.";
                    }
                    tauxRemise = pourcentage / 100.0;
                }
                if (choixDateLimite.getValue() == null) {
                    return "La date limite de retrait est obligatoire.";
                }
                LocalTime heure;
                try {
                    heure = LocalTime.parse(champHeureLimite.getText() == null ? "" : champHeureLimite.getText().trim());
                } catch (DateTimeParseException e) {
                    return "L'heure limite doit avoir la forme HH:mm (par exemple 20:00).";
                }
                heureLimite = LocalDateTime.of(choixDateLimite.getValue(), heure);
                if (!heureLimite.isAfter(LocalDateTime.now())) {
                    return "L'heure limite de retrait doit être dans le futur.";
                }
                if (produits.isEmpty()) {
                    return "Un panier doit contenir au moins un produit.";
                }
                LocalDate plusProche = null;
                for (Produit produit : produits) {
                    if (produit.estPerime()) {
                        return "Le produit « " + produit.getNom() + " » est périmé : il ne peut pas être publié.";
                    }
                    LocalDate peremption = produit.getDatePeremption();
                    if (plusProche == null || peremption.isBefore(plusProche)) {
                        plusProche = peremption;
                    }
                }
                if (heureLimite.toLocalDate().isAfter(plusProche)) {
                    return "L'heure limite de retrait ne peut pas dépasser la plus proche date de péremption ("
                            + OutilsVue.date(plusProche) + ").";
                }
                return null;
            } catch (IllegalArgumentException e) {
                return e.getMessage();
            }
        }

        /** Crée le panier du type choisi ; à appeler après une validation réussie. */
        Panier creerPanier(Commercant commercant) {
            Panier panier;
            String type = choixType.getValue();
            if (TYPE_GRATUIT.equals(type)) {
                panier = new PanierGratuit(null, commercant, prixInitial, heureLimite, LocalDateTime.now());
            } else if (TYPE_REDUIT.equals(type)) {
                panier = new PanierReduit(null, commercant, prixInitial, heureLimite, LocalDateTime.now(), tauxRemise);
            } else {
                panier = new PanierFlash(null, commercant, prixInitial, heureLimite, LocalDateTime.now(), tauxRemise);
            }
            for (Produit produit : produits) {
                panier.ajouterProduit(produit);
            }
            return panier;
        }

        /** Reporte la saisie sur un panier existant ; à appeler après une validation réussie. */
        void appliquer(Panier panier) {
            panier.setPrixInitial(prixInitial);
            panier.setHeureLimite(heureLimite);
            for (Produit produit : produits) {
                if (!panier.getProduits().contains(produit)) {
                    panier.ajouterProduit(produit);
                }
            }
            for (Produit ancien : new ArrayList<>(panier.getProduits())) {
                if (!produits.contains(ancien)) {
                    panier.retirerProduit(ancien);
                }
            }
        }
    }
}
