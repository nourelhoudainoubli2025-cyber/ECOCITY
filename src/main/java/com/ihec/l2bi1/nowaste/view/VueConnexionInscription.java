package com.ihec.l2bi1.nowaste.view;

import com.ihec.l2bi1.nowaste.control.IGestionUtilisateurs;
import com.ihec.l2bi1.nowaste.models.Association;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Recycleur;
import com.ihec.l2bi1.nowaste.models.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import java.util.function.Consumer;

/**
 * Ecran d'authentification : connexion et inscription.
 *
 * Cette vue ne connait que IGestionUtilisateurs. Une fois la connexion reussie, elle ne choisit pas l'ecran
 * suivant : elle remet l'utilisateur connecte au code qui l'a creee (MainApp) par la fonction apresConnexion.
 */
public class VueConnexionInscription {

    private static final String ROLE_CLIENT = "Client";
    private static final String ROLE_ASSOCIATION = "Association";
    private static final String ROLE_RECYCLEUR = "Recycleur";
    private static final String ROLE_COMMERCANT = "Commerçant";

    private static final double LARGEUR_CHAMPS = 340;
    private static final String STYLE_ERREUR = "-fx-text-fill: #b23b32; -fx-font-size: 12px;";
    private static final String STYLE_INFO = "-fx-text-fill: #34794a; -fx-font-size: 12px;";
    private static final String STYLE_CHAMP = "-fx-font-size: 14px; -fx-background-color: #f7faf6;"
            + " -fx-background-radius: 10px; -fx-border-color: #dce8da; -fx-border-radius: 10px;"
            + " -fx-border-width: 1px; -fx-padding: 12px;";
    private static final String STYLE_CHOIX_ROLE = "-fx-font-size: 14px; -fx-background-color: #f7faf6;"
            + " -fx-background-radius: 10px; -fx-border-color: #dce8da; -fx-border-radius: 10px;"
            + " -fx-border-width: 1px; -fx-padding: 6px 12px; -fx-cell-size: 34px;";
    private static final String STYLE_BOUTON_PRINCIPAL = "-fx-background-color: #2f7548; -fx-text-fill: white;"
            + " -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 10px;"
            + " -fx-padding: 13px 20px; -fx-cursor: hand;";
    private static final String STYLE_BOUTON_SECONDAIRE = "-fx-background-color: transparent; -fx-text-fill: #34794a;"
            + " -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: 10px;"
            + " -fx-padding: 10px 16px; -fx-cursor: hand;";
    private static final String STYLE_BOUTON_SECONDAIRE_SURVOL = "-fx-background-color: #e8f2e6;"
            + " -fx-text-fill: #245d39; -fx-font-size: 13px; -fx-font-weight: bold;"
            + " -fx-background-radius: 10px; -fx-padding: 10px 16px; -fx-cursor: hand;";

    private final Stage stage;
    private final IGestionUtilisateurs gestionUtilisateurs;
    private final Consumer<User> apresConnexion;

    // Elements de l'ecran de connexion
    private TextField champPseudo;
    private PasswordField champMotDePasse;

    // Elements de l'ecran d'inscription
    private TextField champPseudoInscription;
    private PasswordField champMotDePasseInscription;
    private PasswordField champConfirmation;
    private ComboBox<String> choixRole;
    private TextField champNomCommerce;
    private TextField champAdresse;

    // Message d'erreur ou d'information de l'ecran affiche
    private Label messageLabel;

    public VueConnexionInscription(Stage stage, IGestionUtilisateurs gestionUtilisateurs,
                                   Consumer<User> apresConnexion) {
        this.stage = stage;
        this.gestionUtilisateurs = gestionUtilisateurs;
        this.apresConnexion = apresConnexion;
    }

    // ------------------------------------------------------------------ Connexion

    public void afficherConnexion() {
        Label titre = creerTitre("Bienvenue");
        Label sousTitre = creerSousTitre("Connectez-vous pour continuer à agir contre le gaspillage.");

        champPseudo = new TextField();
        champPseudo.setPromptText("Pseudo");
        styliserChamp(champPseudo);
        champMotDePasse = new PasswordField(); // le mot de passe est masque a la saisie (BNF8)
        champMotDePasse.setPromptText("Mot de passe");
        styliserChamp(champMotDePasse);
        messageLabel = creerMessageLabel();

        Button boutonConnexion = new Button("Se connecter");
        boutonConnexion.setStyle(STYLE_BOUTON_PRINCIPAL);
        boutonConnexion.setDefaultButton(true);
        boutonConnexion.setOnAction(e -> connecter());
        Button boutonInscription = new Button("Créer un compte");
        styliserBoutonSecondaire(boutonInscription);
        boutonInscription.setOnAction(e -> afficherInscription());

        VBox carte = creerCarte(titre, sousTitre, champPseudo, champMotDePasse, messageLabel,
                boutonConnexion, boutonInscription);
        VBox racine = new VBox(24, creerEntete(), carte);
        limiterLargeur(champPseudo, champMotDePasse, messageLabel, boutonConnexion, boutonInscription);
        afficher(racine, 480, 600);
    }

