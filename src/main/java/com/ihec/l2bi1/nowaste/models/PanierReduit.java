package com.ihec.l2bi1.nowaste.models;

import java.time.LocalDateTime;

public class PanierReduit extends Panier {

    protected Double tauxRemise;

    public PanierReduit(Integer id, Commercant commercant, Double prixInitial,
                        LocalDateTime heureLimite, LocalDateTime datePublication, Double tauxRemise) {
        super(id, commercant, prixInitial, heureLimite, datePublication);
        if (tauxRemise == null || tauxRemise < 0.0 || tauxRemise > 1.0) {
            throw new IllegalArgumentException("Le taux de remise doit etre compris entre 0.0 et 1.0.");
        }
        this.tauxRemise = tauxRemise;
    }

    @Override
    public String getTypeCsv() { return "REDUIT"; }

    @Override
    public Double getTauxRemiseCsv() { return tauxRemise != null ? tauxRemise : 0.0; }

    @Override
    public Double calculerPrix() {
        if (this.prixInitial == null) {
            return 0.0;
        }
        double remise = (this.tauxRemise != null) ? Math.max(0.0, Math.min(1.0, this.tauxRemise)) : 0.0;
        double prix = this.prixInitial * (1.0 - remise);
        return Math.max(0.0, Math.round(prix * 100.0) / 100.0);
    }

    public Double getTauxRemise() {
        return tauxRemise;
    }

    public void setTauxRemise(Double tauxRemise) {
        if (tauxRemise == null || tauxRemise < 0.0 || tauxRemise > 1.0) {
            throw new IllegalArgumentException("Le taux de remise doit etre compris entre 0.0 et 1.0.");
        }
        this.tauxRemise = tauxRemise;
    }
}