# Borne de prêt en libre-service

Prototype Java Swing réalisé pour le projet **INF1163 — Modélisation et conception orientée objet** de l’Université du Québec en Outaouais (automne 2026). Il simule le parcours d’un usager qui s’identifie, saisit les codes RFID des livres à emprunter et choisit un type de reçu.

La lecture RFID est simulée par la saisie au clavier. Le catalogue et les usagers sont chargés depuis des classeurs Excel; aucune base de données ni librairie externe n’est nécessaire.

## Fonctionnalités

- Identification avec un numéro de compte et un NIP de cinq chiffres.
- Saisie et validation de codes RFID de huit chiffres.
- Rejet des RFID inconnus, déjà empruntés ou saisis deux fois dans le même panier.
- Affichage des informations du livre : titre, auteur, édition, année de parution, nombre de pages et disponibilité.
- Emprunt de 1 à 10 exemplaires, avec une date de retour calculée à 14 jours.
- Retour à la saisie avant confirmation et annulation de la session.
- Choix d’un reçu imprimé, par courriel ou sans reçu.

## Comptes de démonstration

| Numéro de compte | NIP | Usager |
|---|---:|---|
| `sara123` | `12345` | Sara |
| `oscar456` | `54321` | Oscar |

## Catalogue et données

Le démarrage configuré dans [`Main.java`](./src/borne/Main.java) appelle `GestionDonnees.creerBorne()`. `DepotExcel` charge les classeurs suivants :

- [`donnees/catalogue.xlsx`](./donnees/catalogue.xlsx) : une ligne par exemplaire, avec RFID, titre, auteur, édition, date de parution (année), nombre de pages et statut facultatif.
- [`donnees/usagers.xlsx`](./donnees/usagers.xlsx) : comptes, NIP et renseignements sur les usagers.

Le catalogue actuel comprend **10 livres et 14 exemplaires**. Les lignes correspondant au même titre, auteur, édition et année sont regroupées sous un même livre. Le statut des exemplaires est chargé au démarrage; les changements de statut effectués pendant l’exécution restent en mémoire et ne sont pas réécrits dans le classeur.

Le JAR [`src/borne-demo.jar`](./src/borne-demo.jar) contient les deux classeurs. Si les fichiers Excel sont trouvés dans le dossier `donnees` du projet, ils sont utilisés en priorité; sinon, l’application utilise les ressources intégrées au JAR.

## Parcours dans l’application

1. Lancer l’application et entrer un compte de démonstration et son NIP.
2. Saisir le RFID d’un exemplaire disponible. Par exemple, `10000003` est utilisé dans les tests.
3. Vérifier les informations et la disponibilité affichées dans la liste des prêts.
4. Ajouter d’autres exemplaires, revenir en arrière ou annuler la session.
5. Cliquer sur **Terminer**, puis choisir le type de reçu.

Les choix « imprimé » et « par courriel » produisent le récapitulatif affiché par le prototype; aucun service d’impression ni d’envoi de courriel n’est connecté.

## Organisation du code

| Emplacement | Rôle |
|---|---|
| `src/borne/Main.java` | Point d’entrée; configure la borne avec les données Excel. |
| `src/borne/presentation/` | Interface graphique Swing (`FenetreBorne`). |
| `src/borne/api/` | Contrat entre l’interface et la logique d’affaires, données de prêt et erreurs. |
| `src/borne/affaires/` | Règles d’emprunt, modèles métier, catalogue et chargement Excel. |
| `src/borne/simulation/` | Service simulé alternatif, non sélectionné par `Main`. |
| `donnees/` | Classeurs Excel de développement. |
| `architecture/demo/` | Captures d’écran des parcours courants et des erreurs. |
| `architecture/annexe/contribution.md` | Annexe à compléter avec les contributions réelles des membres. |
| `architecture/diagrammes/` | Dossier destiné aux diagrammes UML du livrable. |
| `src/borne-demo.jar` | Distribution exécutable de l’application. |

## Prérequis

- JDK 17 ou plus récent.
- Pour modifier le projet : Eclipse IDE for Java Developers ou Visual Studio Code avec l’extension Java.
- Aucune dépendance externe.

## Compiler, tester et exécuter

Exécuter les commandes depuis le dossier du projet, celui qui contient `README.md`.

### Compilation

Dans PowerShell :

```powershell
New-Item -ItemType Directory -Force bin | Out-Null
javac -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
```

### Tests du catalogue et de la logique d’affaires

À exécuter depuis le dossier du projet afin que les fichiers Excel de `donnees/` soient trouvés :

```powershell
java -cp bin borne.affaires.TestDonnees
```

Les tests vérifient notamment le chargement des 10 livres et 14 exemplaires, les RFID, les comptes et les opérations d’emprunt.

### Lancer depuis les classes compilées

```powershell
java -cp bin borne.Main
```

### Reconstruire et lancer le JAR

Après la compilation, inclure les classeurs Excel dans le JAR :

```powershell
jar --create --file src/borne-demo.jar --main-class borne.Main -C bin . -C . donnees
java -jar src/borne-demo.jar
```

## Documentation du projet

L’énoncé demande un livrable final unique au format Word ou PDF comprenant le cas d’utilisation détaillé, le DSS, le diagramme des classes d’affaires, le catalogue tabulaire, les instructions d’utilisation et l’annexe des contributions. Les captures d’écran et le modèle d’annexe sont présents dans `architecture/`; les diagrammes UML et le document final doivent y être ajoutés ou assemblés avant la remise. Ce README décrit le code et son exécution, mais ne remplace pas ce livrable.
