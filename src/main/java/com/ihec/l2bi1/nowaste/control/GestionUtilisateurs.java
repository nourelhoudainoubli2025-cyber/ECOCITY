package com.ihec.l2bi1.nowaste.control;

import com.ihec.l2bi1.nowaste.models.User;

import java.util.ArrayList;

public class GestionUtilisateurs implements IGestionUtilisateurs {

    private ArrayList<User> utilisateurs;
    private ServiceCsv serviceCsv;

    public GestionUtilisateurs(ServiceCsv serviceCsv) {
        this.serviceCsv = serviceCsv;
        this.utilisateurs = new ArrayList<>();
    }

    // ----- Utilitaires prives -----

    private Integer genererProchainId() {
        int maxId = 0;
        for (User u : this.utilisateurs) {
            if (u != null && u.getId() != null && u.getId() > maxId) {
                maxId = u.getId();
            }
        }
        return maxId + 1;
    }

    private void sauvegarder() {
        if (this.serviceCsv != null) {
            this.serviceCsv.sauvegarderUtilisateurs(this.utilisateurs);
        }
    }

    /** Le pseudo est unique sans tenir compte des majuscules ("Hadil" et "hadil" sont le meme compte). */
    private static boolean memePseudo(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    // ----- CRUD -----

    @Override
    public void ajouter(User u) {
        if (u == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas etre null.");
        }
        if (pseudoExiste(u.getPseudo())) {
            throw new IllegalArgumentException("Ce pseudo est deja utilise.");
        }
        if (u.getId() == null) {
            u.setId(genererProchainId());
        } else if (rechercher(u.getId()) != null) {
            throw new IllegalArgumentException("Un utilisateur avec l'identifiant " + u.getId() + " existe deja.");
        }
        this.utilisateurs.add(u);
        sauvegarder();
    }

    @Override
    public void modifier(User u) {
        if (u == null || u.getId() == null) {
            throw new IllegalArgumentException("Utilisateur invalide pour modification.");
        }
        User existant = rechercher(u.getId());
        if (existant == null) {
            throw new IllegalArgumentException("Utilisateur introuvable (id=" + u.getId() + ").");
        }
        // Le nouveau pseudo ne doit pas appartenir a un autre compte
        for (User autre : this.utilisateurs) {
            if (autre != null && autre != existant && memePseudo(autre.getPseudo(), u.getPseudo())) {
                throw new IllegalArgumentException("Ce pseudo est deja utilise.");
            }
        }
        // Si l'objet a ete modifie "sur place", il est deja dans la liste : on evite de le remplacer
        // car les reservations et les paniers gardent une reference vers cet objet.
        if (existant != u) {
            this.utilisateurs.set(this.utilisateurs.indexOf(existant), u);
        }
        sauvegarder();
    }

    @Override
    public void supprimer(Integer id) {
        User existant = rechercher(id);
        if (existant != null) {
            this.utilisateurs.remove(existant);
            sauvegarder();
        }
    }

    @Override
    public User rechercher(Integer id) {
        if (id == null) {
            return null;
        }
        for (User u : this.utilisateurs) {
            if (u != null && id.equals(u.getId())) {
                return u;
            }
        }
        return null;
    }

    @Override
    public ArrayList<User> lister() {
        return new ArrayList<>(this.utilisateurs);
    }

    // ----- Authentification -----

    /**
     * Retourne l'utilisateur (l'objet stocke dans la liste, pas une copie) si le pseudo et le mot de passe
     * sont corrects, sinon null. Le message d'erreur ne dit pas lequel des deux est faux.
     */
    @Override
    public User seConnecter(String pseudo, String motDePasse) {
        if (pseudo == null || motDePasse == null) {
            return null;
        }
        for (User u : this.utilisateurs) {
            if (u != null && memePseudo(u.getPseudo(), pseudo)) {
                return u.verifierMotDePasse(motDePasse) ? u : null;
            }
        }
        return null;
    }

    @Override
    public Boolean pseudoExiste(String pseudo) {
        if (pseudo == null || pseudo.isBlank()) {
            return false;
        }
        for (User u : this.utilisateurs) {
            if (u != null && memePseudo(u.getPseudo(), pseudo)) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<User> getUtilisateurs() { return utilisateurs; }
    public void setUtilisateurs(ArrayList<User> utilisateurs) {
        this.utilisateurs = (utilisateurs == null) ? new ArrayList<>() : utilisateurs;
    }
    public ServiceCsv getServiceCsv() { return serviceCsv; }
}
