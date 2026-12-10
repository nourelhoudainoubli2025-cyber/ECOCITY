package com.ihec.l2bi1.nowaste.control;

import com.ihec.l2bi1.nowaste.models.User;

import java.util.ArrayList;

public class GestionUtilisateurs implements IGestionUtilisateurs {

    private ArrayList<User> utilisateurs;
    private ServiceCsv serviceCsv;

    public GestionUtilisateurs(ServiceCsv serviceCsv) {
        this.serviceCsv = serviceCsv;
        this.utilisateurs = new ArrayList<>();
    }

    @Override
    public void ajouter(User u) {
        // TODO (Neji)
    }

    @Override
    public void modifier(User u) {
        // TODO (Neji)
    }

    @Override
    public void supprimer(Integer id) {
        // TODO (Neji)
    }

    @Override
    public User rechercher(Integer id) {
        // TODO (Neji)
        return null;
    }

    @Override
    public ArrayList<User> lister() {
        // TODO (Neji)
        return new ArrayList<>();
    }

    @Override
    public User seConnecter(String pseudo, String motDePasse) {
        // TODO (Neji)
        return null;
    }

    @Override
    public Boolean pseudoExiste(String pseudo) {
        // TODO (Neji)
        return false;
    }

    public ArrayList<User> getUtilisateurs() { return utilisateurs; }
    public void setUtilisateurs(ArrayList<User> utilisateurs) { this.utilisateurs = utilisateurs; }
    public ServiceCsv getServiceCsv() { return serviceCsv; }
}
