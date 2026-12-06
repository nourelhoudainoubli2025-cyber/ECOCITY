# Diagramme de classes : paniers

![Diagramme-de-classes.png](../diagrammes/Diagramme-de-classes.png)

## Classes du diagramme

| Classe | Type | Rôle |
|---|---|---|
| User | Abstraite | Classe mère de tous les comptes : regroupe le pseudo (identifiant de connexion, unique) et le mot de passe |
| Client | Concrète | Utilisateur qui consulte, réserve et récupère des paniers ; cumule ses points et son impact (kg sauvés, CO₂ évité, économies) |
| Commerçant | Concrète | Utilisateur qui publie et gère ses propres paniers et confirme les retraits des clients |
| Panier | Abstraite | Panier d'invendus, base commune des 3 types de paniers |
| PanierGratuit | Concrète | Panier dont le prix est nul (redéfinit `calculerPrix()`) |
| PanierReduit | Concrète | Panier avec une remise sur le prix initial |
| PanierFlash | Concrète | Panier réduit avec une remise supplémentaire dans les dernières heures avant l'heure limite |
| Produit | Concrète | Produit contenu dans un panier |
| Reservation | Concrète | Lien entre un client et un panier, avec la date de réservation et de retrait |
| Exportable | Interface | Contrat de tout objet pouvant produire une ligne du fichier CSV d'export (Panier, Reservation, Client) |
| Valorisable | Interface | Contrat de tout objet qui fournit son impact (kg sauvés, CO₂ évité) au tableau de bord (Panier, Reservation, Client) |

## Attributs et méthodes

| Classe | Attributs | Méthodes |
|---|---|---|
| User | # id : Integer, # pseudo : String, # motDePasse : String | + verifierMotDePasse(saisie : String) : Boolean, + getRoleLibelle() : String *(abstraite)* |
| Client | - points : Integer, - kgSauves : Double, - co2Evite : Double, - economies : Double | + ajouterPoints(nb : Integer) : void, + ajouterImpact(kg : Double, co2 : Double, economie : Double) : void, + getRoleLibelle() : String, + calculerKgSauves() : Double, + calculerCO2Evite() : Double, + toCsv() : String |
| Commerçant | - nomCommerce : String, - adresse : String | + getRoleLibelle() : String |
| Panier | # id : Integer, # prixInitial : Double, # heureLimite : Date, # statut : String, # /poidsTotal : Double | + ajouterProduit(p : Produit) : void, + retirerProduit(p : Produit) : void, + calculerPrix() : Double *(abstraite)*, + estReservable() : Boolean, + verifierExpiration() : void, + calculerKgSauves() : Double, + calculerCO2Evite() : Double, + toCsv() : String |
| PanierGratuit | (aucun) | + calculerPrix() : Double |
| PanierReduit | # tauxRemise : Double | + calculerPrix() : Double |
| PanierFlash | - tauxRemiseSupp : Double, - fenetreHeures : Integer | + estEnPeriodeFlash() : Boolean, + calculerPrix() : Double |
| Produit | - nom : String, - quantite : Integer, - poidsKg : Double, - datePeremption : Date | + estPerime() : Boolean, + calculerPoidsTotal() : Double |
| Reservation | - id : Integer, - dateReservation : Date, - dateRetrait : Date | + confirmerRetrait() : void, + annuler() : void, + calculerPointsGagnes() : Integer, + calculerKgSauves() : Double, + calculerCO2Evite() : Double, + toCsv() : String |
| Exportable | (aucun) | + toCsv() : String |
| Valorisable | (aucun) | + calculerKgSauves() : Double, + calculerCO2Evite() : Double |

## Héritage

- Client → User *(à compléter par M5)*
- Commerçant → User *(à compléter par M5)*
- PanierGratuit → Panier
- PanierReduit → Panier
- PanierFlash → PanierReduit (3 niveaux : Panier, PanierReduit, PanierFlash)

## Implémentation des interfaces

- Panier implémente Exportable et Valorisable
- Reservation implémente Exportable et Valorisable

## Associations

| Association | Côté gauche | Nom | Côté droit | Type |
|---|---|---|---|---|
| Commerçant – Panier | 1 | publie | 0..* | association simple |
| Panier – Produit | 1 | contient | 1..* | composition (losange plein côté Panier) |
| Client – Reservation | 1 | effectue | 0..* | association simple |
| Reservation – Panier | 0..1 | concerne | 1 | association simple |

## Remarques

