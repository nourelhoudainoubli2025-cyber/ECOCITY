package com.ihec.l2bi1.nowaste.models;

public interface Valorisable {

    Double FACTEUR_CO2_PAR_KG = 2.5;

    Double calculerKgSauves();

    Double calculerCO2Evite();
}
