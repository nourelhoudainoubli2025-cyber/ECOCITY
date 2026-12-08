
# Diagramme de séquence et package view

## Diagramme de séquence : Réserver un panier

![Diagramme de séquence : Réserver un panier](../diagrammes/sequence-reserver.png)

Ce diagramme décrit le scénario de réservation d'un panier par un **Bénéficiaire** (Client, Association ou Recycler) depuis son espace bénéficiaire. La vue transmet la demande à `GestionReservations`, qui vérifie les règles de réservation et coordonne les mises à jour nécessaires.

### Déroulement

1. Le bénéficiaire demande à consulter les paniers.
2. `VueEspaceBeneficiaire` demande à `GestionPaniers` de mettre à jour les expirations.
3. La vue demande à `GestionReservations` de traiter les absences.
4. La vue demande à `GestionPaniers` la liste des paniers réservables par le bénéficiaire (`listerReservablesPar(b)`).
5. `GestionPaniers` retourne la liste.
6. La vue affiche les paniers au bénéficiaire.
7. Le bénéficiaire choisit le panier `p`.
8. La vue transmet la demande à `GestionReservations` avec `reserver(b, p)`.

### Vérification des règles de réservation

`GestionReservations` effectue les vérifications suivantes :

- Appelle `b.estSuspendu()` pour vérifier si le bénéficiaire est suspendu.
- Appelle `p.estReservablePar(b)` pour vérifier si le panier est réservable par ce bénéficiaire.
- Appelle `compterActives(b)` pour compter ses réservations actives.
- Récupère `b.getMaxReservations()` pour connaître sa limite autorisée.

Le fragment `alt` représente deux issues possibles :

- **Réservation refusée :** si le bénéficiaire est suspendu, si le panier n'est pas réservable ou si la limite de réservations actives est atteinte, `GestionReservations` renvoie une `ReservationRefuseeException(motif)` et la vue affiche le motif.
- **Réservation acceptée :** `GestionReservations` appelle `b.collecteExpires()`, qui renvoie le booléen `collecte`. Elle crée ensuite `r : Reservation` avec le statut `ACTIVE`, le code à 4 chiffres, `dateLimiteRetrait` et `prixPaye`, puis passe le panier au statut `RESERVE`.

### Persistance et confirmation

Après la création de la réservation, `GestionReservations` récupère la liste des paniers auprès de `GestionPaniers`, puis déclenche elle-même les deux sauvegardes vers `ServiceCsv` :

- `sauvegarderPaniers(paniers)`
- `sauvegarderReservations(reservations)`

Enfin, la réservation `r` est retournée à la vue, qui affiche au bénéficiaire le code de retrait.

---

## Diagramme de classes du package `view`

![Diagramme de classes du package view](../diagrammes/classes-view.jpg)

Le package `view` regroupe les écrans JavaFX de l'application. Les classes de vue présentent les informations et transmettent les actions de l'utilisateur aux interfaces de gestion du package `control`. Les règles métier restent prises en charge par les gestionnaires, conformément à l'architecture MVC.

### Classes de vue et responsabilités

| Classe | Responsabilités et principales méthodes |
|---|---|
| `VueConnexionInscription` | Afficher les écrans de connexion et d'inscription (`afficherConnexion()`, `afficherInscription()`), transmettre les demandes (`connecter()`, `inscrire()`) et afficher les erreurs (`afficherErreur(message)`). |
| `VueEspaceBeneficiaire` | Afficher les paniers (`afficherPaniers(liste)`), demander une réservation (`reserver(p)`), annuler une réservation (`annulerReservation(r)`), ouvrir le tableau d'impact (`ouvrirImpact()`) et afficher un message (`afficherMessage(message)`). |
| `VueEspaceCommercant` | Afficher et gérer les paniers du commerçant (`afficherMesPaniers()`, `publierPanier()`, `modifierPanier(p)`, `retirerPanier(p)`), afficher les réservations d'un panier (`afficherReservations(p)`) et confirmer un retrait (`confirmerRetrait(r, code)`). |
| `VueTableauBordImpact` | Afficher les indicateurs d'impact d'un bénéficiaire (`afficherImpact(b)`) et exporter son bilan (`exporterBilan(chemin)`). |

### Dépendances vers le package `control`

Les dépendances en pointillés du diagramme représentent les utilisations des interfaces de contrôle :

- `VueConnexionInscription` utilise `IGestionUtilisateurs` pour les opérations de connexion et d'inscription.
- `VueEspaceBeneficiaire` utilise `IGestionPaniers` pour consulter les paniers et `IGestionReservations` pour réserver ou annuler une réservation. Elle ouvre également `VueTableauBordImpact`.
- `VueEspaceCommercant` utilise `IGestionPaniers` pour gérer ses paniers et `IGestionReservations` pour consulter les réservations et confirmer les retraits.
- `VueTableauBordImpact` s'appuie sur les services de contrôle et `ServiceCsv` pour récupérer les indicateurs et exporter le bilan.

Les classes de contrôle sont représentées par leurs interfaces dans le diagramme ; leur fonctionnement détaillé est présenté dans le diagramme du package `control`.

*Remarque : les constructeurs, getters et setters ne sont pas représentés sur le diagramme.*