    public void connecter() {
        String pseudo = champPseudo.getText();
        String motDePasse = champMotDePasse.getText();
        if (pseudo == null || pseudo.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            afficherErreur("Saisissez votre pseudo et votre mot de passe.");
            return;
        }
        User utilisateur = gestionUtilisateurs.seConnecter(pseudo, motDePasse);
        champMotDePasse.clear();
        if (utilisateur == null) {
            // Le message ne dit pas si c'est le pseudo ou le mot de passe qui est faux
            afficherErreur("Pseudo ou mot de passe incorrect.");
            return;
        }
        apresConnexion.accept(utilisateur);
    }

    // ------------------------------------------------------------------ Inscription

    public void afficherInscription() {
        Label titre = creerTitre("Créer un compte");
        Label sousTitre = creerSousTitre("Rejoignez le mouvement et donnez une seconde vie aux invendus.");

        champPseudoInscription = new TextField();
        champPseudoInscription.setPromptText("Pseudo");
        styliserChamp(champPseudoInscription);
        champMotDePasseInscription = new PasswordField();
        champMotDePasseInscription.setPromptText("Mot de passe");
        styliserChamp(champMotDePasseInscription);
        champConfirmation = new PasswordField();
        champConfirmation.setPromptText("Confirmer le mot de passe");
        styliserChamp(champConfirmation);

        choixRole = new ComboBox<>();
        choixRole.getItems().addAll(ROLE_CLIENT, ROLE_ASSOCIATION, ROLE_RECYCLEUR, ROLE_COMMERCANT);
        choixRole.setValue(ROLE_CLIENT);
        choixRole.setStyle(STYLE_CHOIX_ROLE);
        choixRole.setMinHeight(54);
        choixRole.setPrefHeight(54);

        // Ces deux champs ne concernent que les commercants
        champNomCommerce = new TextField();
        champNomCommerce.setPromptText("Nom du commerce");
        styliserChamp(champNomCommerce);
        champAdresse = new TextField();
        champAdresse.setPromptText("Adresse du commerce");
        styliserChamp(champAdresse);
        VBox zoneCommerce = new VBox(12, champNomCommerce, champAdresse);
        zoneCommerce.setAlignment(Pos.CENTER);
        zoneCommerce.setVisible(false);
        zoneCommerce.setManaged(false);
        choixRole.setOnAction(e -> {
            boolean commercant = ROLE_COMMERCANT.equals(choixRole.getValue());
            zoneCommerce.setVisible(commercant);
            zoneCommerce.setManaged(commercant);
        });

        messageLabel = creerMessageLabel();

        Button boutonInscription = new Button("S'inscrire");
        boutonInscription.setStyle(STYLE_BOUTON_PRINCIPAL);
        boutonInscription.setDefaultButton(true);
        boutonInscription.setOnAction(e -> inscrire());
        Button boutonRetour = new Button("Retour à la connexion");
        styliserBoutonSecondaire(boutonRetour);
        boutonRetour.setOnAction(e -> afficherConnexion());

        VBox carte = creerCarte(titre, sousTitre, champPseudoInscription, champMotDePasseInscription,
                champConfirmation, choixRole, zoneCommerce, messageLabel, boutonInscription, boutonRetour);
        VBox racine = new VBox(16, creerEntete(), carte);
        limiterLargeur(champPseudoInscription, champMotDePasseInscription, champConfirmation, choixRole,
                champNomCommerce, champAdresse, messageLabel, boutonInscription, boutonRetour);
        afficher(racine, 480, 720);
    }

    public void inscrire() {
        String pseudo = champPseudoInscription.getText();
        String motDePasse = champMotDePasseInscription.getText();
        if (motDePasse == null || !motDePasse.equals(champConfirmation.getText())) {
            afficherErreur("Les deux mots de passe sont différents.");
            return;
        }
        User nouveau;
        try {
            nouveau = creerUtilisateur(choixRole.getValue(), pseudo, motDePasse);
            gestionUtilisateurs.ajouter(nouveau); // refuse un pseudo deja pris et enregistre le compte
        } catch (IllegalArgumentException e) {
            afficherErreur(e.getMessage());
            return;
        }
        afficherConnexion();
        champPseudo.setText(nouveau.getPseudo());
        afficherMessage("Compte créé. Vous pouvez vous connecter.", false);
    }

