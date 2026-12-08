# 4. Diagrammes de classes

## 4.1 Paniers et réservations

![diagramme-de-classes-p1.png](../diagrammes/diagramme-de-classes-p1.png)

### Classes

| Classe | Type | Rôle |
|---|---|---|
| StatutPanier | Énumération | États possibles d'un panier |
| StatutReservation | Énumération | États possibles d'une réservation |
| Panier | Abstraite | Panier d'invendus, base commune des 3 types de paniers |
| PanierGratuit | Concrète | Panier dont le prix est nul (redéfinit `calculerPrix()`) |
| PanierReduit | Concrète | Panier avec une remise sur le prix initial |
| PanierFlash | Concrète | Panier réduit avec une remise supplémentaire de 20 % pendant les 2 dernières heures avant l'heure limite |
| Produit | Concrète | Produit contenu dans un panier |
| Reservation | Concrète | Lien entre un bénéficiaire et un panier, avec les dates, le statut et le code de retrait |
| Exportable | Interface | Contrat de tout objet pouvant produire une ligne du fichier CSV d'export (Panier, Reservation) |
| Valorisable | Interface | Contrat de tout objet qui fournit son impact (kg sauvés, CO₂ évité) au tableau de bord (Panier, Reservation, Beneficiaire) |

### Attributs et méthodes

| Classe | Attributs | Méthodes |
|---|---|---|
| Panier | # id : Integer, # prixInitial : Double, # heureLimite : LocalDateTime, # datePublication : LocalDateTime, # statut : StatutPanier, # /poidsTotal : Double | + ajouterProduit(p : Produit) : void, + retirerProduit(p : Produit) : void, + calculerPrix() : Double *(abstraite)*, + estReservablePar(b : Beneficiaire) : Boolean, + verifierExpiration() : void, + calculerKgSauves() : Double, + calculerCO2Evite() : Double, + toCsv() : String |
| PanierGratuit | (aucun) | + calculerPrix() : Double, + estReservablePar(b : Beneficiaire) : Boolean |
| PanierReduit | # tauxRemise : Double | + calculerPrix() : Double |
| PanierFlash | - tauxRemiseSupp : Double, - fenetreHeures : Integer | + estEnPeriodeFlash() : Boolean, + calculerPrix() : Double |
| Produit | - nom : String, - quantite : Integer, - poidsKg : Double, - datePeremption : LocalDate | + estPerime() : Boolean, + calculerPoidsTotal() : Double |
| Reservation | - id : Integer, - dateReservation : LocalDateTime, - dateRetrait : LocalDateTime, - statut : StatutReservation, - codeRetrait : String, - prixPaye : Double | + confirmerRetrait(code : String) : Boolean, + annuler() : void, + calculerPointsGagnes() : Integer, + calculerKgSauves() : Double, + calculerCO2Evite() : Double, + toCsv() : String |
| StatutPanier | DISPONIBLE, RESERVE, RECUPERE, EXPIRE | (aucune) |
| StatutReservation | ACTIVE, RECUPEREE, ANNULEE | (aucune) |
| Exportable | (aucun) | + toCsv() : String |
| Valorisable | (aucun) | + calculerKgSauves() : Double, + calculerCO2Evite() : Double |

### Héritage et interfaces

- PanierGratuit et PanierReduit héritent de Panier ; PanierFlash hérite de PanierReduit (3 niveaux)
- Panier et Reservation implémentent Exportable et Valorisable

### Associations

| Association | Côté gauche | Nom | Côté droit | Type |
|---|---|---|---|---|
| Commerçant – Panier | 1 | publie | 0..* | association simple |
| Panier – Produit | 1 | contient | 1..* | composition (losange plein côté Panier) |
| Beneficiaire – Reservation | 1 | effectue | 0..* | association simple |
| Reservation – Panier | 0..* | concerne | 1 | association simple |

### Choix de conception

