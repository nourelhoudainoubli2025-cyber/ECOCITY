# 2. Analyse des besoins
 
## 2.1 Besoins fonctionnels
 
### Règles de gestion
 
1. Le pseudo de chaque utilisateur doit être unique.
2. Un panier doit contenir au moins un produit, avec une quantité strictement positive.
3. Un produit dont la date de péremption est dépassée ne peut pas être publié.
4. Un panier est réservable uniquement s'il est au statut « disponible » sauf pour le recycleur, avant son heure limite de retrait, et si l'utilisateur concerné y est autorisé (règles 15 et 19).
5. Un panier ne peut être réservé que par un seul bénéficiaire.
6. Un client peut avoir au maximum 3 réservations actives.
7. Un panier gratuit possède un prix égal à zéro.
8. Un panier réduit applique une remise sur le prix initial.
9. Un panier flash applique une remise supplémentaire pendant les 2 dernières heures avant l'heure limite de retrait (taux : 20 %).
10. Les points sont attribués uniquement après validation du retrait par le commerçant : 10 points par panier récupéré, plus 1 point par kilogramme (règle 16).
11. Un panier non retiré avant sa date limite de retrait (l'heure limite du panier pour un client ou une association, ou 24 h après la réservation pour un recycleur) passe au statut « expiré », sa réservation passe au statut « absente » et une absence est enregistrée pour l'utilisateur concerné (règle 18).
12. Un commerçant ne peut gérer que ses propres paniers.
13. Les statuts possibles d'un panier sont : disponible, réservé, récupéré et expiré.
14. L'heure limite de retrait d'un panier ne peut pas dépasser la plus proche date de péremption de ses produits.
15. Une association ne peut réserver que des paniers gratuits et peut avoir au maximum 5 réservations actives. Un panier gratuit est exclusif aux associations pendant les 2 heures qui suivent sa publication, puis il s'ouvre à tous jusqu'à son heure limite. Si l'heure limite arrive avant la fin des 2 heures, l'exclusivité s'arrête à l'heure limite.
16. Les points ne concernent que les clients. Les associations et les recycleurs obtiennent leur impact (kg, CO₂, nombre de paniers) sans points.
17. À chaque réservation, un code de retrait à 4 chiffres est généré. Le commerçant doit le saisir pour confirmer le retrait ; un code incorrect refuse la validation.
18. Un utilisateur qui ne retire pas son panier avant sa date limite de retrait reçoit une absence, enregistrée dans son profil. À 3 absences, ses nouvelles réservations sont suspendues pendant 7 jours.
19. Un panier expiré ne peut être réservé que par un recycleur, qui le collecte pour le compost ou le biogaz. Son retrait est validé par le commerçant comme pour tout autre panier. Il produit un impact en kg et en CO₂, sans points.
 
### Tableau des besoins fonctionnels
 
| Code | Acteur | Besoin | CRUD |
|---|---|---|---|
| BF1 | Client, Commerçant, Association, Recycleur | S'inscrire (pseudo, mot de passe, rôle) | Create |
| BF2 | Tous les utilisateurs | Se connecter | Read |
| BF3 | Commerçant | Publier un panier (type, produits, prix, heure limite de retrait) | Create |
| BF4 | Commerçant | Modifier un panier non réservé | Update |
| BF5 | Commerçant | Retirer un panier non réservé | Delete |
| BF6 | Commerçant | Consulter ses paniers et leurs réservations | Read |
| BF7 | Commerçant | Confirmer le retrait d'un panier en saisissant le code à 4 chiffres | Update |
| BF8 | Client | Consulter les paniers disponibles | Read |
| BF9 | Client | Réserver un panier | Create |
| BF10 | Client, Association , Recycleur | Annuler une réservation | Delete |
| BF11 | Client | Consulter son impact (kg sauvés, CO₂ évité, économies, points) et son nombre d'absences | Read |
| BF12 | Client, Association, Recycleur | Exporter son bilan d'impact en .csv ou .txt | Read / Export |
| BF13 | Association | Consulter les paniers gratuits qui lui sont réservables | Read |
| BF14 | Association | Réserver un panier gratuit (priorité de 2 h) | Create |
| BF15 | Association | Consulter son impact (kg, CO₂, paniers), sans points | Read |
| BF16 | Recycleur | Consulter et réserver les paniers expirés, puis consulter son impact (kg valorisés, CO₂) | Read / Create |
 
**Format de l'export** : fichier texte dont les colonnes sont séparées par `;`, avec l'en-tête :
 
`Date;Commerce;Type;Poids;Prix;Economie;CO2;Points`
 
Exemple : `2026-12-05;Boulangerie Essalem;Flash;1,2;1,50;3,50;3,0;11`
 
Où Economie = prix initial − prix payé, CO2 = poids × 2,5 et Points = 0 pour les associations et les recycleurs.
 
## 2.2 Besoins non fonctionnels
 
| Code | Catégorie | Besoin |
|---|---|---|
| BNF1 | Ergonomie | Interface claire avec des messages d'erreur compréhensibles. |
| BNF2 | Performance | Liste des paniers et tableau de bord affichés en moins d'une seconde. |
| BNF3 | Fiabilité | Un fichier de données absent ou corrompu ne doit pas faire planter l'application. |
| BNF4 | Maintenabilité | Architecture MVC ; ajout d'un type de panier ou d'un type d'utilisateur sans modifier le reste de l'application. |
| BNF5 | Portabilité | Fonctionnement sur tout poste disposant de Java. |
| BNF6 | Interopérabilité | Fichier exporté lisible dans un éditeur de texte ou dans Excel. |
| BNF7 | Persistance | Données sauvegardées automatiquement dans des fichiers CSV et rechargées au lancement. |
| BNF8 | Sécurité (limitée) | Mot de passe masqué à la saisie ; protection avancée hors périmètre. |
