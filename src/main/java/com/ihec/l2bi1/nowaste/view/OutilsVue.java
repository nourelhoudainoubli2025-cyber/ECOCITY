package com.ihec.l2bi1.nowaste.view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;

import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.Reservation;

/**
 * Outils communs aux écrans du package view : formats d'affichage, boîtes de
 * dialogue et colonnes de tableau. Cette classe ne contient aucune règle métier.
 */
final class OutilsVue {

    /** Vert principal de l'application (couleur de la charte NOWASTE). */
    static final String VERT = "#274e13";

    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private OutilsVue() {
    }

    // ---------- Formats d'affichage ----------

    static String dateHeure(LocalDateTime date) {
        return date == null ? "" : date.format(FORMAT_DATE_HEURE);
    }

    static String date(LocalDate date) {
        return date == null ? "" : date.format(FORMAT_DATE);
    }

    static String montant(Double valeur) {
        return valeur == null ? "" : String.format(Locale.FRANCE, "%.2f DT", valeur);
    }

    static String poids(Double kg) {
        return kg == null ? "" : String.format(Locale.FRANCE, "%.1f kg", kg);
    }

    /** Libellé du type d'un panier, déduit de sa classe (sans instanceof). */
    static String typePanier(Panier panier) {
        if (panier == null) {
            return "";
        }
        String nom = panier.getClass().getSimpleName();
        if (nom.equals("PanierGratuit")) {
            return "Gratuit";
        }
        if (nom.equals("PanierReduit")) {
            return "Réduit";
        }
        if (nom.equals("PanierFlash")) {
            return "Flash";
        }
        return nom;
    }

    static String nomCommerce(Panier panier) {
        if (panier == null) {
            return "";
        }
        Commercant commercant = panier.getCommercant();
        if (commercant == null || commercant.getNomCommerce() == null) {
            return "";
        }
        return commercant.getNomCommerce();
    }

    static String libelleStatutPanier(String statut) {
        if (Panier.STATUT_DISPONIBLE.equals(statut)) {
            return "Disponible";
        }
        if (Panier.STATUT_RESERVE.equals(statut)) {
            return "Réservé";
        }
        if (Panier.STATUT_RECUPERE.equals(statut)) {
            return "Récupéré";
        }
        if (Panier.STATUT_EXPIRE.equals(statut)) {
            return "Expiré";
        }
        return statut == null ? "" : statut;
    }

    static String libelleStatutReservation(String statut) {
        if (Reservation.STATUT_ACTIVE.equals(statut)) {
            return "Active";
        }
        if (Reservation.STATUT_RECUPEREE.equals(statut)) {
            return "Récupérée";
        }
        if (Reservation.STATUT_ANNULEE.equals(statut)) {
            return "Annulée";
        }
        if (Reservation.STATUT_ABSENTE.equals(statut)) {
            return "Absente";
        }
        return statut == null ? "" : statut;
    }

    /** Message à afficher pour une exception, jamais vide. */
    static String motif(Exception e) {
        String message = e.getMessage();
        if (message == null || message.trim().isEmpty()) {
            return "L'opération a été refusée.";
        }
        return message;
    }

    // ---------- Saisie ----------

    /** Lit un nombre décimal, avec une virgule ou un point. */
    static double lireDouble(String texte, String champ) {
        if (texte == null || texte.trim().isEmpty()) {
            throw new IllegalArgumentException("Le champ « " + champ + " » est obligatoire.");
        }
        try {
            return Double.parseDouble(texte.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Le champ « " + champ + " » doit être un nombre.");
        }
    }

    /** Lit un entier. */
    static int lireEntier(String texte, String champ) {
        if (texte == null || texte.trim().isEmpty()) {
            throw new IllegalArgumentException("Le champ « " + champ + " » est obligatoire.");
        }
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Le champ « " + champ + " » doit être un nombre entier.");
        }
    }

    // ---------- Boîtes de dialogue ----------

    static void info(String titre, String message) {
        Alert alerte = new Alert(AlertType.INFORMATION, message, ButtonType.OK);
        alerte.setTitle(titre);
        alerte.setHeaderText(null);
        alerte.showAndWait();
    }

    static void erreur(String titre, String message) {
        Alert alerte = new Alert(AlertType.ERROR, message, ButtonType.OK);
        alerte.setTitle(titre);
        alerte.setHeaderText(null);
        alerte.showAndWait();
    }

    static boolean confirmer(String titre, String message) {
        Alert alerte = new Alert(AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alerte.setTitle(titre);
        alerte.setHeaderText(null);
        return alerte.showAndWait().filter(bouton -> bouton == ButtonType.YES).isPresent();
    }

    // ---------- Composants ----------

    static Label titre(String texte) {
        Label label = new Label(texte);
        label.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + VERT + ";");
        return label;
    }

    static Label sousTitre(String texte) {
        Label label = new Label(texte);
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + VERT + ";");
        return label;
    }

    /** Colonne de texte non triable (le tri alphabétique fausserait les montants et les dates). */
    static <T> TableColumn<T, String> colonne(String titre, double largeur, Function<T, String> valeur) {
        TableColumn<T, String> colonne = new TableColumn<>(titre);
        colonne.setCellValueFactory(cellule -> {
            String texte = valeur.apply(cellule.getValue());
            return new SimpleStringProperty(texte == null ? "" : texte);
        });
        colonne.setPrefWidth(largeur);
        colonne.setSortable(false);
        return colonne;
    }
}
