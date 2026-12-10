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
        // TODO (Malek)
        return false;
    }

    @Override
    public Double calculerPrix() {
        // TODO (Malek)
        return 0.0;
    }

    public Double getTauxRemiseSupp() { return tauxRemiseSupp; }
    public void setTauxRemiseSupp(Double tauxRemiseSupp) { this.tauxRemiseSupp = tauxRemiseSupp; }
    public Integer getFenetreHeures() { return fenetreHeures; }
    public void setFenetreHeures(Integer fenetreHeures) { this.fenetreHeures = fenetreHeures; }
}
