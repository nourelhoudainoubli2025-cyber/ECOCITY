package com.ihec.l2bi1.nowaste.models;

import java.time.LocalDateTime;

public class PanierGratuit extends Panier {

    public static final Integer DUREE_EXCLUSIVITE_H = 2;

    public PanierGratuit(Integer id, Commercant commercant, Double prixInitial,
                         LocalDateTime heureLimite, LocalDateTime datePublication) {
        super(id, commercant, prixInitial, heureLimite, datePublication);
    }

    @Override
    public Double calculerPrix() {
        // TODO (Malek)
        return 0.0;
    }

    public Boolean estEnPeriodeExclusive() {
        // TODO (Malek)
        return false;
    }

    @Override
    public Boolean estReservablePar(Beneficiaire b) {
        // TODO (Malek)
        return false;
    }
}
