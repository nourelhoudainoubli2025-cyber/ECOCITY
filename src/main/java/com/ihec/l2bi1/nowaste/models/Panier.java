package com.ihec.l2bi1.nowaste.models;

import java.time.LocalDateTime;
import java.util.ArrayList;

public abstract class Panier implements Valorisable {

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
        if (commercant == null) {
            throw new IllegalArgumentException("Un panier doit obligatoirement etre associe a un commercant.");
        }
        if (prixInitial == null || prixInitial < 0.0) {
            throw new IllegalArgumentException("Le prix initial d'un panier ne peut pas etre negatif.");
        }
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
        if (p == null) {
            throw new IllegalArgumentException("Le produit ne peut pas etre null.");
        }
        if (p.getQuantite() == null || p.getQuantite() <= 0) {
            throw new IllegalArgumentException("La quantite du produit doit etre strictement positive.");
        }
        if (p.getPoidsKg() == null || p.getPoidsKg() <= 0) {
            throw new IllegalArgumentException("Le poids unitaire du produit doit etre strictement positif.");
        }
        if (p.estPerime()) {
            throw new IllegalArgumentException("Un produit perime ne peut pas etre ajoute au panier.");
        }
        if (this.heureLimite != null && p.getDatePeremption() != null
                && this.heureLimite.toLocalDate().isAfter(p.getDatePeremption())) {
            throw new IllegalArgumentException("L'heure limite depasse la date de peremption du produit.");
        }
        this.produits.add(p);
        recalculerPoidsTotal();
    }

    public void retirerProduit(Produit p) {
        if (p != null && this.produits.remove(p)) {
            recalculerPoidsTotal();
        }
    }

    protected void recalculerPoidsTotal() {
        double somme = 0.0;
        for (Produit prod : this.produits) {
            somme += prod.calculerPoidsTotal();
        }
        this.poidsTotal = Math.round(somme * 1000.0) / 1000.0;
    }

    public abstract Double calculerPrix();

    /** Type ecrit dans paniers.csv ; redefini par chaque sous-classe (remplace une chaine de instanceof). */
    public String getTypeCsv() { return "PANIER"; }

    /** Taux de remise ecrit dans paniers.csv ; 0 par defaut, redefini par PanierReduit. */
    public Double getTauxRemiseCsv() { return 0.0; }

    public Boolean estReservablePar(Beneficiaire b) {
        if (b == null) {
            return false;
        }
        if (STATUT_EXPIRE.equals(this.statut)) {
            return b.collecteExpires();
        }
        if (!STATUT_DISPONIBLE.equals(this.statut)
                || (this.heureLimite != null && LocalDateTime.now().isAfter(this.heureLimite))) {
            return false;
        }
        return b.participeAuCircuitPublic();
    }

    public void verifierExpiration() {
        if (STATUT_DISPONIBLE.equals(this.statut)
                && this.heureLimite != null
                && LocalDateTime.now().isAfter(this.heureLimite)) {
            this.statut = STATUT_EXPIRE;
        }
    }

    @Override
    public Double calculerKgSauves() {
        if (this.produits != null && !this.produits.isEmpty()) {
            recalculerPoidsTotal();
        }
        return this.poidsTotal != null ? this.poidsTotal : 0.0;
    }

    @Override
    public Double calculerCO2Evite() {
        return calculerKgSauves() * Valorisable.FACTEUR_CO2_PAR_KG;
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
    public Double getPoidsTotal() { return calculerKgSauves(); }
    public void setPoidsTotal(Double poidsTotal) { this.poidsTotal = poidsTotal; }
    public Commercant getCommercant() { return commercant; }
    public void setCommercant(Commercant commercant) { this.commercant = commercant; }
    public ArrayList<Produit> getProduits() { return produits; }
    public void setProduits(ArrayList<Produit> produits) {
        this.produits = (produits != null) ? produits : new ArrayList<>();
        recalculerPoidsTotal();
    }
}