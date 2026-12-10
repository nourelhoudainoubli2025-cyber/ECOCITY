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

    public String getNomCommerce() { return nomCommerce; }
    public void setNomCommerce(String nomCommerce) { this.nomCommerce = nomCommerce; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
}
