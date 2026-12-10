package com.ihec.l2bi1.nowaste.exceptions;

/** Levee par reserver(b, p) quand une regle metier refuse la reservation. */
public class ReservationRefuseeException extends Exception {

    private final String motif;

    public ReservationRefuseeException(String motif) {
        super(motif);
        this.motif = motif;
    }

    public String getMotif() {
        return motif;
    }
}
