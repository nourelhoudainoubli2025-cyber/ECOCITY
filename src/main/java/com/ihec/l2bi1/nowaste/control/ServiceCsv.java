package com.ihec.l2bi1.nowaste.control;

import com.ihec.l2bi1.nowaste.models.Exportable;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.Reservation;
import com.ihec.l2bi1.nowaste.models.User;

import java.util.ArrayList;

public class ServiceCsv {

    private static final String EN_TETE_EXPORT = "Date;Commerce;Type;Poids;Prix;Economie;CO2;Points";

    private String dossierDonnees;

    public ServiceCsv(String dossierDonnees) {
        this.dossierDonnees = dossierDonnees;
    }

    public ArrayList<User> chargerUtilisateurs() {
        // TODO (Neji)
        return new ArrayList<>();
    }

    public void sauvegarderUtilisateurs(ArrayList<User> liste) {
        // TODO (Neji)
    }

    public ArrayList<Panier> chargerPaniers(ArrayList<User> utilisateurs) {
        // TODO (Neji)
        return new ArrayList<>();
    }

    public void sauvegarderPaniers(ArrayList<Panier> liste) {
        // TODO (Neji)
    }

    public ArrayList<Reservation> chargerReservations(ArrayList<User> utilisateurs, ArrayList<Panier> paniers) {
        // TODO (Neji)
        return new ArrayList<>();
    }

    public void sauvegarderReservations(ArrayList<Reservation> liste) {
        // TODO (Neji)
    }

    public void exporterBilan(ArrayList<Exportable> lignes, String chemin) {
        // TODO (Neji)
    }

    public String getDossierDonnees() { return dossierDonnees; }
    public void setDossierDonnees(String dossierDonnees) { this.dossierDonnees = dossierDonnees; }
    public static String getEnTeteExport() { return EN_TETE_EXPORT; }
}
