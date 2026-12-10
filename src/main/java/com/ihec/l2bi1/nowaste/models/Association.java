package com.ihec.l2bi1.nowaste.models;

public class Association extends Beneficiaire {

    public static final Integer MAX_RESERVATIONS = 5;

    public Association(Integer id, String pseudo, String motDePasse) {
        super(id, pseudo, motDePasse);
    }

    @Override
    public String getRoleLibelle() { return "Association"; }

    @Override
    public Integer getMaxReservations() { return MAX_RESERVATIONS; }

    @Override
    public Boolean estPrioritaire() { return true; }
}
