package com.ihec.l2bi1.nowaste.models;

import java.time.LocalDateTime;
import java.util.ArrayList;

public abstract class Panier implements Exportable, Valorisable {

    public static final String STATUT_DISPONIBLE = "DISPONIBLE";
    public static final String STATUT_RESERVE = "RESERVE";
    public static final String STATUT_RECUPERE = "RECUPERE";
    public static final String STATUT_EXPIRE = "EXPIRE";

    protected Integer id;
    protected Double prixInitial;
    protected LocalDateTime heureLimite;
    protected LocalDateTime datePublication;
    protected String statut;
    protected Double poidsTotal;
    protected Commercant commercant;
    protected ArrayList<Produit> produits;

    public Panier(Integer id, Commercant commercant, Double prixInitial,
                  LocalDateTime heureLimite, LocalDateTime datePublication) {
        this.id = id;
        this.commercant = commercant;
        this.prixInitial = prixInitial;
        this.heureLimite = heureLimite;
        this.datePublication = datePublication;
        this.statut = STATUT_DISPONIBLE;
        this.poidsTotal = 0.0;
        this.produits = new ArrayList<>();
    }

    public void ajouterProduit(Produit p) {
        // TODO (Malek)
    }

    public void retirerProduit(Produit p) {
        // TODO (Malek)
    }

    public abstract Double calculerPrix();

    public Boolean estReservablePar(Beneficiaire b) {
        // TODO (Malek)
        return false;
    }

    public void verifierExpiration() {
        // TODO (Malek)
    }

    @Override
    public Double calculerKgSauves() {
        // TODO (Malek)
        return 0.0;
    }

    @Override
    public Double calculerCO2Evite() {
        // TODO (Malek)
        return 0.0;
    }

    @Override
    public String toCsv() {
        // TODO (Malek)
        return null;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Double getPrixInitial() { return prixInitial; }
    public void setPrixInitial(Double prixInitial) { this.prixInitial = prixInitial; }
    public LocalDateTime getHeureLimite() { return heureLimite; }
    public void setHeureLimite(LocalDateTime heureLimite) { this.heureLimite = heureLimite; }
    public LocalDateTime getDatePublication() { return datePublication; }
    public void setDatePublication(LocalDateTime datePublication) { this.datePublication = datePublication; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Double getPoidsTotal() { return poidsTotal; }
    public void setPoidsTotal(Double poidsTotal) { this.poidsTotal = poidsTotal; }
    public Commercant getCommercant() { return commercant; }
    public void setCommercant(Commercant commercant) { this.commercant = commercant; }
    public ArrayList<Produit> getProduits() { return produits; }
    public void setProduits(ArrayList<Produit> produits) { this.produits = produits; }
}
