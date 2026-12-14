package com.ihec.l2bi1.nowaste.control;

import com.ihec.l2bi1.nowaste.exceptions.ReservationRefuseeException;
import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.Reservation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Random;

public class GestionReservations implements IGestionReservations {
    //Delai en heures dont dispose un recycleur pour collecter un panier expire
    private static final int DELAI_RECYCLEUR_H = 24;

    private ArrayList<Reservation> reservations;
    private IGestionPaniers gestionPaniers;
    private IGestionUtilisateurs gestionUtilisateurs;
    private ServiceCsv serviceCsv;
    private final Random random = new Random();

    public GestionReservations(IGestionPaniers gestionPaniers, IGestionUtilisateurs gestionUtilisateurs,
                               ServiceCsv serviceCsv) {
        this.gestionPaniers = gestionPaniers;
        this.gestionUtilisateurs = gestionUtilisateurs;
        this.serviceCsv = serviceCsv;
        this.reservations = new ArrayList<>();
    }
    //Utilitaires privé
    private Integer genererProchainId() {
        int maxId = 0;
        for (Reservation r : this.reservations) {
            if (r.getId() != null && r.getId() > maxId) {
                maxId = r.getId();
            }
        }
        return maxId + 1;
    }
    private String genererCodeRetrait() {
        return String.format("%04d", this.random.nextInt(10000));
    }
    // Sauvegarde les paniers, reservations et utilisateurs (impact ett absences) dans les CSV
    private void sauvegarderTout() {
        if (this.serviceCsv == null) {
            return;
        }
        if (this.gestionPaniers != null) {
            this.serviceCsv.sauvegarderPaniers(this.gestionPaniers.lister());
        }
        this.serviceCsv.sauvegarderReservations(this.reservations);
        if (this.gestionUtilisateurs != null) {
            this.serviceCsv.sauvegarderUtilisateurs(this.gestionUtilisateurs.lister());
        }
    }
    //CRUD
    @Override
    public void ajouter(Reservation r) {
        // TODO (Nour)
        if (r == null) {
            throw new IllegalArgumentException("La reservation ne peut pas etre null.");
        }
        if (r.getId() == null) {
            r.setId(genererProchainId());
        } else if (rechercher(r.getId()) != null) {
            throw new IllegalArgumentException("Une reservation avec l'identifiant " + r.getId() + " existe deja.");
        }
        this.reservations.add(r);
        sauvegarderTout();
    }

    @Override
    public void modifier(Reservation r) {
        // TODO (Nour)
        if (r == null || r.getId() == null) {
            throw new IllegalArgumentException("Reservation invalide pour modification.");
        }
        Reservation existante = rechercher(r.getId());
        if (existante == null) {
            throw new IllegalArgumentException("Reservation introuvable (id=" + r.getId() + ").");
        }
        this.reservations.set(this.reservations.indexOf(existante), r);
        sauvegarderTout();
    }

    @Override
    public void supprimer(Integer id) {
        // TODO (Nour)
        Reservation existante = rechercher(id);
        if (existante != null) {
            this.reservations.remove(existante);
            sauvegarderTout();
        }
    }

    @Override
    public Reservation rechercher(Integer id) {
        // TODO (Nour)
        if (id == null) {
            return null;
        }
        for (Reservation r : this.reservations) {
            if (id.equals(r.getId())) {
                return r;
            }
        }
        return null;    }

