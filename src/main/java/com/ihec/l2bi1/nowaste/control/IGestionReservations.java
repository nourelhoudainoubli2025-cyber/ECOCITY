package com.ihec.l2bi1.nowaste.control;

import com.ihec.l2bi1.nowaste.exceptions.ReservationRefuseeException;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.Reservation;

import java.util.ArrayList;

public interface IGestionReservations {

    void ajouter(Reservation r);

    void modifier(Reservation r);

    void supprimer(Integer id);

    Reservation rechercher(Integer id);

    ArrayList<Reservation> lister();

    Reservation reserver(Beneficiaire b, Panier p) throws ReservationRefuseeException;

    void annulerReservation(Reservation r);

    Boolean confirmerRetrait(Reservation r, String code, Commercant c);

    void traiterAbsences();

    ArrayList<Reservation> listerParBeneficiaire(Beneficiaire b);

    ArrayList<Reservation> listerParPanier(Panier p);

    Integer compterActives(Beneficiaire b);
}
