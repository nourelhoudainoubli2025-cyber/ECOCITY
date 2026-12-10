package com.ihec.l2bi1.nowaste.control;

import com.ihec.l2bi1.nowaste.models.User;

import java.util.ArrayList;

public interface IGestionUtilisateurs {

    void ajouter(User u);

    void modifier(User u);

    void supprimer(Integer id);

    User rechercher(Integer id);

    ArrayList<User> lister();

    User seConnecter(String pseudo, String motDePasse);

    Boolean pseudoExiste(String pseudo);
}
