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
        // TODO (nourelhouda)
        this.absences = (this.absences == null ? 0 : this.absences) + 1;
        if (this.absences >= MAX_ABSENCES && this.dateFinSuspension == null) {
            this.dateFinSuspension = LocalDateTime.now().plusDays(DUREE_SUSPENSION_JOURS);
        }
    }

    public Boolean estSuspendu() {
        // TODO (Nourelhouda)
        if (this.dateFinSuspension == null) {
            return false;
        }
        if (LocalDateTime.now().isBefore(this.dateFinSuspension)) {
            return true;
        }
        // La suspension est terminee : on repart de zero
        this.dateFinSuspension = null;
        this.absences = 0;
        return false;
    }

    @Override
    public Beneficiaire enTantQueBeneficiaire() { return this; }

    @Override
    public String[] getChampsCsv() {
        String[] champs = super.getChampsCsv();
        champs[4] = String.valueOf(absences != null ? absences : 0);
        champs[5] = nombreCsv(kgSauves);
        champs[6] = nombreCsv(co2Evite);
        champs[7] = String.valueOf(nbPaniers != null ? nbPaniers : 0);
        champs[8] = dateFinSuspension != null ? dateFinSuspension.toString() : "";
        return champs;
    }

    public abstract Integer getMaxReservations();

    public Boolean estPrioritaire() { return false; }

    public Boolean participeAuCircuitPublic() { return false; }

    public Boolean collecteExpires() { return false; }

    public void recevoirImpact(Double kg, Double co2, Double economie, Integer points) {
        // TODO (Nourelhouda)
        this.kgSauves = (this.kgSauves == null ? 0.0 : this.kgSauves) + (kg == null ? 0.0 : kg);
        this.co2Evite = (this.co2Evite == null ? 0.0 : this.co2Evite) + (co2 == null ? 0.0 : co2);
        this.nbPaniers = (this.nbPaniers == null ? 0 : this.nbPaniers) + 1;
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