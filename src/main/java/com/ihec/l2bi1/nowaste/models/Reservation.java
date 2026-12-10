package com.ihec.l2bi1.nowaste.models;

import java.time.LocalDateTime;

public class Reservation implements Exportable, Valorisable {

    public static final String STATUT_ACTIVE = "ACTIVE";
    public static final String STATUT_RECUPEREE = "RECUPEREE";
    public static final String STATUT_ANNULEE = "ANNULEE";
    public static final String STATUT_ABSENTE = "ABSENTE";

    private Integer id;
    private LocalDateTime dateReservation;
    private LocalDateTime dateRetrait;
    private LocalDateTime dateLimiteRetrait;
    private String statut;
    private String codeRetrait;
    private Double prixPaye;
    private Beneficiaire beneficiaire;
    private Panier panier;

    public Reservation(Integer id, Beneficiaire beneficiaire, Panier panier,
                       LocalDateTime dateReservation, LocalDateTime dateLimiteRetrait,
                       String codeRetrait, Double prixPaye) {
        this.id = id;
        this.beneficiaire = beneficiaire;
        this.panier = panier;
        this.dateReservation = dateReservation;
        this.dateLimiteRetrait = dateLimiteRetrait;
        this.codeRetrait = codeRetrait;
        this.prixPaye = prixPaye;
        this.statut = STATUT_ACTIVE;
        this.dateRetrait = null;
    }

    public Boolean confirmerRetrait(String code) {
        // TODO (Malek)
        return false;
    }

    public void annuler() {
        // TODO (Malek)
    }

    public Integer calculerPointsGagnes() {
        // TODO (Malek)
        return 0;
    }

    public Double calculerEconomie() {
        // TODO (Malek)
        return 0.0;
    }

    @Override
    public Double calculerKgSauves() {
        // TODO (Malek)
        return 0.0;
    }

    @Override
    public Double calculerCO2Evite() {
        // TODO (Malek)
        return 0.0;
    }

    @Override
    public String toCsv() {
        // TODO (Malek)
        return null;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public LocalDateTime getDateReservation() { return dateReservation; }
    public void setDateReservation(LocalDateTime dateReservation) { this.dateReservation = dateReservation; }
    public LocalDateTime getDateRetrait() { return dateRetrait; }
    public void setDateRetrait(LocalDateTime dateRetrait) { this.dateRetrait = dateRetrait; }
    public LocalDateTime getDateLimiteRetrait() { return dateLimiteRetrait; }
    public void setDateLimiteRetrait(LocalDateTime dateLimiteRetrait) { this.dateLimiteRetrait = dateLimiteRetrait; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getCodeRetrait() { return codeRetrait; }
    public void setCodeRetrait(String codeRetrait) { this.codeRetrait = codeRetrait; }
    public Double getPrixPaye() { return prixPaye; }
    public void setPrixPaye(Double prixPaye) { this.prixPaye = prixPaye; }
    public Beneficiaire getBeneficiaire() { return beneficiaire; }
    public void setBeneficiaire(Beneficiaire beneficiaire) { this.beneficiaire = beneficiaire; }
    public Panier getPanier() { return panier; }
    public void setPanier(Panier panier) { this.panier = panier; }
}
