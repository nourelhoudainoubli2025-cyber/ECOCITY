package com.ihec.l2bi1.nowaste.models;

public class Client extends Beneficiaire {

    public static final Integer MAX_RESERVATIONS = 3;

    private Integer points;
    private Double economies;

    public Client(Integer id, String pseudo, String motDePasse) {
        super(id, pseudo, motDePasse);
        this.points = 0;
        this.economies = 0.0;
    }

    @Override
    public String getRoleLibelle() { return "Client"; }

    @Override
    public String[] getChampsCsv() {
        String[] champs = super.getChampsCsv();
        champs[2] = String.valueOf(points != null ? points : 0);
        champs[3] = nombreCsv(economies);
        return champs;
    }

    @Override
    public Integer getMaxReservations() { return MAX_RESERVATIONS; }


    @Override
    public Boolean participeAuCircuitPublic() { return true; }

    @Override
    public void recevoirImpact(Double kg, Double co2, Double economie, Integer points) {
        // TODO (Nourelhouda)
        super.recevoirImpact(kg, co2, economie, points);
        this.points = (this.points == null ? 0 : this.points) + (points == null ? 0 : points);
        this.economies = (this.economies == null ? 0.0 : this.economies) + (economie == null ? 0.0 : economie);
    }
    @Override
    public String getResumeImpact() {
        return super.getResumeImpact() + " | Economies : " + economies + " DT | Points : " + points;
    }

    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
    public Double getEconomies() { return economies; }
    public void setEconomies(Double economies) { this.economies = economies; }
}