# 3. Diagramme de cas d'utilisation

![DiagrammeDeCas Dutilisation.drawio.png](../diagrammes/DiagrammeDeCas Dutilisation.drawio.png)

## 1. Acteurs

| Acteur | Type | Rôle |
|---|---|---|
| **Bénéficiaire** | Principal (`<<abstract>>`) | Acteur abstrait regroupant Client, Association et Recycleur |
| **Client** | Principal (hérite de Bénéficiaire) | Consulte, réserve et récupère des paniers |
| **Association** | Principal (hérite de Bénéficiaire) | Bénéficie des paniers et services du système |
| **Recycleur** | Principal (hérite de Bénéficiaire) | Collecte les paniers expirés pour recyclage/revalorisation |
| **Commerçant** | Principal | Publie et gère des paniers, confirme les retraits |
| **Système des fichiers du pc** | Secondaire (`<<actor>>`) | Reçoit le fichier bilan |

---

## 2. Cas d'utilisation

| Cas d'utilisation | Acteur(s) | Relation |
|---|---|---|
| **S'inscrire** | Bénéficiaire (Client, Association, Recycleur), Commerçant | — |
| **Se connecter** | Bénéficiaire (Client, Association, Recycleur), Commerçant | Précondition aux autres actions (hors inscription et consultation) |
| **Consulter les paniers disponibles** | Bénéficiaire (Client, Association, Recycleur) | — |
| **Réserver un panier** | Bénéficiaire (Client, Association, Recycleur) | `<<include>>` Vérifier la disponibilité et les règles |
| **Annuler une réservation** | Bénéficiaire (Client, Association, Recycleur) | — |
| **Consulter mon impact** | Bénéficiaire (Client, Association, Recycleur) | — |
| **Exploiter le bilan** | Bénéficiaire (Client, Association, Recycleur), Système des fichiers du pc | — |
| **Collecter un panier expiré** | Recycleur | — |
| **Publier un panier** | Commerçant | `<<include>>` Vérifier les produits |
| **Modifier un panier** | Commerçant | — |
| **Retirer un panier** | Commerçant | — |
| **Consulter mes paniers et réservations** | Commerçant | — |
| **Confirmer le retrait d'un panier** | Commerçant | `<<include>>` Attribuer les points au client |

*Remarque : Se connecter est une précondition pour tous les cas d'utilisation, sauf S'inscrire et Consulter les paniers disponibles. La sauvegarde automatique des fichiers CSV n'est pas un cas d'utilisation.*

---

## 3. Scénario nominal : Réserver un panier

- **Pré-condition :** Le bénéficiaire (Client, Association ou Recycleur) est connecté.
- **Post-condition :** Le panier est réservé au nom du bénéficiaire.

1. Le bénéficiaire demande la liste des paniers disponibles.
2. Le système affiche les paniers (commerce, type, prix, heure limite de retrait).
3. Le bénéficiaire sélectionne un panier.
4. Le système inclut le traitement *« Vérifier la disponibilité et les règles »* pour s'assurer que le panier est disponible, que l'heure limite n'est pas dépassée et que le bénéficiaire n'a pas atteint sa limite de réservations actives.
5. Le système passes le panier au statut « réservé » et confirme la réservation au bénéficiaire.

- **Alternatives :**
  - *4a.* Panier déjà réservé ou expiré : affichage d'un message d'erreur et retour à la liste.
  - *4b.* Limite de réservations actives atteinte : affichage d'un message d'erreur et retour au tableau de bord.