- `Panier.calculerPrix()` est abstraite : `PanierGratuit`, `PanierReduit` et `PanierFlash` la redéfinissent, ce qui permet de manipuler des paniers de types différents dans une même liste (polymorphisme).
- La limite de 3 réservations actives par client est une règle de gestion vérifiée dans le code, et non une multiplicité.
- Les attributs des classes mères sont protégés (#), comme le demande le cours.
- Les classes `User`, `Client`, `Commerçant`, `Exportable` et `Valorisable` sont en pointillés : elles sont détaillées dans la partie M5.
- Les constructeurs, getters et setters de chaque classe ne sont pas représentés dans ce diagramme. Ils sont définis par défaut dans le code (un constructeur avec tous les attributs, et un getter et un setter pour chaque attribut selon le besoin et les contraintes).

## M5 – Gestionnaires et service CSV

![Diagramme de classes M5](../diagrammes/classes-m5.png)

### Classes du diagramme M5

| Classe | Type | Rôle |
|---|---|---|
| IGestionPaniers | Interface | Contrat CRUD pour publier (BF3), modifier (BF4) et retirer (BF5) des paniers |
| IGestionUtilisateurs | Interface | Contrat CRUD pour inscrire (BF1) et gérer les utilisateurs |
| IGestionReservations | Interface | Contrat CRUD pour créer (BF9) et annuler (BF10) des réservations |
| GestionPaniers | Concrète | Gère les paniers : CRUD, liste des paniers disponibles (BF8), paniers d'un commerçant (BF6), expiration des paniers |
| GestionUtilisateurs | Concrète | Gère les comptes : CRUD, connexion par pseudo (BF2), vérification de l'unicité du pseudo |
| GestionReservations | Concrète | Gère les réservations : CRUD, réservation avec la limite de 3 réservations actives, confirmation du retrait (BF7) |
| ServiceCsv | Concrète | Lit et écrit les fichiers CSV de données et écrit le fichier d'export du bilan (BF12) |

### Attributs et méthodes

Les trois interfaces de gestion ont le même contrat CRUD, appliqué à leur type : `ajouter`, `modifier`, `supprimer(id)`, `rechercher(id)` et `lister()`. Chaque gestionnaire redéfinit ces cinq méthodes pour son type ; le tableau ne liste que ses méthodes propres.

| Classe | Attributs | Méthodes |
|---|---|---|
| IGestionPaniers | (aucun) | + ajouter(p : Panier) : void, + modifier(p : Panier) : void, + supprimer(id : Integer) : void, + rechercher(id : Integer) : Panier, + lister() : List<Panier> |
| IGestionUtilisateurs | (aucun) | + ajouter(u : User) : void, + modifier(u : User) : void, + supprimer(id : Integer) : void, + rechercher(id : Integer) : User, + lister() : List<User> |
| IGestionReservations | (aucun) | + ajouter(r : Reservation) : void, + modifier(r : Reservation) : void, + supprimer(id : Integer) : void, + rechercher(id : Integer) : Reservation, + lister() : List<Reservation> |
| GestionPaniers | (aucun) | + les 5 méthodes de IGestionPaniers, + listerDisponibles() : List<Panier>, + listerParCommercant(c : Commerçant) : List<Panier>, + mettreAJourExpirations() : void |
| GestionUtilisateurs | (aucun) | + les 5 méthodes de IGestionUtilisateurs, + seConnecter(pseudo : String, motDePasse : String) : User, + pseudoExiste(pseudo : String) : Boolean |
| GestionReservations | - {static} MAX_RESERVATIONS : Integer = 3 | + les 5 méthodes de IGestionReservations, + reserver(c : Client, p : Panier) : Reservation, + confirmerRetrait(r : Reservation) : void, + listerParClient(c : Client) : List<Reservation>, + compterActives(c : Client) : Integer |
| ServiceCsv | - dossierDonnees : String, - {static} EN_TETE_EXPORT : String | + chargerUtilisateurs() : List<User>, + sauvegarderUtilisateurs(liste : List<User>) : void, + chargerPaniers() : List<Panier>, + sauvegarderPaniers(liste : List<Panier>) : void, + chargerReservations() : List<Reservation>, + sauvegarderReservations(liste : List<Reservation>) : void, + exporterBilan(lignes : List<Exportable>, chemin : String) : void |

### Héritage

- Client → User
- Commerçant → User

### Implémentation des interfaces

- Client implémente Exportable et Valorisable
- GestionPaniers implémente IGestionPaniers
- GestionUtilisateurs implémente IGestionUtilisateurs
- GestionReservations implémente IGestionReservations
- Panier et Reservation implémentent aussi Exportable et Valorisable (voir le diagramme des paniers)

### Associations

| Association | Côté gauche | Nom | Côté droit | Type |
|---|---|---|---|---|
| GestionPaniers – Panier | 1 | gère | 0..* | association simple |
| GestionReservations – Reservation | 1 | gère | 0..* | association simple |
| GestionUtilisateurs – User | 1 | gère | 0..* | association simple |
| GestionReservations – GestionPaniers | 1 | utilise | 1 | association simple |
| GestionPaniers – ServiceCsv | 1 | utilise | 1 | association simple |
| GestionUtilisateurs – ServiceCsv | 1 | utilise | 1 | association simple |
| GestionReservations – ServiceCsv | 1 | utilise | 1 | association simple |

`ServiceCsv` dépend aussi de l'interface `Exportable` (flèche en pointillés « exporte ») : `exporterBilan` reçoit une `List<Exportable>`.

### Remarques

- Le package s'appelle `control` (architecture MVC : `models`, `view`, `control`).
- Les listes d'objets gérées (paniers, utilisateurs, réservations) ne sont pas répétées comme attributs : elles sont portées par les associations « gère 0..* ».
- `reserver` vérifie que le panier est réservable (`Panier.estReservable()`) et que `compterActives(c)` est inférieur à `MAX_RESERVATIONS` ; sinon la réservation est refusée.
- `confirmerRetrait` appelle `Reservation.confirmerRetrait()`, puis ajoute au client les points de `Reservation.calculerPointsGagnes()` (10 points + 1 par kg) et son impact. Les points ne sont attribués qu'à ce moment.
- L'annulation d'une réservation utilise `Reservation.annuler()` puis `supprimer(id)`.
- Le pseudo identifie l'utilisateur à la connexion et doit être unique (règle de gestion 1).
- `ServiceCsv` ne fait pas planter l'application si un fichier est absent ou illisible (BNF3) et sauvegarde après chaque modification (BNF7). `EN_TETE_EXPORT` vaut `Date;Commerce;Type;Poids;Prix;Economie;CO2;Points`.
- Les classes `Panier` et `Reservation` sont en pointillés : elles sont détaillées dans la partie M4.
- Les constructeurs, getters et setters ne sont pas représentés dans ce diagramme.
