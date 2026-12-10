package com.ihec.l2bi1.nowaste.view;

import com.ihec.l2bi1.nowaste.control.IGestionPaniers;
import com.ihec.l2bi1.nowaste.control.IGestionReservations;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.Reservation;

public class VueEspaceCommercant {

    private final IGestionPaniers gestionPaniers;
    private final IGestionReservations gestionReservations;
    private final Commercant commercant;

    public VueEspaceCommercant(IGestionPaniers gestionPaniers, IGestionReservations gestionReservations,
                               Commercant commercant) {
        this.gestionPaniers = gestionPaniers;
        this.gestionReservations = gestionReservations;
        this.commercant = commercant;
    }

    public void afficherMesPaniers() {
        // TODO (Hadil)
    }

    public void publierPanier() {
        // TODO (Hadil)
    }

    public void modifierPanier(Panier p) {
        // TODO (Hadil)
    }

    public void retirerPanier(Panier p) {
        // TODO (Hadil)
    }

    public void afficherReservations(Panier p) {
        // TODO (Hadil)
    }

    public void confirmerRetrait(Reservation r, String code) {
        // TODO (Hadil)
    }

    public void afficherMessage(String message) {
        // TODO (Hadil)
    }
}
