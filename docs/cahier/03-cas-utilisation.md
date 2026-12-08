# 3. Diagramme de cas d'utilisation

![DCU.png](../diagrammes/DCU.png)

## 1. Acteurs

| Acteur | Type | Rôle |
|---|---|---|
| **Utilisateur** | Principal (`<<abstract>>`) | Acteur général abstrait regroupant Bénéficiaire et Commerçant. |
| **Bénéficiaire** | Principal (`<<abstract>>`, hérite d'Utilisateur) | Acteur abstrait regroupant Client, Association et Recycleur. |
| **Client** | Principal (hérite de Bénéficiaire) | Consulte, réserve des paniers et suit son impact. |
| **Association** | Principal (hérite de Bénéficiaire) | Consulte, réserve des paniers et suit son impact. |
| **Recycleur** | Principal (hérite de Bénéficiaire) | Effectue les mêmes actions qu'un bénéficiaire et peut réserver des paniers expirés. |
| **Commerçant** | Principal (hérite d'Utilisateur) | Publie et gère ses paniers, et confirme les retraits par code. |

---

## 2. Cas d'utilisation

| Cas d'utilisation | Package | Acteur(s) | Relation |
|---|---|---|---|
| **S'inscrire** | Compte | Utilisateur (Bénéficiaire, Commerçant) | — |
| **Se connecter** | Compte | Utilisateur (Bénéficiaire, Commerçant) | — |
| **Réserver un panier** | Réservation et impact | Bénéficiaire | `<<include>>` Vérifier l'éligibilité, la suspension et la limite |
| **Réserver un panier expiré** | Réservation et impact | Recycleur | Spécialisation (`<<generalization>>`) de *Réserver un panier* |
| **Consulter les paniers réservables** | Réservation et impact | Bénéficiaire | — |
| **Annuler une réservation** | Réservation et impact | Bénéficiaire | — |
| **Consulter son impact** | Réservation et impact | Bénéficiaire | — |
| **Exporter son bilan** | Réservation et impact | Bénéficiaire | — |
| **Publier un panier** | Gestion des paniers | Commerçant | `<<include>>` Vérifier les produits |
| **Modifier un panier** | Gestion des paniers | Commerçant | — |
| **Retirer un panier** | Gestion des paniers | Commerçant | — |
| **Consulter ses paniers et réservations** | Gestion des paniers | Commerçant | — |
| **Confirmer le retrait par code** | Gestion des paniers | Commerçant | `<<include>>` Mettre à jour l'impact |

*Remarque : Précondition : être connecté, pour tous les cas d'utilisation sauf S'inscrire et Se connecter.*

---

## 3. Scénario nominal : Réserver un panier

- **Pré-condition :** Le bénéficiaire (Client, Association ou Recycleur) est connecté.
- **Post-condition :** Le panier est réservé au nom du bénéficiaire.

1. Le bénéficiaire demande la liste des paniers réservables.
2. Le système affiche la liste des paniers disponibles.
3. Le bénéficiaire sélectionne un panier et valide la réservation.
4. Le système inclut le traitement *« Vérifier l'éligibilité, la suspension et la limite »* pour s'assurer que le compte n'est pas suspendu, qu'il est éligible et que la limite de réservations n'est pas atteinte.
5. Le système passe le panier au statut réservé et confirme la réservation au bénéficiaire.

- **Alternatives :**
  - *4a.* Utilisateur suspendu ou non éligible : affichage d'un message d'erreur et annulation du processus.
  - *4b.* Limite de réservations atteinte : affichage d'un message d'erreur et retour à la liste.
  - *Spécialisation (Recycleur) :* Le Recycleur peut exécuter la variante *« Réserver un panier expiré »* pour cibler spécifiquement les paniers dont l'heure limite est dépassée.