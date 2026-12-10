package com.ihec.l2bi1.nowaste.models;

public class Recycleur extends Beneficiaire {

    public static final Integer MAX_RESERVATIONS = Integer.MAX_VALUE;

    public Recycleur(Integer id, String pseudo, String motDePasse) {
        super(id, pseudo, motDePasse);
    }

    @Override
    public String getRoleLibelle() { return "Recycleur"; }

    @Override
    public Integer getMaxReservations() { return MAX_RESERVATIONS; }

    @Override
    public Boolean collecteExpires() { return true; }
}
