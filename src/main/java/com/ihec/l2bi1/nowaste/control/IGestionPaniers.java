package com.ihec.l2bi1.nowaste.control;

import com.ihec.l2bi1.nowaste.models.Beneficiaire;
import com.ihec.l2bi1.nowaste.models.Commercant;
import com.ihec.l2bi1.nowaste.models.Panier;

import java.util.ArrayList;

public interface IGestionPaniers {

    void ajouter(Panier p);

    void modifier(Panier p);

    void supprimer(Integer id);

    Panier rechercher(Integer id);

    ArrayList<Panier> lister();

    ArrayList<Panier> listerReservablesPar(Beneficiaire b);

    ArrayList<Panier> listerParCommercant(Commercant c);

    void mettreAJourExpirations();
}
