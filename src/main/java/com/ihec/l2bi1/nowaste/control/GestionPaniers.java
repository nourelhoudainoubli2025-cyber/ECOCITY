package com.ihec.l2bi1.nowaste.control;

import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.Produit;

import java.util.ArrayList;

public class GestionPaniers implements IGestionPaniers {

    private ArrayList<Panier> paniers;
    private ServiceCsv serviceCsv;

    public GestionPaniers(ServiceCsv serviceCsv) {
        this.serviceCsv = serviceCsv;
        this.paniers = new ArrayList<>();
    }

    private void validerPanierPourPublication(Panier p) {
        if (p == null) {
            throw new IllegalArgumentException("Le panier ne peut pas etre null.");
        }
        if (p.getCommercant() == null) {
            throw new IllegalArgumentException("Le panier doit etre associe a un commercant.");
        }
        if (p.getProduits() == null || p.getProduits().isEmpty()) {
            throw new IllegalArgumentException("Un panier doit contenir au moins un produit.");
        }
        for (Produit prod : p.getProduits()) {
            if (prod == null || prod.getQuantite() == null || prod.getQuantite() <= 0) {
                throw new IllegalArgumentException("Chaque produit doit avoir une quantite strictement positive.");
            }
            if (prod.estPerime()) {
                throw new IllegalArgumentException("Impossible de publier un produit perime : " + prod.getNom());
            }
            if (p.getHeureLimite() != null && prod.getDatePeremption() != null
                    && p.getHeureLimite().toLocalDate().isAfter(prod.getDatePeremption())) {
                throw new IllegalArgumentException("L'heure limite depasse la date de peremption de : " + prod.getNom());
            }
        }
    }

    private Integer genererProchainId() {
        int maxId = 0;
        for (Panier p : this.paniers) {
            if (p.getId() != null && p.getId() > maxId) {
                maxId = p.getId();
            }
        }
        return maxId + 1;
    }

    private void sauvegarder() {
        if (this.serviceCsv != null) {
            this.serviceCsv.sauvegarderPaniers(this.paniers);
        }
    }

    @Override
    public void ajouter(Panier p) {
        validerPanierPourPublication(p);
        if (p.getId() == null) {
            p.setId(genererProchainId());
        } else if (rechercher(p.getId()) != null) {
            throw new IllegalArgumentException("Un panier avec l'identifiant " + p.getId() + " existe deja.");
        }
        this.paniers.add(p);
        sauvegarder();
    }

    @Override
    public void modifier(Panier p) {
        if (p == null || p.getId() == null) {
            throw new IllegalArgumentException("Panier invalide pour modification.");
        }
        Panier existant = rechercher(p.getId());
        if (existant == null) {
            throw new IllegalArgumentException("Panier introuvable (id=" + p.getId() + ").");
        }
        if (!Panier.STATUT_DISPONIBLE.equals(existant.getStatut())) {
            throw new IllegalStateException("Un panier reserve, recupere ou expire ne peut pas etre modifie.");
        }
        validerPanierPourPublication(p);
        int index = this.paniers.indexOf(existant);
        this.paniers.set(index, p);
        sauvegarder();
    }

    @Override
    public void supprimer(Integer id) {
        Panier existant = rechercher(id);
        if (existant == null) {
            return;
        }
        if (!Panier.STATUT_DISPONIBLE.equals(existant.getStatut())) {
            throw new IllegalStateException("Un panier reserve, recupere ou expire ne peut pas etre supprime.");
        }
        this.paniers.remove(existant);
        sauvegarder();
    }

    @Override
    public Panier rechercher(Integer id) {
        if (id == null) {
            return null;
        }
        for (Panier p : this.paniers) {
            if (id.equals(p.getId())) {
                return p;
            }
        }
        return null;
    }

    @Override
    public ArrayList<Panier> lister() {
        return new ArrayList<>(this.paniers);
    }

    @Override
    public ArrayList<Panier> listerReservablesPar(Beneficiaire b) {
        mettreAJourExpirations();
        ArrayList<Panier> resultat = new ArrayList<>();
        if (b == null) {
            return resultat;
        }
        for (Panier p : this.paniers) {
            if (p.estReservablePar(b)) {
                resultat.add(p);
            }
        }
        return resultat;
    }

    @Override
    public ArrayList<Panier> listerParCommercant(Commercant c) {
        ArrayList<Panier> resultat = new ArrayList<>();
        if (c == null || c.getId() == null) {
            return resultat;
        }
        for (Panier p : this.paniers) {
            if (p.getCommercant() != null && c.getId().equals(p.getCommercant().getId())) {
                resultat.add(p);
            }
        }
        return resultat;
    }

    @Override
    public void mettreAJourExpirations() {
        boolean modifie = false;
        for (Panier p : this.paniers) {
            String ancienStatut = p.getStatut();
            p.verifierExpiration();
            if (ancienStatut != null && !ancienStatut.equals(p.getStatut())) {
                modifie = true;
            }
        }
        if (modifie) {
            sauvegarder();
        }
    }

    public ArrayList<Panier> getPaniers() { return paniers; }
    public void setPaniers(ArrayList<Panier> paniers) { this.paniers = paniers; }
    public ServiceCsv getServiceCsv() { return serviceCsv; }
}