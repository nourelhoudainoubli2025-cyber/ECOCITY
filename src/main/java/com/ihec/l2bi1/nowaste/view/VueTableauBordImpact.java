package com.ihec.l2bi1.nowaste.view;

import com.ihec.l2bi1.nowaste.control.IGestionReservations;
import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;

public class VueTableauBordImpact {

    private final IGestionReservations gestionReservations;
    private final ServiceCsv serviceCsv;

    public VueTableauBordImpact(IGestionReservations gestionReservations, ServiceCsv serviceCsv) {
        this.gestionReservations = gestionReservations;
        this.serviceCsv = serviceCsv;
    }

    public void afficherImpact(Beneficiaire b) {
        // TODO (Hadil)
    }

    public void exporterBilan(String chemin) {
        // TODO (Hadil)
    }
}
