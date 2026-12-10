package com.ihec.l2bi1.nowaste.models;

import java.time.LocalDate;

public class Produit {

    private String nom;
    private Integer quantite;
    private Double poidsKg;
    private LocalDate datePeremption;

    public Produit(String nom, Integer quantite, Double poidsKg, LocalDate datePeremption) {
        this.nom = nom;
        this.quantite = quantite;
        this.poidsKg = poidsKg;
        this.datePeremption = datePeremption;
    }

    public Boolean estPerime() {
        // TODO (Malek)
        return false;
    }

    public Double calculerPoidsTotal() {
        // TODO (Malek)
        return 0.0;
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
    public Double getPoidsKg() { return poidsKg; }
    public void setPoidsKg(Double poidsKg) { this.poidsKg = poidsKg; }
    public LocalDate getDatePeremption() { return datePeremption; }
    public void setDatePeremption(LocalDate datePeremption) { this.datePeremption = datePeremption; }
}
