# 3. Diagramme de cas d'utilisation

![Diagramme de cas d'utilisation.drawio .png](../diagrammes/Diagramme de cas d'utilisation.drawio.png)


##  Acteurs

| Acteur | Type | Rôle |
|---|---|---|
| Client | Principal | Consulte, réserve et récupère des paniers |
| Commerçant | Principal | Publie et gère des paniers, confirme les retraits |
| Système des fichiers du pc | Secondaire | Reçoit le fichier bilan |

##  Cas d'utilisation

| Cas d'utilisation | Acteur(s) | Relation |
|---|---|---|
| S'inscrire | Client, Commerçant | — |
| Se connecter | Client, Commerçant | Précondition aux autres actions (hors inscription et consultation) |
| Consulter les paniers disponibles | Client | — |
| Réserver un panier | Client | `<<include>>` Vérifier la disponibilité et les règles |
| Annuler une réservation | Client | — |
| Consulter mon impact | Client | — |
| Exploiter le bilan | Client, Système des fichiers du pc | — |
| Publier un panier | Commerçant | `<<include>>` Vérifier les produits |
| Modifier un panier | Commerçant | — |
| Retirer un panier | Commerçant | — |
| Consulter mes paniers et réservations | Commerçant | — |
| Confirmer le retrait d'un panier | Commerçant | `<<include>>` Attribuer les points au client |

*Remarque : Se connecter est une précondition pour tout les cas d'utilisation , sauf S'inscrire et Consulter les paniers disponibles . La sauvegarde automatique des fichiers CSV n'est pas un cas d'utilisation.*

## Scénario nominal : Réserver un panier

- **Pré-condition :** le client est connecté.
- **Post-condition :** le panier est réservé au nom du client.
1. Le client demande la liste des paniers disponibles.
2. Le système affiche les paniers (commerce, type, prix, heure limite de retrait).
3. Le client sélectionne un panier.
4. Le système vérifie que le panier est disponible, que l'heure limite n'est pas dépassée et que le client a moins de 3 réservations actives.
5. Le système passe le panier au statut « réservé » et confirme la réservation.
- **Alternatives :**
    - *4a.* Panier déjà réservé ou expiré : affichage d'un message d'erreur et retour à la liste.
    - *4b.* Limite de 3 réservations actives atteinte : affichage d'un message d'erreur et retour au tableau de bord.