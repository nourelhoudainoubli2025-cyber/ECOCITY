package com.ihec.l2bi1.nowaste.control;

import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;

import java.util.ArrayList;

public class GestionPaniers implements IGestionPaniers {

    private ArrayList<Panier> paniers;
    private ServiceCsv serviceCsv;

    public GestionPaniers(ServiceCsv serviceCsv) {
        this.serviceCsv = serviceCsv;
        this.paniers = new ArrayList<>();
    }

    @Override
    public void ajouter(Panier p) {
        // TODO (Malek)
    }

    @Override
    public void modifier(Panier p) {
        // TODO (Malek)
    }

    @Override
    public void supprimer(Integer id) {
        // TODO (Malek)
    }

    @Override
    public Panier rechercher(Integer id) {
        // TODO (Malek)
        return null;
    }

    @Override
    public ArrayList<Panier> lister() {
        // TODO (Malek)
        return new ArrayList<>();
    }

    @Override
    public ArrayList<Panier> listerReservablesPar(Beneficiaire b) {
        // TODO (Malek)
        return new ArrayList<>();
    }

    @Override
    public ArrayList<Panier> listerParCommercant(Commercant c) {
        // TODO (Malek)
        return new ArrayList<>();
    }

    @Override
    public void mettreAJourExpirations() {
        // TODO (Malek)
    }

    public ArrayList<Panier> getPaniers() { return paniers; }
    public void setPaniers(ArrayList<Panier> paniers) { this.paniers = paniers; }
    public ServiceCsv getServiceCsv() { return serviceCsv; }
}