    /** Cree l'objet de la bonne sous-classe selon le role choisi. */
    private User creerUtilisateur(String role, String pseudo, String motDePasse) {
        if (role == null) {
            throw new IllegalArgumentException("Choisissez un rôle.");
        }
        switch (role) {
            case ROLE_CLIENT:
                return new Client(null, pseudo, motDePasse);
            case ROLE_ASSOCIATION:
                return new Association(null, pseudo, motDePasse);
            case ROLE_RECYCLEUR:
                return new Recycleur(null, pseudo, motDePasse);
            case ROLE_COMMERCANT:
                String nomCommerce = champNomCommerce.getText();
                String adresse = champAdresse.getText();
                if (nomCommerce == null || nomCommerce.isBlank() || adresse == null || adresse.isBlank()) {
                    throw new IllegalArgumentException("Un commerçant doit indiquer le nom et l'adresse de son commerce.");
                }
                return new Commercant(null, pseudo, motDePasse, nomCommerce.trim(), adresse.trim());
            default:
                throw new IllegalArgumentException("Rôle inconnu : " + role);
        }
    }

    // ------------------------------------------------------------------ Messages

    public void afficherErreur(String message) {
        afficherMessage(message, true);
    }

    private void afficherMessage(String message, boolean erreur) {
        if (messageLabel == null) {
            return;
        }
        messageLabel.setText(message);
        messageLabel.setStyle(erreur ? STYLE_ERREUR : STYLE_INFO);
    }

    // ------------------------------------------------------------------ Utilitaires d'affichage

    private Label creerMessageLabel() {
        Label label = new Label();
        label.setWrapText(true);
        label.setMinHeight(20);
        return label;
    }

    private VBox creerEntete() {
        SVGPath grandeFeuille = new SVGPath();
        grandeFeuille.setContent("M 17 32 C 16 16 24 4 42 2 C 43 20 33 32 17 32 Z");
        grandeFeuille.setFill(Color.web("#9acb36"));

        SVGPath petiteFeuille = new SVGPath();
        petiteFeuille.setContent("M 18 31 C 5 29 1 20 5 10 C 17 12 23 21 21 29 Z");
        petiteFeuille.setFill(Color.web("#62a84f"));

        SVGPath nervure = new SVGPath();
        nervure.setContent("M 18 31 C 25 23 33 14 41 4");
        nervure.setFill(Color.TRANSPARENT);
        nervure.setStroke(Color.web("#34794a"));
        nervure.setStrokeWidth(1.5);

        StackPane icone = new StackPane(new Group(grandeFeuille, petiteFeuille, nervure));
        icone.setMinSize(46, 38);
        icone.setPrefSize(46, 38);
        icone.setMaxSize(46, 38);

        Label nom = new Label("NOWASTE");
        nom.setStyle("-fx-text-fill: #174536; -fx-font-size: 27px; -fx-font-weight: bold;"
                + " -fx-padding: 0 0 0 2px;");
        HBox marque = new HBox(8, icone, nom);
        marque.setAlignment(Pos.CENTER);

        Label slogan = new Label("Nothing goes to waste");
        slogan.setStyle("-fx-text-fill: #64866a; -fx-font-size: 16px; -fx-font-style: italic;");
        VBox entete = new VBox(3, marque, slogan);
        entete.setAlignment(Pos.CENTER);
        return entete;
    }

    private Label creerTitre(String texte) {
        Label titre = new Label(texte);
        titre.setStyle("-fx-text-fill: #1d4937; -fx-font-size: 23px; -fx-font-weight: bold;");
        return titre;
    }

    private Label creerSousTitre(String texte) {
        Label sousTitre = new Label(texte);
        sousTitre.setWrapText(true);
        sousTitre.setMaxWidth(LARGEUR_CHAMPS);
        sousTitre.setStyle("-fx-text-fill: #718176; -fx-font-size: 13px;");
        return sousTitre;
    }

    private VBox creerCarte(javafx.scene.Node... elements) {
        VBox carte = new VBox(11, elements);
        carte.setAlignment(Pos.CENTER);
        carte.setPadding(new Insets(24, 34, 24, 34));
        carte.setMaxWidth(420);
        carte.setStyle("-fx-background-color: white; -fx-background-radius: 20px;"
                + " -fx-border-color: #e2ebdf; -fx-border-radius: 20px;"
                + " -fx-effect: dropshadow(gaussian, rgba(33, 75, 46, 0.12), 22, 0.15, 0, 7);");
        return carte;
    }

    private void styliserChamp(Region champ) {
        champ.setStyle(STYLE_CHAMP);
        champ.setMinHeight(46);
    }

    private void styliserBoutonSecondaire(Button bouton) {
        bouton.setStyle(STYLE_BOUTON_SECONDAIRE);
        bouton.setOnMouseEntered(e -> bouton.setStyle(STYLE_BOUTON_SECONDAIRE_SURVOL));
        bouton.setOnMouseExited(e -> bouton.setStyle(STYLE_BOUTON_SECONDAIRE));
    }

    private void limiterLargeur(Region... elements) {
        for (Region element : elements) {
            element.setMaxWidth(LARGEUR_CHAMPS);
        }
    }

    private void afficher(VBox racine, double largeur, double hauteur) {
        racine.setAlignment(Pos.CENTER);
        racine.setPadding(new Insets(20));
        racine.setStyle("-fx-background-color: #f3f7f0;");
        stage.setScene(new Scene(racine, largeur, hauteur));
    }
}
