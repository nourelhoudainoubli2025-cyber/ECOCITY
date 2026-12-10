package com.ihec.l2bi1.nowaste.models;

import java.time.LocalDateTime;

public abstract class Beneficiaire extends User implements Valorisable {

    protected static final Integer MAX_ABSENCES = 3;
    protected static final Integer DUREE_SUSPENSION_JOURS = 7;

    protected Integer absences;
    protected Double kgSauves;
    protected Double co2Evite;
    protected Integer nbPaniers;
    protected LocalDateTime dateFinSuspension;

    public Beneficiaire(Integer id, String pseudo, String motDePasse) {
        super(id, pseudo, motDePasse);
        this.absences = 0;
        this.kgSauves = 0.0;
        this.co2Evite = 0.0;
        this.nbPaniers = 0;
        this.dateFinSuspension = null;
    }
    public String getResumeImpact() {
        return "Paniers : " + nbPaniers + " | Nourriture sauvee : " + kgSauves + " kg | CO2 evite : " + co2Evite + " kg";
    }

    public void ajouterAbsence() {
        // TODO (Neji)
    }

    public Boolean estSuspendu() {
        // TODO (Neji)
        return false;
    }

    public abstract Integer getMaxReservations();

    public Boolean estPrioritaire() { return false; }

    public Boolean participeAuCircuitPublic() { return false; }

    public Boolean collecteExpires() { return false; }

    public void recevoirImpact(Double kg, Double co2, Double economie, Integer points) {
        // TODO (Neji)
    }

    @Override
    public Double calculerKgSauves() { return kgSauves; }

    @Override
    public Double calculerCO2Evite() { return co2Evite; }

    public Integer getAbsences() { return absences; }
    public void setAbsences(Integer absences) { this.absences = absences; }
    public Double getKgSauves() { return kgSauves; }
    public void setKgSauves(Double kgSauves) { this.kgSauves = kgSauves; }
    public Double getCo2Evite() { return co2Evite; }
    public void setCo2Evite(Double co2Evite) { this.co2Evite = co2Evite; }
    public Integer getNbPaniers() { return nbPaniers; }
    public void setNbPaniers(Integer nbPaniers) { this.nbPaniers = nbPaniers; }
    public LocalDateTime getDateFinSuspension() { return dateFinSuspension; }
    public void setDateFinSuspension(LocalDateTime dateFinSuspension) { this.dateFinSuspension = dateFinSuspension; }
}
