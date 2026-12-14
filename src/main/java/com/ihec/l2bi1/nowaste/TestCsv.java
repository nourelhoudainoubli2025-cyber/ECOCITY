package com.ihec.l2bi1.nowaste;

import com.ihec.l2bi1.nowaste.control.ServiceCsv;
import com.ihec.l2bi1.nowaste.models.Association;
import com.ihec.l2bi1.nowaste.models.Client;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Exportable;
import com.ihec.l2bi1.nowaste.models.Panier;
import com.ihec.l2bi1.nowaste.models.PanierGratuit;
import com.ihec.l2bi1.nowaste.models.PanierReduit;
import com.ihec.l2bi1.nowaste.models.Produit;
import com.ihec.l2bi1.nowaste.models.Recycleur;
import com.ihec.l2bi1.nowaste.models.Reservation;
import com.ihec.l2bi1.nowaste.models.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/** Démonstration : sauvegarde, rechargement et export. Les fichiers restent dans data_demo/ pour être ouverts. */
public class TestCsv {

    public static void main(String[] args) {
        ServiceCsv service = new ServiceCsv("data_demo");
        LocalDateTime maintenant = LocalDateTime.now();

        // 1. on crée des objets
        Client ali = new Client(1, "ali", "1234");
        ali.setPoints(10);
        Commercant salma = new Commercant(2, "salma", "abcd", "Boulangerie Salma", "Tunis");
        Association entraide = new Association(3, "entraide", "pass");
        Recycleur eco = new Recycleur(4, "eco", "rec");

        ArrayList<User> users = new ArrayList<User>();
        users.add(ali);
        users.add(salma);
        users.add(entraide);
        users.add(eco);

        PanierReduit panier1 = new PanierReduit(1, salma, 10.0, maintenant.plusHours(5), maintenant, 0.5);
        panier1.ajouterProduit(new Produit("Pain", 2, 0.5, LocalDate.now().plusDays(3)));
        panier1.ajouterProduit(new Produit("Croissant", 3, 0.2, LocalDate.now().plusDays(3)));

        PanierGratuit panier2 = new PanierGratuit(2, salma, 6.0, maintenant.plusHours(6), maintenant);
        panier2.ajouterProduit(new Produit("Legumes", 1, 2.0, LocalDate.now().plusDays(3)));

        ArrayList<Panier> paniers = new ArrayList<Panier>();
        paniers.add(panier1);
        paniers.add(panier2);

        Reservation r1 = new Reservation(1, ali, panier1, maintenant, maintenant.plusHours(5), "AB12", 5.0);
        r1.setStatut(Reservation.STATUT_RECUPEREE);
        r1.setDateRetrait(maintenant);
        ArrayList<Reservation> reservations = new ArrayList<Reservation>();
        reservations.add(r1);

        // 2. on sauvegarde
        service.sauvegarderUtilisateurs(users);
        service.sauvegarderPaniers(paniers);
        service.sauvegarderReservations(reservations);

        // 3. on recharge dans l'ordre
        ArrayList<User> users2 = service.chargerUtilisateurs();
        ArrayList<Panier> paniers2 = service.chargerPaniers(users2);
        ArrayList<Reservation> reservations2 = service.chargerReservations(users2, paniers2);

        // 4. on vérifie
        System.out.println("Utilisateurs : " + users2.size() + " (attendu 4)");
        System.out.println("Paniers : " + paniers2.size() + " (attendu 2)");
        System.out.println("Réservations : " + reservations2.size() + " (attendu 1)");
        if (paniers2.size() > 0) {
            System.out.println("Commerçant du panier 1 : " + paniers2.get(0).getCommercant().getPseudo() + " (attendu salma)");
            System.out.println("Produits du panier 1 : " + paniers2.get(0).getProduits().size() + " (attendu 2)");
        }
        if (reservations2.size() > 0) {
            Reservation r = reservations2.get(0);
            System.out.println("Bénéficiaire : " + r.getBeneficiaire().getPseudo() + " (attendu ali)");
            System.out.println("Panier de la réservation : " + r.getPanier().getId() + " (attendu 1)");
            System.out.println("Code : " + r.getCodeRetrait() + " (attendu AB12)");
        }

        // 5. export du bilan (Reservation implémente Exportable)
        ArrayList<Exportable> lignes = new ArrayList<Exportable>();
        for (int i = 0; i < reservations2.size(); i++) {
            lignes.add(reservations2.get(i));
        }
        service.exporterBilan(lignes, "data_demo/bilan.csv");
        System.out.println("Bilan exporté dans data_demo/bilan.csv");
    }
}