# Diagramme de classes : paniers

![Diagramme de classes des paniers](../diagrammes/Diagramme-de-classes.png)

## Classes du diagramme

| Classe | Type | Rôle |
|---|---|---|
| User | Abstraite | |
| Client | Concrète | |
| Commerçant | Concrète | |
| Panier | Abstraite | Panier d'invendus, base commune des 3 types de paniers |
| PanierGratuit | Concrète | Panier dont le prix est nul (redéfinit `calculerPrix()`) |
| PanierReduit | Concrète | Panier avec une remise sur le prix initial |
| PanierFlash | Concrète | Panier réduit avec une remise supplémentaire dans les dernières heures avant l'heure limite |
| Produit | Concrète | Produit contenu dans un panier |
| Reservation | Concrète | Lien entre un client et un panier, avec la date de réservation et de retrait |
| Exportable | Interface | |
| Valorisable | Interface | |

## Attributs et méthodes

| Classe | Attributs | Méthodes |
|---|---|---|
| User | | |
| Client | | |
| Commerçant | | |
| Panier | # id : Integer, # prixInitial : Double, # heureLimite : Date, # statut : String, # /poidsTotal : Double | + ajouterProduit(p : Produit) : void, + retirerProduit(p : Produit) : void, + calculerPrix() : Double *(abstraite)*, + estReservable() : Boolean, + verifierExpiration() : void, + calculerKgSauves() : Double, + calculerCO2Evite() : Double, + toCsv() : String |
| PanierGratuit | (aucun) | + calculerPrix() : Double |
| PanierReduit | # tauxRemise : Double | + calculerPrix() : Double |
| PanierFlash | - tauxRemiseSupp : Double, - fenetreHeures : Integer | + estEnPeriodeFlash() : Boolean, + calculerPrix() : Double |
| Produit | - nom : String, - quantite : Integer, - poidsKg : Double, - datePeremption : Date | + estPerime() : Boolean, + calculerPoidsTotal() : Double |
| Reservation | - id : Integer, - dateReservation : Date, - dateRetrait : Date | + confirmerRetrait() : void, + annuler() : void, + calculerPointsGagnes() : Integer, + calculerKgSauves() : Double, + calculerCO2Evite() : Double, + toCsv() : String |
| Exportable | | |
| Valorisable | | |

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
