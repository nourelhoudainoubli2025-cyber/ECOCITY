# 5. Répartition des tâches entre les membres de l'équipe

Afin d'assurer une organisation claire et une contribution équilibrée, les tâches de conception du projet NOWASTE ont été réparties entre les cinq membres de l'équipe.

| Membre | Conception (COO) | Développement (POO) |
| :--- | :--- | :--- |
| **Inoubli Nourelhoude** | Présentation du projet, analyse des besoins fonctionnels et non fonctionnels, règles de gestion et sources documentaires. Responsable également de l'assemblage final du cahier de conception, de la relecture de l'ensemble du contenu, de la vérification finale de la cohérence technique, de l'encadrement de l'équipe. | Moteur transactionnel : création des réservations, codes à 4 chiffres, confirmation des retraits, annulations, calcul des points/économies et gestion des absences/suspensions. |
| **Fersi Naores** | Réalisation du diagramme général de cas d'utilisation. | Persistance CSV (sauvegarde, rechargement et reconstruction des liens entre objets sans crash si fichier absent) et exportation du bilan d'impact. |
| **Hadil Ben Yahmed** | Réalisation du diagramme de séquence « Réserver un panier », du diagramme de classes du package `view`. | Développement des 3 écrans métier JavaFX (réservation côté bénéficiaire, Publication / retrait côté commerçant et tableau de bord d'impact). |
| **Malek Magroun** | Réalisation du diagramme de classes relatif aux paniers et à leurs éléments associés (7 classes). Assure également le suivi du travail de chaque membre, ainsi que la vérification et la correction de l'ensemble des diagrammes afin de garantir leur justesse et leur cohérence. | Mise en place du squelette initial, logique métier des paniers (calculs de prix, remises flash, péremption, exclusivité de 2h) et tests unitaires console. |
| **Neji Maatoug** | Réalisation du diagramme de classes relatif aux utilisateurs, aux interfaces et au package `control`. | Hiérarchie polymorphique des utilisateurs, gestion des inscriptions/connexions, écran JavaFX d'authentification et lancement de l'application. |

### Tâches transversales

En parallèle des développements fonctionnels, le projet a mobilisé un travail transversal dense et continu, indispensable pour assurer la cohérence, la stabilité et la qualité de la livraison finale :

* Présentation et documentation - *Nourelhouda Inoubli* : Travail de fond tout au long du projet pour structurer et rédiger la documentation technique et fonctionnelle, maintenir la cohérence des livrables, synthétiser les choix d'architecture et concevoir des supports de présentation clairs et percutants.
* Test et intégration - *Malek Magroun* : Effort itératif et intensif d'assemblage des différents modules, de vérification des flux et des cas limites, de résolution des conflits d'intégration et de tests de non-régression pour garantir la fiabilité globale du système.

Cette double dynamique a permis d'assurer à la fois la robustesse technique de l'ensemble et la clarté de sa restitution.
