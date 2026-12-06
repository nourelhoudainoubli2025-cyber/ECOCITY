# Diagramme de séquence et package view

## Diagramme de séquence système : Réserver un panier

![Diagramme de séquence système : Réserver un panier](../diagrammes/sequence-reserver.png)

Ce diagramme décrit, du point de vue de l'acteur **Client**, l'échange avec le **Système** lors de la réservation d'un panier. Il correspond au scénario de la section 3.3 du cahier.

**Déroulement nominal**

1. Le client demande la liste des paniers disponibles (`demanderPaniersDisponibles()`).
2. Le système renvoie la liste, avec pour chaque panier le commerce, le type, le prix et l'heure limite de retrait.
3. Le client choisit un panier (`choisirPanier(idPanier)`).
4. Le système vérifie que le panier est disponible, que l'heure limite n'est pas dépassée et que le client n'a pas atteint sa limite de 3 réservations actives.
5. Si tout est valide, le système passe le panier au statut *réservé* et envoie la confirmation au client.

**Cas alternatifs (fragment `alt`)**

- **4a – Panier déjà réservé ou expiré :** le système affiche un message d'erreur et ramène le client à la liste des paniers.
- **4b – Limite de réservations atteinte :** le système affiche un message d'erreur et ramène le client à son tableau de bord.

**Pré-condition :** le client est connecté. **Post-condition (cas nominal) :** le panier est réservé au client.

---

## Diagramme de classes du package view

![Diagramme de classes du package view](../diagrammes/classes-view.png)

Le package `view` regroupe les **4 écrans JavaFX** de l'application. Chaque écran s'appuie sur les classes du package `control` (représentées en pointillés, avec leur nom seul, car elles sont détaillées dans le diagramme de classes du package control). Les écrans n'implémentent aucune règle de gestion : ils transmettent les actions de l'utilisateur aux gestionnaires, conformément à l'architecture MVC.

| Écran | Rôle | Classes de `control` utilisées |
|---|---|---|
| `EcranConnexion` | Permet à un utilisateur de s'inscrire (pseudo, mot de passe, rôle) ou de se connecter, puis ouvre l'espace correspondant à son rôle. | `GestionUtilisateurs` |
| `EcranClient` | Espace du client : consulter les paniers disponibles, réserver un panier, annuler une réservation. | `GestionPaniers`, `GestionReservations` |
| `EcranCommerçant` | Espace du commerçant : publier, modifier et retirer ses paniers, et confirmer le retrait d'un panier par un client. | `GestionPaniers`, `GestionReservations` |
| `EcranTableauDeBord` | Tableau de bord d'impact du client (kg sauvés, CO₂ évité, économies, points) et export du bilan au format CSV. | `ServiceCsv` |

*Remarque : les constructeurs, getters et setters ne sont pas représentés sur le diagramme.*
