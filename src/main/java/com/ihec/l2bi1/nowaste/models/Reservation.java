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
        // TODO (Nour)
        if (!STATUT_ACTIVE.equals(this.statut)) {
            return false;
        }
        if (code == null || this.codeRetrait == null || !this.codeRetrait.equals(code.trim())) {
            return false;
        }
        this.statut = STATUT_RECUPEREE;
        this.dateRetrait = LocalDateTime.now();
        return true;    }

    public void annuler() {
        // TODO (Nour)
        if (STATUT_ACTIVE.equals(this.statut)) {
            this.statut = STATUT_ANNULEE;
        }
    }

    public Integer calculerPointsGagnes() {
        // TODO (Nour)
        return 10 + (int) Math.round(calculerKgSauves());
    }

    public Double calculerEconomie() {
        // TODO (Nour)
        if (this.panier == null || this.panier.getPrixInitial() == null) {
            return 0.0;
        }
        double paye = (this.prixPaye != null) ? this.prixPaye : 0.0;
        return Math.max(0.0, this.panier.getPrixInitial() - paye);
    }

    @Override
    public Double calculerKgSauves() {
        // TODO (Nour)
        return (this.panier != null) ? this.panier.calculerKgSauves() : 0.0;
    }

    @Override
    public Double calculerCO2Evite() {
        // TODO (Nour)
        return calculerKgSauves() * Valorisable.FACTEUR_CO2_PAR_KG;
    }
//Ligne d'export sous la forme : Date;Commerce;Type;Poids;Prix;Economie;CO2;Points
    @Override
    public String toCsv() {
        // TODO (Nour)
        LocalDateTime date = (this.dateRetrait != null) ? this.dateRetrait : this.dateReservation;
        String commerce = (this.panier != null && this.panier.getCommercant() != null)
                ? this.panier.getCommercant().getNomCommerce() : "";
        String type = (this.panier != null)
                ? this.panier.getClass().getSimpleName().replace("Panier", "") : "";
        int points = (this.beneficiaire != null && this.beneficiaire.participeAuCircuitPublic())
                ? calculerPointsGagnes() : 0;
        return String.format(java.util.Locale.FRANCE, "%s;%s;%s;%.1f;%.2f;%.2f;%.1f;%d",
                (date != null ? date.toLocalDate() : ""), commerce, type,
                calculerKgSauves(), (this.prixPaye != null ? this.prixPaye : 0.0),
                calculerEconomie(), calculerCO2Evite(), points);    }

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
