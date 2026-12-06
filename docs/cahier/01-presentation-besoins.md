# SauvePanier – Cahier de conception

**Projet :** ECOCITY - SauvePanier – 2BI  
**Partie :** M1 – Présentation et analyse des besoins  
**Responsable :** Inoubli Nourelhoude  

---

# 1. Présentation du projet

## 1.1 Contexte

Le gaspillage alimentaire constitue un problème important en Tunisie, avec des conséquences économiques et environnementales. Selon une estimation présentée dans un rapport de la Conférence des Nations Unies sur le commerce et le développement (CNUCED), basée sur les données du Programme des Nations Unies pour l'environnement (PNUE, 2024), le gaspillage alimentaire en Tunisie est estimé à environ **172 kg par personne et par an**. Cette estimation nationale repose sur des données recueillies à Sousse.

Par ailleurs, selon les déclarations de la directrice de l'Institut national de la consommation (INC), publiées en mai 2024, la valeur des aliments gaspillés en Tunisie est estimée à environ **570 millions de dinars par an**.

Face à cette situation, de nombreux produits alimentaires encore consommables sont jetés par les commerces. Il devient donc nécessaire de proposer des solutions permettant de réduire ce gaspillage et de valoriser les produits invendus.

## 1.2 Problématique

Comment permettre aux commerces alimentaires de proposer leurs invendus encore consommables à prix réduit ou gratuitement, et inciter les habitants à les récupérer, afin de réduire le gaspillage alimentaire en ville ?

## 1.3 Solution proposée

SauvePanier est une application Java avec une interface JavaFX et une architecture MVC, qui met en relation deux types d'utilisateurs :

- **Les commerçants :** ils peuvent publier des paniers contenant leurs produits invendus, sous forme de paniers gratuits, à prix réduit ou flash.
- **Les clients :** ils peuvent consulter les paniers disponibles, en réserver un et le récupérer auprès du commerçant.

Chaque panier récupéré permet au client de gagner des points et contribue à son tableau de bord d'impact, qui présente la quantité de nourriture sauvée, le CO₂ évité et les économies réalisées.

La particularité de SauvePanier repose sur ses trois types de paniers, son système de points validé par le commerçant lors du retrait et son tableau de bord d'impact exportable.

## 1.4 Objectifs

### Objectif général

Réduire le gaspillage alimentaire urbain en facilitant le don et la vente à prix réduit des produits invendus.

### Objectifs spécifiques

1. Permettre aux commerçants de publier, modifier et retirer des paniers.
2. Permettre aux clients de consulter, réserver et annuler une réservation de panier.
3. Appliquer des règles de gestion fiables concernant le stock, la date de péremption et l'heure limite de retrait.
4. Encourager les clients à participer à la réduction du gaspillage grâce à un système de points et un tableau de bord d'impact.
5. Permettre l'exportation du bilan d'impact dans un fichier.

## 1.5 Hypothèses et limites

Le développement de l'application repose sur les hypothèses et limites suivantes :

- Les commerces, les produits et les prix utilisés dans l'application sont des données d'exemple.
- Aucun paiement réel n'est effectué à travers l'application.
- Le facteur de CO₂ évité est une estimation pédagogique : 1 kg de nourriture sauvée correspond à environ 2,5 kg de CO₂ évités.
- Le système de connexion basé sur un identifiant et un mot de passe est simplifié à des fins pédagogiques et ne garantit pas une sécurité réelle.
- L'application est conçue pour fonctionner sur un seul ordinateur partagé.
- Les données sont enregistrées dans des fichiers CSV, sans utilisation d'une base de données.

## 1.6 Équipe et dépôt

Le projet SauvePanier est réalisé par une équipe de cinq étudiants :

- Inoubli Nourelhoude
- Malek Magroun
- Naores Fersi
- Neji Maatoug
- Hadil Ben Yahmed

Le code source et les documents du projet sont hébergés sur GitHub :

