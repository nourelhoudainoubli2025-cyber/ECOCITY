package com.ihec.l2bi1.nowaste.models;

public class Commercant extends User {

    private String nomCommerce;
    private String adresse;

    public Commercant(Integer id, String pseudo, String motDePasse, String nomCommerce, String adresse) {
        super(id, pseudo, motDePasse);
        this.nomCommerce = nomCommerce;
        this.adresse = adresse;
    }

    @Override
    public String getRoleLibelle() { return "Commercant"; }

    @Override
    public Commercant enTantQueCommercant() { return this; }

    @Override
    public String[] getChampsCsv() {
        String[] champs = super.getChampsCsv();
        champs[0] = nomCommerce == null ? "" : nomCommerce;
        champs[1] = adresse == null ? "" : adresse;
        return champs;
    }

    public String getNomCommerce() { return nomCommerce; }
    public void setNomCommerce(String nomCommerce) { this.nomCommerce = nomCommerce; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
}