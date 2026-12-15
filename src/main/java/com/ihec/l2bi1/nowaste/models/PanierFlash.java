package com.ihec.l2bi1.nowaste.models;

import java.time.LocalDateTime;

public class PanierFlash extends PanierReduit {

    public static final Double TAUX_REMISE_SUPP_DEFAUT = 0.20;
    public static final Integer FENETRE_HEURES_DEFAUT = 2;

    private Double tauxRemiseSupp;
    private Integer fenetreHeures;

    public PanierFlash(Integer id, Commercant commercant, Double prixInitial,
                       LocalDateTime heureLimite, LocalDateTime datePublication, Double tauxRemise) {
        super(id, commercant, prixInitial, heureLimite, datePublication, tauxRemise);
        this.tauxRemiseSupp = TAUX_REMISE_SUPP_DEFAUT;
        this.fenetreHeures = FENETRE_HEURES_DEFAUT;
    }

    public Boolean estEnPeriodeFlash() {
        if (this.heureLimite == null || this.fenetreHeures == null) {
            return false;
        }
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime debutFlash = this.heureLimite.minusHours(this.fenetreHeures);
        return !maintenant.isBefore(debutFlash) && !maintenant.isAfter(this.heureLimite);
    }

    @Override
    public String getTypeCsv() { return "FLASH"; }

    @Override
    public Double calculerPrix() {
        if (!estEnPeriodeFlash()) {
            return super.calculerPrix();
        }
        if (this.prixInitial == null) {
            return 0.0;
        }
        double remiseBase = (this.tauxRemise != null) ? Math.max(0.0, this.tauxRemise) : 0.0;
        double remiseSupp = (this.tauxRemiseSupp != null) ? Math.max(0.0, this.tauxRemiseSupp) : 0.0;
        double remiseTotale = Math.min(1.0, remiseBase + remiseSupp);
        double prix = this.prixInitial * (1.0 - remiseTotale);
        return Math.max(0.0, Math.round(prix * 100.0) / 100.0);
    }

    public Double getTauxRemiseSupp() { return tauxRemiseSupp; }
    public void setTauxRemiseSupp(Double tauxRemiseSupp) { this.tauxRemiseSupp = tauxRemiseSupp; }
    public Integer getFenetreHeures() { return fenetreHeures; }
    public void setFenetreHeures(Integer fenetreHeures) { this.fenetreHeures = fenetreHeures; }
}