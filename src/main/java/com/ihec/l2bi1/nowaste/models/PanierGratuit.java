package com.ihec.l2bi1.nowaste.models;

import java.time.LocalDateTime;

public class PanierGratuit extends Panier {

    public static final Integer DUREE_EXCLUSIVITE_H = 2;

    public PanierGratuit(Integer id, Commercant commercant, Double prixInitial,
                         LocalDateTime heureLimite, LocalDateTime datePublication) {
        super(id, commercant, prixInitial, heureLimite, datePublication);
    }

    @Override
    public String getTypeCsv() { return "GRATUIT"; }

    @Override
    public Double calculerPrix() {
        return 0.0;
    }

    public Boolean estEnPeriodeExclusive() {
        if (this.datePublication == null || this.heureLimite == null) {
            return false;
        }
        LocalDateTime finExclusivite = this.datePublication.plusHours(DUREE_EXCLUSIVITE_H);
        LocalDateTime borne = finExclusivite.isBefore(this.heureLimite) ? finExclusivite : this.heureLimite;
        return LocalDateTime.now().isBefore(borne);
    }

    @Override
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
        if (estEnPeriodeExclusive()) {
            return b.estPrioritaire();
        }
        return b.estPrioritaire() || b.participeAuCircuitPublic();
    }
}