[https://github.com/nourelhoudainoubli2025-cyber/ECOCITY](https://github.com/nourelhoudainoubli2025-cyber/ECOCITY)

# 2. Analyse des besoins

## 2.1 Besoins fonctionnels

### Règles de gestion

Les règles de gestion de l'application SauvePanier sont les suivantes :

1. Le pseudo de chaque utilisateur doit être unique.
2. Un panier doit contenir au moins un produit, avec une quantité strictement positive.
3. Un produit dont la date de péremption est dépassée ne peut pas être publié.
4. Un panier est réservable uniquement s'il est disponible et avant son heure limite de retrait.
5. Un panier ne peut être réservé que par un seul client.
6. Un client peut avoir au maximum trois réservations actives.
7. Un panier gratuit possède un prix égal à zéro.
8. Un panier réduit applique une remise sur le prix initial.
9. Un panier flash applique une remise supplémentaire pendant les deux dernières heures avant l'heure limite de retrait.
10. Les points sont attribués uniquement après confirmation du retrait par le commerçant : 10 points par panier récupéré, plus 1 point par kilogramme.
11. Un panier non retiré après l'heure limite passe au statut « expiré » et sa réservation est annulée.
12. Un commerçant ne peut gérer que ses propres paniers.
13. Les statuts possibles d'un panier sont : disponible, réservé, récupéré et expiré.

### Tableau des besoins fonctionnels

| Code | Acteur | Besoin | CRUD |
|---|---|---|---|
| BF1 | Client, Commerçant | S'inscrire (pseudo, mot de passe, rôle) | Create |
| BF2 | Client, Commerçant | Se connecter | Read |
| BF3 | Commerçant | Publier un panier (type, produits, prix, heure limite de retrait) | Create |
| BF4 | Commerçant | Modifier un panier non réservé | Update |
| BF5 | Commerçant | Retirer un panier non réservé | Delete |
| BF6 | Commerçant | Consulter ses paniers et leurs réservations | Read |
| BF7 | Commerçant | Confirmer le retrait d'un panier par un client | Update |
| BF8 | Client | Consulter les paniers disponibles | Read |
| BF9 | Client | Réserver un panier | Create |
| BF10 | Client | Annuler une réservation | Delete |
| BF11 | Client | Consulter son impact (kg sauvés, CO₂ évité, économies, points) | Read |
| BF12 | Client | Exporter son bilan d'impact en .csv ou .txt | Read / Export |

## 2.2 Besoins non fonctionnels

| Code | Catégorie | Besoin |
|---|---|---|
| BNF1 | Ergonomie | Interface claire avec des messages d'erreur compréhensibles. |
| BNF2 | Performance | Liste des paniers et tableau de bord affichés en moins d'une seconde. |
| BNF3 | Fiabilité | Un fichier de données absent ou corrompu ne doit pas faire planter l'application. |
| BNF4 | Maintenabilité | Architecture MVC ; possibilité d'ajouter un type de panier sans modifier le reste de l'application. |
| BNF5 | Portabilité | Fonctionnement sur tout poste disposant de Java. |
| BNF6 | Interopérabilité | Fichier exporté lisible dans un éditeur de texte ou dans Excel. |
| BNF7 | Persistance | Données sauvegardées automatiquement dans des fichiers CSV et rechargées au lancement. |
| BNF8 | Sécurité (limitée) | Mot de passe masqué à la saisie ; protection avancée hors périmètre. |

# 5. Répartition des tâches entre les membres de l'équipe

Afin d'assurer une organisation claire et une contribution équilibrée, les tâches de conception du projet SauvePanier ont été réparties entre les cinq membres de l'équipe.

| Membre | Conception (COO) | Développement (POO) |
|---|---|---|
| **Inoubli Nourelhoude** | **M1 :** Présentation du projet, analyse des besoins fonctionnels et non fonctionnels, règles de gestion et sources documentaires. Responsable également de l'assemblage final du cahier de conception, de la relecture et de l'exportation en PDF. | À compléter |
| **Fersi Naores** | **M2 :** Réalisation du diagramme général de cas d'utilisation. | À compléter |
| **Hadil Ben Yahmed** | **M3 :** Réalisation du diagramme de séquence « Réserver un panier », du diagramme de classes du package `view` et du tableau de répartition des tâches. | À compléter |
| **Malek Magroun** | **M4 :** Réalisation du diagramme de classes relatif aux paniers et à leurs éléments associés (7 classes). | À compléter |
| **Neji Maatoug** | **M5 :** Réalisation du diagramme de classes relatif aux utilisateurs, aux interfaces et au package `control`. | À compléter |

### Tâches transversales

L'assemblage final du cahier de conception est assuré par Inoubli Nourelhoude. Cette tâche comprend :
- Le regroupement des différentes parties dans un document unique.
- L'intégration des diagrammes et de leurs illustrations.
- La relecture et la vérification de la cohérence du document.
- L'exportation du cahier final au format PDF.

## 6. Sources

1. **Programme des Nations Unies pour l'environnement (PNUE). (2024).** *Food Waste Index Report 2024*. Rapport sur les estimations du gaspillage alimentaire dans le monde.  
   https://wedocs.unep.org/handle/20.500.11822/45230

2. **Conférence des Nations Unies sur le commerce et le développement (CNUCED). (2025).** *Building sustainable food supply chains through trade policy in Western Asia and Northern Africa*. Rapport présentant l'estimation de 172 kg de gaspillage alimentaire par habitant et par an pour la Tunisie, basée sur des données de Sousse et sur les calculs de la CNUCED à partir du PNUE (2024).  
   https://unctad.org/system/files/information-document/da-report-trade-and-food-security-arab-region_final.pdf

3. **Webmanagercenter (WMC), avec TAP. (14 mai 2024).** *Pain, légumes, céréales… : Les familles tunisiennes jettent 42 kg de nourriture par an*. Article rapportant les déclarations de la directrice de l'Institut national de la consommation (INC), qui estime la valeur du gaspillage alimentaire en Tunisie à 570 millions de dinars par an.  
   https://www.webmanagercenter.com/2024/05/14/524787/pain-legumes-cereales-les-familles-tunisiennes-jettent-42-kg-de-nourriture-par-an/

4. **Quaglia, S., Borsani, C. et Caniato, F.** *Experimenting Approaches to Food Waste Reduction and Monitoring in Universities*, chapitre de *University Food Policies*, p. 53. Le chapitre reprend le facteur moyen de 2,5 kg CO₂e par kg de nourriture gaspillée, en se référant au rapport FAO (2013).

5. **Organisation des Nations Unies pour l'alimentation et l'agriculture (FAO). (2013).** *Food Wastage Footprint: Impacts on Natural Resources*.  
   https://www.fao.org/4/i3347e/i3347e.pdf

