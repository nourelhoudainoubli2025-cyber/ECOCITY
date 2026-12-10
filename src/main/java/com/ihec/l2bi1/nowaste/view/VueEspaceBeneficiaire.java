package com.ihec.l2bi1.nowaste.view;

import com.ihec.l2bi1.nowaste.control.IGestionPaniers;
import com.ihec.l2bi1.nowaste.control.IGestionReservations;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.Reservation;

import java.util.ArrayList;

public class VueEspaceBeneficiaire {

    private final IGestionPaniers gestionPaniers;
    private final IGestionReservations gestionReservations;
    private final Beneficiaire beneficiaire;

    public VueEspaceBeneficiaire(IGestionPaniers gestionPaniers, IGestionReservations gestionReservations,
                                 Beneficiaire beneficiaire) {
        this.gestionPaniers = gestionPaniers;
        this.gestionReservations = gestionReservations;
        this.beneficiaire = beneficiaire;
    }

    public void afficherPaniers(ArrayList<Panier> liste) {
        // TODO (Hadil)
    }

    public void reserver(Panier p) {
        // TODO (Hadil)
    }

    public void annulerReservation(Reservation r) {
        // TODO (Hadil)
    }

    public void ouvrirImpact() {
        // TODO (Hadil)
    }

    public void afficherMessage(String message) {
        // TODO (Hadil)
    }
}
