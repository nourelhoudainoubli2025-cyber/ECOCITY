# 4. Diagrammes de classes

## 4.1 Paniers et réservations

![diagramme-de-classes-p1.png](../diagrammes/diagramme-de-classes-p1.png)

### Classes

| Classe | Type | Rôle |
|---|---|---|
| Panier | Abstraite | Panier d'invendus, base commune des 3 types de paniers |
| PanierGratuit | Concrète | Panier dont le prix est nul (redéfinit `calculerPrix()`) |
| PanierReduit | Concrète | Panier avec une remise sur le prix initial |
| PanierFlash | Concrète | Panier réduit avec une remise supplémentaire de 20 % pendant les 2 dernières heures avant l'heure limite |
| Produit | Concrète | Produit contenu dans un panier |
| Reservation | Concrète | Lien entre un bénéficiaire et un panier, avec les dates, le statut et le code de retrait |
| Exportable | Interface | Contrat de tout objet pouvant produire une ligne du fichier CSV d'export (Reservation) |
| Valorisable | Interface | Contrat de tout objet qui fournit son impact (kg sauvés, CO₂ évité) au tableau de bord (Panier, Reservation, Beneficiaire) |

### Attributs et méthodes

| Classe | Attributs | Méthodes |
|---|---|---|
| Panier | # id : Integer, # prixInitial : Double, # heureLimite : LocalDateTime, # datePublication : LocalDateTime, # statut : String, # /poidsTotal : Double | + ajouterProduit(p : Produit) : void, + retirerProduit(p : Produit) : void, + calculerPrix() : Double *(abstraite)*, + estReservablePar(b : Beneficiaire) : Boolean, + verifierExpiration() : void, + calculerKgSauves() : Double, + calculerCO2Evite() : Double |
| PanierGratuit | - {static} DUREE_EXCLUSIVITE_H : Integer = 2 | + calculerPrix() : Double, + estEnPeriodeExclusive() : Boolean, + estReservablePar(b : Beneficiaire) : Boolean |
| PanierReduit | # tauxRemise : Double | + calculerPrix() : Double |
| PanierFlash | - tauxRemiseSupp : Double, - fenetreHeures : Integer | + estEnPeriodeFlash() : Boolean, + calculerPrix() : Double |
| Produit | - nom : String, - quantite : Integer, - poidsKg : Double, - datePeremption : LocalDate | + estPerime() : Boolean, + calculerPoidsTotal() : Double |
| Reservation | - id : Integer, - dateReservation : LocalDateTime, - dateRetrait : LocalDateTime, - dateLimiteRetrait : LocalDateTime, - statut : String, - codeRetrait : String, - prixPaye : Double | + confirmerRetrait(code : String) : Boolean, + annuler() : void, + calculerPointsGagnes() : Integer, + calculerEconomie() : Double, + calculerKgSauves() : Double, + calculerCO2Evite() : Double, + toCsv() : String |
| Exportable | (aucun) | + toCsv() : String |
| Valorisable | (aucun) | + calculerKgSauves() : Double, + calculerCO2Evite() : Double |

### Héritage et interfaces

- PanierGratuit et PanierReduit héritent de Panier ; PanierFlash hérite de PanierReduit (3 niveaux)
- Panier implémente Valorisable ; Reservation implémente Exportable et Valorisable

### Associations

| Association | Côté gauche | Nom | Côté droit | Type |
|---|---|---|---|---|
| Commercant – Panier | 1 | publie | 0..* | association simple |
| Panier – Produit | 1 | contient | 1..* | composition (losange plein côté Panier) |
| Beneficiaire – Reservation | 1 | effectue | 0..* | association simple |
| Reservation – Panier | 0..* | concerne | 1 | association simple |

### Choix de conception

- `calculerPrix()` est abstraite : chaque type de panier a son calcul, et les paniers se manipulent dans une même liste (polymorphisme).
- `PanierGratuit` redéfinit `estReservablePar()` pour la priorité de 2 h des associations.
- Un panier peut avoir plusieurs réservations au fil du temps (historique retrouvé par `listerParPanier`), mais une seule est active à la fois.
- Le `statut` est une `String` qui ne prend que des valeurs fixées : `DISPONIBLE`, `RESERVE`, `RECUPERE` ou `EXPIRE` pour un panier ; `ACTIVE`, `RECUPEREE`, `ANNULEE` ou `ABSENTE` pour une réservation. Ces valeurs sont déclarées comme constantes `static final` pour éviter les fautes de frappe.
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
| Commercant | Concrète | Utilisateur qui publie et gère ses propres paniers et confirme les retraits des clients |

### Attributs et méthodes

| Classe | Attributs | Méthodes |
|---|---|---|
| User | # id : Integer, # pseudo : String, # motDePasse : String | + verifierMotDePasse(saisie : String) : Boolean, + getRoleLibelle() : String *(abstraite)* |
| Beneficiaire | # absences : Integer, # kgSauves : Double, # co2Evite : Double, # nbPaniers : Integer, # dateFinSuspension : LocalDateTime, # {static} MAX_ABSENCES : Integer = 3, # {static} DUREE_SUSPENSION_JOURS : Integer = 7 | + ajouterAbsence() : void, + estSuspendu() : Boolean, + getMaxReservations() : Integer *(abstraite)*, + estPrioritaire() : Boolean, + participeAuCircuitPublic() : Boolean, + collecteExpires() : Boolean, + recevoirImpact(kg : Double, co2 : Double, economie : Double, points : Integer) : void, + calculerKgSauves() : Double, + calculerCO2Evite() : Double |
| Client | - points : Integer, - economies : Double | + getRoleLibelle() : String, + getMaxReservations() : Integer, + participeAuCircuitPublic() : Boolean, + recevoirImpact(kg : Double, co2 : Double, economie : Double, points : Integer) : void |
| Association | (aucun) | + getRoleLibelle() : String, + getMaxReservations() : Integer, + estPrioritaire() : Boolean |
| Recycleur | (aucun) | + getRoleLibelle() : String, + getMaxReservations() : Integer, + collecteExpires() : Boolean |
| Commercant | - nomCommerce : String, - adresse : String | + getRoleLibelle() : String |

### Héritage et interfaces

- Beneficiaire et Commercant héritent de User
- Client, Association et Recycleur héritent de Beneficiaire
- Beneficiaire implémente Valorisable

### Choix de conception

Les gestionnaires manipulent des `Beneficiaire` sans `instanceof` : les règles propres à chaque type sont des méthodes redéfinies (polymorphisme).

| Méthode | Client | Association | Recycleur |
|---|---|---|---|
| `participeAuCircuitPublic()` | oui | non | non |
| `estPrioritaire()` | non | oui | non |
| `collecteExpires()` | non | non | oui |
| `recevoirImpact()` | impact + points + économies | impact seul | impact seul |

- Le recycleur ne réserve que les paniers expirés et l'association que les paniers gratuits.
- Un client peut avoir 3 réservations actives et une association 5 ; le recycleur n'a pas de limite, pour que rien ne soit perdu. À 3 absences, les nouvelles réservations sont suspendues.
- Les attributs de `User` et `Beneficiaire` sont protégés (#) pour être accessibles aux sous-classes.
- `getRoleLibelle()` et `getMaxReservations()` sont affichées car ce sont des méthodes polym