- `calculerPrix()` est abstraite : chaque type de panier a son calcul, et les paniers se manipulent dans une même liste (polymorphisme).
- `PanierGratuit` redéfinit `estReservablePar()` pour la priorité de 2 h des associations.
- Un panier garde l'historique de ses réservations, mais une seule peut être active.
- `prixPaye` fige le prix au moment de la réservation, car celui d'un panier flash change avec l'heure.
- Les attributs de `Panier` et `tauxRemise` sont protégés (#) pour être accessibles aux sous-classes.
- Les constructeurs, getters et setters ne sont pas représentés.

## 4.2 Utilisateurs

![Diagramme des utilisateurs et du package control](../diagrammes/diagramme-de-classes-p2.png)

Ce diagramme couvre les utilisateurs (4.2) et le package `control` (4.3).

### Classes

| Classe | Type | Rôle |
|---|---|---|
| User | Abstraite | Classe mère de tous les comptes : regroupe le pseudo (identifiant de connexion, unique) et le mot de passe |
| Beneficiaire | Abstraite | Classe mère des utilisateurs qui réservent (client, association, recycleur) |
| Association | Concrète | Bénéficiaire prioritaire sur les paniers gratuits |
| Recycleur | Concrète | Bénéficiaire qui collecte les paniers expirés (compost, biogaz) |
| Client | Concrète | Utilisateur qui consulte, réserve et récupère des paniers ; cumule en plus des points et des économies |
| Commerçant | Concrète | Utilisateur qui publie et gère ses propres paniers et confirme les retraits des clients |

### Attributs et méthodes

| Classe | Attributs | Méthodes |
|---|---|---|
| User | # id : Integer, # pseudo : String, # motDePasse : String | + verifierMotDePasse(saisie : String) : Boolean, + getRoleLibelle() : String *(abstraite)* |
| Beneficiaire | # absences : Integer, # kgSauves : Double, # co2Evite : Double, # nbPaniers : Integer | + ajouterAbsence() : void, + estSuspendu() : Boolean, + getMaxReservations() : Integer *(abstraite)*, + estPrioritaire() : Boolean, + peutReserverPayant() : Boolean, + collecteExpires() : Boolean, + recevoirImpact(kg : Double, co2 : Double, economie : Double, points : Integer) : void, + calculerKgSauves() : Double, + calculerCO2Evite() : Double |
| Client | - points : Integer, - economies : Double | + getRoleLibelle() : String, + getMaxReservations() : Integer, + recevoirImpact(kg : Double, co2 : Double, economie : Double, points : Integer) : void |
| Association | (aucun) | + getRoleLibelle() : String, + getMaxReservations() : Integer, + estPrioritaire() : Boolean, + peutReserverPayant() : Boolean |
| Recycleur | (aucun) | + getRoleLibelle() : String, + getMaxReservations() : Integer, + collecteExpires() : Boolean |
| Commerçant | - nomCommerce : String, - adresse : String | + getRoleLibelle() : String |

### Héritage et interfaces

- Beneficiaire et Commerçant héritent de User
- Client, Association et Recycleur héritent de Beneficiaire
- Beneficiaire implémente Valorisable

### Choix de conception

Les gestionnaires manipulent des `Beneficiaire` sans `instanceof` : les règles propres à chaque type sont des méthodes redéfinies (polymorphisme).

| Méthode | Client | Association | Recycleur |
|---|---|---|---|
| `peutReserverPayant()` | oui | non | non |
| `estPrioritaire()` | non | oui | non |
| `collecteExpires()` | non | non | oui |
| `recevoirImpact()` | impact + points + économies | impact seul | impact seul |

- Le recycleur ne réserve que les paniers expirés et l'association que les paniers gratuits.
- Un client peut avoir 3 réservations actives et une association 5 ; le recycleur n'a pas de limite, pour que rien ne soit perdu. À 3 absences, les nouvelles réservations sont suspendues.
- Les attributs de `User` et `Beneficiaire` sont protégés (#) pour être accessibles aux sous-classes.
- `getRoleLibelle()` et `getMaxReservations()` sont affichées car ce sont des méthodes polymorphes, et non des getters d'attributs.

## 4.3 Package control : gestionnaires et service CSV

### Classes

| Classe | Type | Rôle |
|---|---|---|
| IGestionPaniers | Interface | Contrat de gestion des paniers : CRUD, paniers réservables selon le bénéficiaire (BF8, BF13, BF16), paniers d'un commerçant (BF6), expiration |
| IGestionUtilisateurs | Interface | Contrat de gestion des comptes : CRUD, inscription (BF1), connexion (BF2) |
| IGestionReservations | Interface | Contrat de gestion des réservations : CRUD, réservation (BF9, BF14, BF16), annulation (BF10), confirmation du retrait (BF7), absences |
| GestionPaniers | Concrète | Gère la liste des paniers (publier, modifier, retirer, lister) |
| GestionUtilisateurs | Concrète | Gère la liste des utilisateurs : inscription, connexion par pseudo, unicité du pseudo |
| GestionReservations | Concrète | Gère la liste des réservations : réservation avec la limite propre à chaque bénéficiaire, annulation (BF10), confirmation du retrait, absences |
| ServiceCsv | Concrète | Lit et écrit les fichiers CSV de données et écrit le fichier d'export du bilan (BF12) |

### Attributs et méthodes

Les méthodes de chaque gestionnaire sont listées une seule fois, dans son interface.

| Classe | Attributs | Méthodes |
|---|---|---|
| IGestionPaniers | (aucun) | + ajouter(p : Panier) : void, + modifier(p : Panier) : void, + supprimer(id : Integer) : void, + rechercher(id : Integer) : Panier, + lister() : ArrayList<Panier>, + listerReservablesPar(b : Beneficiaire) : ArrayList<Panier>, + listerParCommercant(c : Commerçant) : ArrayList<Panier>, + mettreAJourExpirations() : void |
| IGestionUtilisateurs | (aucun) | + ajouter(u : User) : void, + modifier(u : User) : void, + supprimer(id : Integer) : void, + rechercher(id : Integer) : User, + lister() : ArrayList<User>, + seConnecter(pseudo : String, motDePasse : String) : User, + pseudoExiste(pseudo : String) : Boolean |
| IGestionReservations | (aucun) | + ajouter(r : Reservation) : void, + modifier(r : Reservation) : void, + supprimer(id : Integer) : void, + rechercher(id : Integer) : Reservation, + lister() : ArrayList<Reservation>, + reserver(b : Beneficiaire, p : Panier) : Reservation, + annulerReservation(r : Reservation) : void, + confirmerRetrait(r : Reservation, code : String) : Boolean, + traiterAbsences() : void, + listerParBeneficiaire(b : Beneficiaire) : ArrayList<Reservation>, + listerParPanier(p : Panier) : ArrayList<Reservation>, + compterActives(b : Beneficiaire) : Integer |
| GestionPaniers | - paniers : ArrayList<Panier> | celles de IGestionPaniers |
| GestionUtilisateurs | - utilisateurs : ArrayList<User> | celles de IGestionUtilisateurs |
| GestionReservations | - reservations : ArrayList<Reservation> | celles de IGestionReservations |
| ServiceCsv | - dossierDonnees : String, - {static} EN_TETE_EXPORT : String | + chargerUtilisateurs() : ArrayList<User>, + sauvegarderUtilisateurs(liste : ArrayList<User>) : void, + chargerPaniers(utilisateurs : ArrayList<User>) : ArrayList<Panier>, + sauvegarderPaniers(liste : ArrayList<Panier>) : void, + chargerReservations(utilisateurs : ArrayList<User>, paniers : ArrayList<Panier>) : ArrayList<Reservation>, + sauvegarderReservations(liste : ArrayList<Reservation>) : void, + exporterBilan(lignes : ArrayList<Exportable>, chemin : String) : void |

### Associations

| Association | Côté gauche | Nom | Côté droit | Type |
|---|---|---|---|---|
| GestionReservations – GestionPaniers | 1 | utilise | 1 | association simple |
| GestionReservations – GestionUtilisateurs | 1 | utilise | 1 | association simple |
| GestionPaniers – ServiceCsv | 1 | utilise | 1 | association simple |
| GestionUtilisateurs – ServiceCsv | 1 | utilise | 1 | association simple |
GestionUtilisateurs – User | 1 | gère | 0..* | association simple
| GestionReservations – ServiceCsv | 1 | utilise | 1 | association simple |

Chaque gestionnaire implémente son interface et conserve ses objets (0..*) dans une `ArrayList`, présentée comme attribut. `ServiceCsv` dépend de `Exportable` : `exporterBilan` reçoit une `ArrayList<Exportable>`.

### Choix de conception

- Architecture MVC avec trois packages : `models`, `view`, `control`.
- `reserver` vérifie la suspension, le droit de réserver le panier et la limite de réservations actives.
- Les points et l'impact sont attribués seulement après un code de retrait correct.
- Une réservation annulée passe au statut `ANNULEE` et reste dans l'historique.
- Le recycleur ne paie rien (`prixPaye` = 0). Comme il réserve après l'heure limite, il dispose de 24 h pour collecter.
- `traiterAbsences` annule une réservation non retirée à temps et ajoute une absence ; un panier non collecté par un recycleur redevient disponible pour les autres recycleurs.
- Un panier réservé ne peut être ni modifié ni supprimé.
- Le bilan exporté contient une ligne par réservation récupérée, avec l'en-tête `Date;Commerce;Type;Poids;Prix;Economie;CO2;Points`.
- Les données sont sauvegardées après chaque modification ; un fichier absent ou illisible ne fait pas planter l'application.
- Par convention de nommage Java (caractères ASCII), la classe Commerçant est implémentée sous le nom Commercant dans le code source (de même que Beneficiaire et les valeurs des énumérations sont sans accents).