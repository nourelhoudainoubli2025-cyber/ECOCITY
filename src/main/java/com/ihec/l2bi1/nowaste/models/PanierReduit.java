package com.ihec.l2bi1.nowaste.models;

import java.time.LocalDateTime;

public class PanierReduit extends Panier {

    protected Double tauxRemise;

    public PanierReduit(Integer id, Commercant commercant, Double prixInitial,
                        LocalDateTime heureLimite, LocalDateTime datePublication, Double tauxRemise) {
        super(id, commercant, prixInitial, heureLimite, datePublication);
        this.tauxRemise = tauxRemise;
    }

    @Override
    public Double calculerPrix() {
        // TODO (Malek)
        return 0.0;
    }

    public Double getTauxRemise() { return tauxRemise; }
    public void setTauxRemise(Double tauxRemise) { this.tauxRemise = tauxRemise; }
}
