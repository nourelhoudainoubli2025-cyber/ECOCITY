package com.ihec.l2bi1.nowaste.control;

import com.ihec.l2bi1.nowaste.exceptions.ReservationRefuseeException;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.Reservation;

import java.util.ArrayList;

public class GestionReservations implements IGestionReservations {

    private ArrayList<Reservation> reservations;
    private IGestionPaniers gestionPaniers;
    private IGestionUtilisateurs gestionUtilisateurs;
    private ServiceCsv serviceCsv;

    public GestionReservations(IGestionPaniers gestionPaniers, IGestionUtilisateurs gestionUtilisateurs,
                               ServiceCsv serviceCsv) {
        this.gestionPaniers = gestionPaniers;
        this.gestionUtilisateurs = gestionUtilisateurs;
        this.serviceCsv = serviceCsv;
        this.reservations = new ArrayList<>();
    }

    @Override
    public void ajouter(Reservation r) {
        // TODO (Malek)
    }

    @Override
    public void modifier(Reservation r) {
        // TODO (Malek)
    }

    @Override
    public void supprimer(Integer id) {
        // TODO (Malek)
    }

    @Override
    public Reservation rechercher(Integer id) {
        // TODO (Malek)
        return null;
    }

    @Override
    public ArrayList<Reservation> lister() {
        // TODO (Malek)
        return new ArrayList<>();
    }

    @Override
    public Reservation reserver(Beneficiaire b, Panier p) throws ReservationRefuseeException {
        // TODO (Malek)
        return null;
    }

    @Override
    public void annulerReservation(Reservation r) {
        // TODO (Malek)
    }

    @Override
    public Boolean confirmerRetrait(Reservation r, String code, Commercant c) {
        // TODO (Malek)
        return false;
    }

    @Override
    public void traiterAbsences() {
        // TODO (Malek)
    }

    @Override
    public ArrayList<Reservation> listerParBeneficiaire(Beneficiaire b) {
        // TODO (Malek)
        return new ArrayList<>();
    }

    @Override
    public ArrayList<Reservation> listerParPanier(Panier p) {
        // TODO (Malek)
        return new ArrayList<>();
    }

    @Override
    public Integer compterActives(Beneficiaire b) {
        // TODO (Malek)
        return 0;
    }

    public ArrayList<Reservation> getReservations() { return reservations; }
    public void setReservations(ArrayList<Reservation> reservations) { this.reservations = reservations; }
}