    @Override
    public ArrayList<Reservation> lister() {
        // TODO (Nour)
        return new ArrayList<>(this.reservations);
    }
    //Reservation
    @Override
    public Reservation reserver(Beneficiaire b, Panier p) throws ReservationRefuseeException {
        // TODO (Nour)
        if (b == null || p == null) {
            throw new ReservationRefuseeException("Beneficiaire ou panier invalide.");
        }
        p.verifierExpiration();

        if (b.estSuspendu()) {
            throw new ReservationRefuseeException(
                    "Votre compte est suspendu jusqu'au " + b.getDateFinSuspension().toLocalDate() + ".");
        }
        if (!p.estReservablePar(b)) {
            throw new ReservationRefuseeException(
                    "Ce panier n'est pas reservable par votre profil (statut, heure limite ou priorite).");
        }
        if (compterActives(b) >= b.getMaxReservations()) {
            throw new ReservationRefuseeException(
                    "Limite de reservations actives atteinte (" + b.getMaxReservations() + ").");
        }

        LocalDateTime maintenant = LocalDateTime.now();
        boolean collecte = b.collecteExpires();
        LocalDateTime dateLimite = collecte ? maintenant.plusHours(DELAI_RECYCLEUR_H) : p.getHeureLimite();
        Double prixPaye = collecte ? 0.0 : p.calculerPrix();

        Reservation r = new Reservation(genererProchainId(), b, p, maintenant, dateLimite,
                genererCodeRetrait(), prixPaye);
        p.setStatut(Panier.STATUT_RESERVE);
        this.reservations.add(r);
        sauvegarderTout();
        return r;    }
    //annulation
    @Override
    public void annulerReservation(Reservation r) {
        // TODO (Nour)
        if (r == null || !Reservation.STATUT_ACTIVE.equals(r.getStatut())) {
            return;
        }
        r.annuler();
        Panier p = r.getPanier();
        if (p != null) {
            boolean avantHeureLimite = p.getHeureLimite() == null
                    || LocalDateTime.now().isBefore(p.getHeureLimite());
            p.setStatut(avantHeureLimite ? Panier.STATUT_DISPONIBLE : Panier.STATUT_EXPIRE);
        }
        sauvegarderTout();
    }

    @Override
    public Boolean confirmerRetrait(Reservation r, String code, Commercant c) {
        // TODO (nour)
        if (r == null || c == null || r.getPanier() == null) {
            return false;
        }
        traiterAbsences(); // une reservation en retard ne peut plus etre retiree
        Panier p = r.getPanier();
        if (p.getCommercant() == null || !c.getId().equals(p.getCommercant().getId())) {
            return false; // un commercant ne gere que ses propres paniers
        }
        if (!r.confirmerRetrait(code)) {
            return false; // code incorrect ou reservation non active
        }
        p.setStatut(Panier.STATUT_RECUPERE);
        r.getBeneficiaire().recevoirImpact(r.calculerKgSauves(), r.calculerCO2Evite(),
                r.calculerEconomie(), r.calculerPointsGagnes());
        if (this.gestionPaniers != null) {
            this.gestionPaniers.mettreAJourExpirations();
        }
        traiterAbsences();
        sauvegarderTout();
        return true;    }

    @Override
    public void traiterAbsences() {
        // TODO (Nour)
        LocalDateTime maintenant = LocalDateTime.now();
        boolean modifie = false;
        for (Reservation r : this.reservations) {
            if (Reservation.STATUT_ACTIVE.equals(r.getStatut())
                    && r.getDateLimiteRetrait() != null
                    && maintenant.isAfter(r.getDateLimiteRetrait())) {
                r.setStatut(Reservation.STATUT_ABSENTE);
                if (r.getBeneficiaire() != null) {
                    r.getBeneficiaire().ajouterAbsence();
                }
                if (r.getPanier() != null) {
                    r.getPanier().setStatut(Panier.STATUT_EXPIRE);
                }
                modifie = true;
            }
        }
        if (modifie) {
            sauvegarderTout();
        }
    }

    @Override
    public ArrayList<Reservation> listerParBeneficiaire(Beneficiaire b) {
        // TODO (Nour)
        ArrayList<Reservation> resultat = new ArrayList<>();
        if (b == null || b.getId() == null) {
            return resultat;
        }
        for (Reservation r : this.reservations) {
            if (r.getBeneficiaire() != null && b.getId().equals(r.getBeneficiaire().getId())) {
                resultat.add(r);
            }
        }
        return resultat;    }

    @Override
    public ArrayList<Reservation> listerParPanier(Panier p) {
        // TODO (Nour)
        ArrayList<Reservation> resultat = new ArrayList<>();
        if (p == null || p.getId() == null) {
            return resultat;
        }
        for (Reservation r : this.reservations) {
            if (r.getPanier() != null && p.getId().equals(r.getPanier().getId())) {
                resultat.add(r);
            }
        }
        return resultat;    }

    @Override
    public Integer compterActives(Beneficiaire b) {
        // TODO (Nour)
        int total = 0;
        for (Reservation r : listerParBeneficiaire(b)) {
            if (Reservation.STATUT_ACTIVE.equals(r.getStatut())) {
                total++;
            }
        }
        return total;
    }

    public ArrayList<Reservation> getReservations() { return reservations; }
    public void setReservations(ArrayList<Reservation> reservations) { this.reservations = reservations; }
}
