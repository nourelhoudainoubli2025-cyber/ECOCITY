package com.ihec.l2bi1.nowaste.models;

public abstract class User {

    protected Integer id;
    protected String pseudo;
    protected String motDePasse;

    public User(Integer id, String pseudo, String motDePasse) {
        this.id = id;
        // On passe par les setters pour que les memes controles s'appliquent partout
        setPseudo(pseudo);
        setMotDePasse(motDePasse);
    }

    /** Vrai si la saisie est exactement le mot de passe du compte (sensible a la casse). */
    public Boolean verifierMotDePasse(String saisie) {
        return saisie != null && this.motDePasse != null && this.motDePasse.equals(saisie);
    }

    public abstract String getRoleLibelle();

    /** Refuse une valeur vide ou contenant un caractere qui casserait le fichier CSV (';' ou saut de ligne). */
    private static String verifierTexteCsv(String valeur, String nomChamp) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(nomChamp + " ne peut pas etre vide.");
        }
        if (valeur.indexOf(';') >= 0 || valeur.indexOf('\n') >= 0 || valeur.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(nomChamp + " ne doit pas contenir de point-virgule ni de saut de ligne.");
        }
        return valeur;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getPseudo() { return pseudo; }
    public void setPseudo(String pseudo) {
        this.pseudo = verifierTexteCsv(pseudo, "Le pseudo").trim();
    }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) {
        this.motDePasse = verifierTexteCsv(motDePasse, "Le mot de passe");
    }
}
