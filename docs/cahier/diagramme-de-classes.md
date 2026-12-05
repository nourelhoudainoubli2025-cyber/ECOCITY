# Diagramme de classes : paniers

![Diagramme-de-classes.drawio.png](../diagrammes/Diagramme-de-classes.drawio.png)

## Classes du diagramme

| Classe | Type | Rôle |
|---|---|---|
| User | Abstraite | Utilisateur de l'application (attributs communs), détaillée dans le morceau M5 |
| Client | Concrète | Utilisateur qui consulte, réserve et récupère des paniers |
| Commerçant | Concrète | Utilisateur qui publie et gère des paniers, possède des points |
| Panier | Abstraite | Panier d'invendus, base commune des 3 types de paniers |
| PanierGratuit | Concrète | Panier dont le prix est initialisé à 0 |
| PanierReduit | Concrète | Panier avec une remise sur le prix initial |
| PanierFlash | Concrète | Panier réduit avec une remise supplémentaire dans les 2 dernières heures |
| Produit | Concrète | Produit contenu dans un panier |
| Reservation | Concrète | Lien entre un client et un panier |
| Exportable | Interface | Contrat pour écrire une ligne du fichier CSV |
| Valorisable | Interface | Contrat pour fournir les kg sauvés et le CO₂ évité |

## Attributs et méthodes

| Classe | Attributs | Méthodes |
|---|---|---|
| User | # id : Integer, # name : String, # email : String, # password : String, # address : String | + getRoleLibelle() : String |
| Client | (hérités de User) | |
| Commerçant | - points : Integer | |
| Panier | # id : Integer, # prixInitial : Double, # prix : Double, # heureLimite : Date, # statut : String, / poidsTotal : Double | + calculerPrix() : Double |
| PanierGratuit | (aucun, prix initialisé à 0 dans le constructeur) | |
| PanierReduit | - tauxRemise : Double | + calculerPrix() : Double |
| PanierFlash | - tauxRemiseSupp : Double | + calculerPrix() : Double |
| Produit | - nom : String, - quantite : Integer, - poidsKg : Double, - datePeremption : Date | + estPerime() : Boolean |
| Reservation | - id : Integer, - dateReservation : Date | |
| Exportable | | + versLigneCsv() : String |
| Valorisable | | + getKgSauves() : Double, + getCo2Evite() : Double |

## Héritage

- Client → User
- Commerçant → User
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

- La limite de 3 réservations actives par client est une règle de gestion vérifiée dans le code, et non une multiplicité.
- Les attributs des classes mères (User et Panier) sont protégés (#), comme le demande le cours.
- Les constructeurs, getters et setters ne figurent pas dans le diagramme : ils sont dans le code.