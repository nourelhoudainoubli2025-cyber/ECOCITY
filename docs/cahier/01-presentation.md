# 1. Présentation du projet

## 1.1 Contexte

Le gaspillage alimentaire constitue un problème important en Tunisie, avec des conséquences économiques et environnementales. Selon une estimation présentée dans un rapport de la Conférence des Nations Unies sur le commerce et le développement (CNUCED), basée sur les données du Programme des Nations Unies pour l'environnement (PNUE, 2024), le gaspillage alimentaire en Tunisie est estimé à environ **172 kg par personne et par an**. Cette estimation nationale repose sur des données recueillies à Sousse.

Par ailleurs, selon les déclarations de la directrice de l'Institut national de la consommation (INC), publiées en mai 2024, la valeur des aliments gaspillés en Tunisie est estimée à environ **570 millions de dinars par an**.

Face à cette situation, de nombreux produits alimentaires encore consommables sont jetés par les commerces. Il devient donc nécessaire de proposer des solutions permettant de réduire ce gaspillage et de valoriser les produits invendus.

## 1.2 Problématique

Comment permettre aux commerces alimentaires de proposer leurs invendus encore consommables à prix réduit ou gratuitement, et inciter les habitants à les récupérer, afin de réduire le gaspillage alimentaire en ville ?

## 1.3 Solution proposée
 
**NOWASTE** (« *Nothing goes to waste* ») est une application Java (interface JavaFX, architecture MVC) qui met en relation quatre types d'utilisateurs :
 
- **Les commerçants** publient des paniers d'invendus : gratuits, à prix réduit ou « flash » en fin de journée. Ils valident le retrait grâce à un code.
- **Les clients** consultent les paniers disponibles, en réservent un et le récupèrent. Ils gagnent des points.
- **Les associations** bénéficient d'un accès exclusif aux paniers gratuits pendant les 2 premières heures. Elles suivent leur impact sans système de points.
- **Les recycleurs** collectent, après leur heure limite, les paniers non récupérés pour les transformer en compost ou en biogaz.
 
Chaque panier récupéré alimente le tableau de bord d'impact de son bénéficiaire : kilos de nourriture sauvés ou valorisés, CO₂ évité, nombre de paniers et, pour les clients, économies et points.

## 1.4 Objectifs

### Objectif général

Réduire le gaspillage alimentaire urbain en facilitant le don et la vente à prix réduit des invendus, puis en valorisant ce qui reste.

### Objectifs spécifiques

1. Permettre aux commerçants de publier, modifier et retirer des paniers.
2. Permettre aux clients de consulter, réserver et annuler une réservation de panier.
3. Donner aux associations un accès prioritaire aux paniers gratuits.
4. Valoriser les paniers non récupérés grâce aux recycleurs (compost, biogaz).
5. Appliquer des règles de gestion fiables : stock, péremption, heure limite, limites de réservation, absences.
6. Encourager l'engagement par des points (clients) et par un tableau de bord d'impact (tous les bénéficiaires).
7. Exporter le bilan d'impact dans un fichier.

## 1.5 Hypothèses et limites

Le développement de l'application repose sur les hypothèses et limites suivantes :

- Les commerces, les produits et les prix sont des données d'exemple.
- Aucun paiement réel n'est effectué.
- Le facteur de CO₂ évité est une estimation pédagogique : 1 kg de nourriture sauvée ou valorisée correspond à environ 2,5 kg de CO₂ évités (valeur moyenne reprise de la FAO, 2013, voir Sources).
- La connexion (pseudo et mot de passe) est simplifiée à des fins pédagogiques et ne garantit pas une sécurité réelle.
- Plusieurs utilisateurs partagent un seul poste : la démonstration montre les quatre rôles dans la même application.
- Les données sont enregistrées dans des fichiers CSV, sans base de données.
- Ne sont pas gérés : paiements, notifications, notes, carte géographique, paniers multi-commerçants.

## 1.6 Équipe et dépôt

Le projet NOWASTE est réalisé par une équipe de cinq étudiants :

- Inoubli Nourelhoude
- Malek Magroun
- Naores Fersi
- Neji Maatoug
- Hadil Ben Yahmed

Le code source et les documents du projet sont hébergés sur GitHub :

[https://github.com/nourelhoudainoubli2025-cyber/ECOCITY](https://github.com/nourelhoudainoubli2025-cyber/ECOCITY)

