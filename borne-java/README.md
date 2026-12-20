# Borne de prêt en libre-service

Application Java de démonstration pour le projet **INF1163 - Modélisation et conception orientée objet** (Université du Québec en Outaouais).

Cette première version permet à un usager de s'identifier, de saisir des exemplaires de livres par leur code RFID, de visualiser les prêts proposés et de choisir un type de reçu. La lecture RFID est simulée : l'usager saisit directement un code numérique.

## Fonctionnalités

- Identification avec un numéro de compte et un NIP de cinq chiffres.
- Saisie manuelle d'un code RFID de huit chiffres.
- Vérification du compte, du NIP, du code RFID et de l'exemplaire.
- Affichage des titres, auteurs, éditions, années de parution, nombres de pages, disponibilités et dates de retour.
- Retour à l'étape de saisie avant l'enregistrement définitif.
- Annulation d'un emprunt sans modification du registre des emprunts.
- Choix du reçu imprimé, du reçu par courriel ou de l'absence de reçu.
- Séparation de l'interface graphique, du contrat applicatif et du serveur simulé.

## Comptes disponibles

| Numéro de compte | NIP | Nom |
|---|---:|---|
| `sara123` | `12345` | Sara |
| `oscar456` | `54321` | Oscar |

## Catalogue de livres

L'application charge le catalogue depuis [`donnees/catalogue.xlsx`](./donnees/catalogue.xlsx) au démarrage. Le classeur contient les RFID, titres, auteurs, éditions, dates de parution, nombres de pages et statuts des exemplaires. Le fichier est également inclus dans le JAR, de sorte que le catalogue reste disponible même si l'application est lancée depuis un autre dossier.

`ServiceBorneSimule` conserve deux livres de démonstration codés en dur, mais la classe `Main` utilise le catalogue Excel via `GestionDonnees.creerBorne()`.

## Utilisation

1. Lancer l'application.
2. Entrer un numéro de compte et son NIP.
3. Saisir un code RFID de huit chiffres pour ajouter un exemplaire.
4. Ajouter les autres exemplaires sur la tablette simulée.
5. Cliquer sur **Terminer**.
6. Choisir un reçu imprimé, un reçu par courriel ou aucun reçu.
7. Utiliser **Revenir en arrière** pour modifier les documents avant l'enregistrement ou **Annuler** pour abandonner la session.

Un code déjà emprunté ou déjà présent dans le panier courant est refusé.

## Structure du projet

```text
src/
  borne/
    Main.java                   Point d'entrée de l'application
    affaires/                   Modèle et logique d'affaires
    api/
      BorneException.java       Erreur fonctionnelle affichée à l'usager
      Pret.java                 Données d'un prêt
      ServiceBorne.java         Contrat des événements-système
      TypeRecu.java             Types de reçu disponibles
    presentation/
      FenetreBorne.java         Interface graphique Swing
    simulation/
      ServiceBorneSimule.java   Catalogue, usagers et logique simulée
  borne-demo.jar                Distribution actuelle du projet
architecture/
  demo/                         Ressources de démonstration
  diagrammes/                   Emplacement prévu pour les diagrammes UML
```

La classe `Main` branche actuellement `GestionDonnees.creerBorne()`, qui charge le catalogue et les usagers depuis les classeurs Excel.

## Prérequis

- Java Development Kit (JDK) 17 ou plus récent.
- Eclipse IDE for Java Developers ou Visual Studio Code avec l'extension Java.
- Aucune librairie externe n'est utilisée.

## Compilation et exécution

### Dans Eclipse

1. Importer le dossier racine du projet comme projet Java.
2. Vérifier que `src` est configuré comme dossier des sources.
3. Exécuter la classe `borne.Main`.

### Dans VS Code

1. Ouvrir le dossier racine dans VS Code.
2. Attendre la détection du projet Java.
3. Ouvrir `src/borne/Main.java`, puis choisir **Run Java**.

### Avec le terminal

Depuis la racine du projet :

```powershell
New-Item -ItemType Directory -Force bin | Out-Null
javac -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
java -cp bin borne.Main
```

Pour générer un fichier JAR exécutable :

```powershell
jar --create --file src/borne-demo.jar --main-class borne.Main -C bin . -C . donnees
java -jar src/borne-demo.jar
```

La commande inclut les sources de données Excel dans le JAR. Le JAR se trouve dans `src/borne-demo.jar`.

## Livrables du projet

Le livrable final doit réunir :

- le cas d'utilisation **Emprunter documents** au format détaillé, sur deux colonnes;
- le diagramme DSS UML identifiant les événements-système;
- le diagramme de classes de la couche d'affaires;
- le catalogue tabulaire des livres;
- le code source Java documenté;
- le fichier JAR de l'application;
- les instructions de compilation, d'exécution et d'utilisation;
- une annexe mentionnant la contribution de chaque membre de l'équipe.

