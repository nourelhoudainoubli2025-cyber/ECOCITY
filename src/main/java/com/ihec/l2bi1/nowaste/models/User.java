package com.ihec.l2bi1.nowaste.models;

public abstract class User {

    protected Integer id;
    protected String pseudo;
    protected String motDePasse;

    public User(Integer id, String pseudo, String motDePasse) {
        this.id = id;
        this.pseudo = pseudo;
        this.motDePasse = motDePasse;
    }

    public Boolean verifierMotDePasse(String saisie) {
        // TODO (Neji)
        return false;
    }

    public abstract String getRoleLibelle();

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getPseudo() { return pseudo; }
    public void setPseudo(String pseudo) { this.pseudo = pseudo; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}
