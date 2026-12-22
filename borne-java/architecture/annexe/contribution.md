# Annexe — Contribution des membres de l’équipe

**Projet :** Système de contrôle d’une borne de prêt en libre-service  
**Cours :** INF1163 — Modélisation et conception orientée objet, automne 2026  
**Équipe :** 11

Cette annexe synthétise la contribution des quatre membres, comme demandé dans l’énoncé du projet. Chaque membre complète sa section avec ses responsabilités et les tâches qu’il a réellement réalisées. Ajouter des lignes au besoin et préciser les livrables ou fichiers concernés.

## Membre 1

- **Nom :** Akamah Kokou Jean-Jacques
- **Responsabilités dans le projet :** Interface utilisateur, composants de présentation et d’API, documentation et coordination du projet.

| Tâche accomplie | Contribution précise | Livrable ou preuve (fichier, diagramme, test, etc.) |
|---|---|---|
| Interface utilisateur | Conception et réalisation de l’interface de la borne de prêt. | `src/borne/presentation/`, `src/borne-demo.jar` |
| Figures d’utilisation | Ajout des figures illustrant l’utilisation de l’application. | `architecture/demo/` |
| Composants Java | Création de fichiers dans les packages API, simulation et présentation. | `src/borne/api/`, `src/borne/simulation/`, `src/borne/presentation/` |
| Documentation Markdown | Création du document Markdown de contribution de l’équipe. | `architecture/annexe/contribution.md` |
| Organisation du rapport | Organisation et structuration du rapport du projet. | Rapport du projet |
| Coordination | Coordination du projet en tant que l’un des membres ayant assumé ce rôle. | Suivi et organisation du travail d’équipe |

## Membre 2

- **Nom :** Gnanvo, Elafissou Noham Christ-Alex
- **Responsabilités dans le projet :** Rôle 1 — gestion des usagers et des emprunts (logique de la couche d'affaires), dépôt GitHub.

| Tâche accomplie | Contribution précise | Livrable ou preuve (fichier, diagramme, test, etc.) |
|---|---|---|
| Classes de la couche d'affaires | Contrôleur `Borne` (implémente `ServiceBorne`), `Usager`, `RegistreUsagers`, `Emprunt` : identification, saisie RFID, règles d'emprunt, reçu. | `src/borne/affaires/` |
| Gestion des erreurs | Vérification du NIP, du format RFID, des doublons, de la limite de 10 et des exemplaires déjà empruntés, avec `BorneException`. | `src/borne/affaires/Borne.java` |
| Rapport | Rédaction des sections 4.1 (description des classes) et 4.2 (démarrage du système). | Rapport du projet |
| Vérification de l'intégration | Relecture du rapport et du code, liste des correctifs (noms du DSS, NIP, durée, JAR). | Messages à l'équipe |
| Dépôt GitHub | Création du dépôt et gestion des accès des membres. | `github.com/nohampanda/borne-java` |

## Membre 3

- **Nom :** Ndayibagira, Alex
- **Responsabilités dans le projet :** Rôle 2 — catalogue et gestion des données (livres, exemplaires, données de test, chargement des fichiers, recherche par RFID).

| Tâche accomplie | Contribution précise | Livrable ou preuve (fichier, diagramme, test, etc.) |
|---|---|---|
| Catalogue des livres | Création du catalogue de 10 livres et 14 exemplaires (RFID de 8 chiffres), avec une colonne `Statut` pour tester le cas « exemplaire déjà emprunté ». | `donnees/catalogue.xlsx` |
| Données des usagers de test | Préparation des comptes de Sara (`sara123`) et d'Oscar (`oscar456`) avec des NIP uniques de 5 chiffres. | `donnees/usagers.xlsx` |
| Classes du catalogue | `Livre`, `Exemplaire`, `StatutExemplaire` et `CatalogueLivres` : un livre peut avoir plusieurs exemplaires, chacun identifié par son RFID. | `src/borne/affaires/` |
| Chargement des données | `DepotDonnees` (interface), `DepotExcel` et `LecteurXlsx` : lecture des fichiers Excel sans librairie externe, avec messages d'erreur indiquant le fichier et la ligne fautive. | `src/borne/affaires/DepotExcel.java`, `LecteurXlsx.java` |
| Recherche par RFID | Méthode `trouverExemplaire(rfid)` du catalogue, utilisée par la borne à chaque saisie d'exemplaire. | `src/borne/affaires/CatalogueLivres.java` |
| Démarrage du système | `GestionDonnees.creerBorne()` charge le catalogue et les usagers, puis crée la borne appelée dans `Main`. | `src/borne/affaires/GestionDonnees.java`, `src/borne/Main.java` |
| Tests | Tests du chargement, de la recherche RFID et de l'intégration avec `Borne` ; démonstration en console. | `TestDonnees.java`, `DemoCatalogue.java` |
| Rapport | Rédaction de la section 5 (catalogue et données de test). | Rapport du projet |

## Membre 4

- **Nom :** Yoda, Dalaké Armel Landry
- **Responsabilités dans le projet :** Rôle 4 — modélisation UML, intégration et documentation.

| Tâche accomplie | Contribution précise | Livrable ou preuve (fichier, diagramme, test, etc.) |
|---|---|---|
| Cas d'utilisation détaillé | Rédaction du cas « Emprunter documents » au format détaillé sur deux colonnes : fiche descriptive, scénario principal et scénarios alternatifs. | Section 2 du rapport |
| Diagramme de séquence système | Réalisation du DSS et identification des cinq événements-système (`identifierUsager`, `saisirExemplaire`, `terminerEmprunt`, `choisirRecu`, `annuler`). | Section 3 du rapport, figure 3.1 |
| Diagramme des classes d'affaires | Participation à la conception du diagramme de la couche d'affaires (interface `ServiceBorne`, classes `Borne`, `Emprunt`, `Usager`, `Livre`, `Exemplaire`, dépôts de données). | Section 4 du rapport, figure 4.1 |
| Cohérence diagrammes et code | Vérification des diagrammes par rapport au code source et correction des écarts (noms des événements, messages d'erreur, NIP d'Oscar, RFID du tableau du catalogue, nom du dossier de données). | Rapport corrigé |
| Intégration du rapport | Intégration de ses sections dans le rapport commun et relecture. | Rapport final |


