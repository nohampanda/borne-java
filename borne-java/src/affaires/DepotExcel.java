package borne.affaires;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Charge le catalogue et les usagers depuis deux classeurs Excel :
 * <ul>
 *   <li>{@value #FICHIER_CATALOGUE} : une ligne par <em>exemplaire</em>, colonnes
 *       RFID, Titre, Auteur, Edition, Date parution, Nombre pages, Statut (facultative) ;</li>
 *   <li>{@value #FICHIER_USAGERS} : colonnes NumeroCompte, NIP, Prenom, Nom, Courriel.</li>
 * </ul>
 * La première ligne de chaque feuille contient les en-têtes. Les colonnes sont
 * retrouvées par leur nom (l'ordre, la casse et les accents n'ont pas d'importance).
 * Plusieurs lignes ayant le même titre, auteur, édition et année sont regroupées
 * en un seul {@link Livre} qui possède plusieurs exemplaires.
 * <p>
 * <strong>Où sont cherchés les fichiers ?</strong> D'abord dans le dossier donné au
 * constructeur (par défaut {@code donnees/} dans le répertoire courant), ce qui
 * permet de les modifier sans recompiler. S'ils n'y sont pas, on utilise la copie
 * incluse dans le jar (ressource {@code /donnees/...}).
 *
 * @author Alex Ndayibagira (Rôle 2 — Catalogue et gestion des données)
 */
public class DepotExcel implements DepotDonnees {

    public static final String FICHIER_CATALOGUE = "catalogue.xlsx";
    public static final String FICHIER_USAGERS = "usagers.xlsx";
    private static final String DOSSIER_RESSOURCES = "/donnees/";

    /** Nombre de chiffres d'un NIP (hypothèse de l'énoncé). */
    public static final int LONGUEUR_NIP = 5;

    private final Path dossier;

    /**
     * Cherche les fichiers dans un dossier {@code donnees/} : à partir du dossier
     * d'exécution ({@code donnees/}, {@code borne-java/donnees/} ou {@code ../donnees/},
     * selon qu'on lance depuis le projet, la racine du dépôt ou {@code bin/}),
     * sinon dans le jar.
     */
    public DepotExcel() {
        this(premierDossierExistant("donnees", "borne-java/donnees", "../donnees"));
    }

    private static Path premierDossierExistant(String... candidats) {
        for (String c : candidats) {
            Path p = Paths.get(c);
            if (Files.isDirectory(p)) {
                return p;
            }
        }
        return Paths.get(candidats[0]);
    }

    /** @param dossier dossier contenant catalogue.xlsx et usagers.xlsx */
    public DepotExcel(Path dossier) {
        this.dossier = dossier;
    }

    @Override
    public CatalogueLivres chargerCatalogue() throws ChargementDonneesException {
        List<LecteurXlsx.Ligne> lignes = lire(FICHIER_CATALOGUE);
        Map<String, Integer> col = colonnes(lignes, FICHIER_CATALOGUE,
                "rfid", "titre", "auteur", "edition", "dateparution", "nombrepages");
        Integer colStatut = indiceFacultatif(lignes.get(0), "statut");

        CatalogueLivres catalogue = new CatalogueLivres();
        for (LecteurXlsx.Ligne l : lignes.subList(1, lignes.size())) {
            try {
                Livre livre = catalogue.ajouterLivre(
                        l.cellule(col.get("titre")),
                        l.cellule(col.get("auteur")),
                        l.cellule(col.get("edition")),
                        entier(l.cellule(col.get("dateparution")), "Date parution"),
                        entier(l.cellule(col.get("nombrepages")), "Nombre pages"));
                StatutExemplaire statut = StatutExemplaire.depuisTexte(
                        colStatut == null ? "" : l.cellule(colStatut));
                catalogue.ajouterExemplaire(livre, l.cellule(col.get("rfid")), statut);
            } catch (IllegalArgumentException e) {
                throw erreurLigne(FICHIER_CATALOGUE, l, e);
            }
        }
        if (catalogue.nombreExemplaires() == 0) {
            throw new ChargementDonneesException(FICHIER_CATALOGUE + " ne contient aucun exemplaire.");
        }
        return catalogue;
    }

    @Override
    public RegistreUsagers chargerUsagers() throws ChargementDonneesException {
        List<LecteurXlsx.Ligne> lignes = lire(FICHIER_USAGERS);
        Map<String, Integer> col = colonnes(lignes, FICHIER_USAGERS, "numerocompte", "nip", "prenom");
        Integer colNom = indiceFacultatif(lignes.get(0), "nom");
        Integer colCourriel = indiceFacultatif(lignes.get(0), "courriel");

        RegistreUsagers registre = new RegistreUsagers();
        Set<String> comptes = new HashSet<>();
        Set<String> nips = new HashSet<>();
        for (LecteurXlsx.Ligne l : lignes.subList(1, lignes.size())) {
            try {
                String compte = l.cellule(col.get("numerocompte")).trim();
                String nip = l.cellule(col.get("nip")).trim();
                if (compte.isEmpty()) {
                    throw new IllegalArgumentException("Le numéro de compte est obligatoire.");
                }
                if (!nip.matches("\\d{" + LONGUEUR_NIP + "}")) {
                    throw new IllegalArgumentException("NIP invalide pour " + compte
                            + " : il faut exactement " + LONGUEUR_NIP + " chiffres.");
                }
                if (!comptes.add(compte)) {
                    throw new IllegalArgumentException("Numéro de compte en double : " + compte);
                }
                if (!nips.add(nip)) {
                    throw new IllegalArgumentException("NIP en double (l'énoncé exige des NIP uniques).");
                }
                registre.ajouterUsager(new Usager(compte, nip,
                        l.cellule(col.get("prenom")).trim(),
                        colNom == null ? "" : l.cellule(colNom).trim(),
                        colCourriel == null ? "" : l.cellule(colCourriel).trim()));
            } catch (IllegalArgumentException e) {
                throw erreurLigne(FICHIER_USAGERS, l, e);
            }
        }
        if (comptes.isEmpty()) {
            throw new ChargementDonneesException(FICHIER_USAGERS + " ne contient aucun usager.");
        }
        return registre;
    }

    /* ------------------------------------------------------------------ */

    /** Ouvre le fichier (dossier externe, sinon ressource du jar) et lit sa 1re feuille. */
    private List<LecteurXlsx.Ligne> lire(String nomFichier) throws ChargementDonneesException {
        Path externe = dossier.resolve(nomFichier);
        try (InputStream flux = Files.isRegularFile(externe)
                ? Files.newInputStream(externe)
                : DepotExcel.class.getResourceAsStream(DOSSIER_RESSOURCES + nomFichier)) {
            if (flux == null) {
                throw new ChargementDonneesException("Fichier introuvable : " + nomFichier
                        + " (ni dans " + dossier.toAbsolutePath() + ", ni dans le jar).");
            }
            List<LecteurXlsx.Ligne> lignes = LecteurXlsx.lirePremiereFeuille(flux);
            if (lignes.isEmpty()) {
                throw new ChargementDonneesException(nomFichier + " est vide.");
            }
            return lignes;
        } catch (IOException e) {
            throw new ChargementDonneesException("Impossible de lire " + nomFichier + " : " + e.getMessage(), e);
        }
    }

    /** Associe chaque colonne obligatoire à son indice, à partir de la ligne d'en-tête. */
    private static Map<String, Integer> colonnes(List<LecteurXlsx.Ligne> lignes, String fichier, String... obligatoires)
            throws ChargementDonneesException {
        Map<String, Integer> indices = new HashMap<>();
        for (String nom : obligatoires) {
            Integer i = indiceFacultatif(lignes.get(0), nom);
            if (i == null) {
                throw new ChargementDonneesException(fichier + " : colonne « " + nom
                        + " » absente de la ligne d'en-tête.");
            }
            indices.put(nom, i);
        }
        return indices;
    }

    private static Integer indiceFacultatif(LecteurXlsx.Ligne entete, String nomNormalise) {
        for (int i = 0; i < entete.taille(); i++) {
            if (normaliser(entete.cellule(i)).equals(nomNormalise)) {
                return i;
            }
        }
        return null;
    }

    /** « Date parution » → « dateparution », « Édition » → « edition ». */
    private static String normaliser(String s) {
        String sansAccents = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    private static int entier(String texte, String champ) {
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("« " + champ + " » doit être un nombre entier (valeur : « "
                    + texte + " »).");
        }
    }

    private static ChargementDonneesException erreurLigne(String fichier, LecteurXlsx.Ligne l, IllegalArgumentException e) {
        return new ChargementDonneesException(fichier + ", ligne " + l.getNumero() + " : " + e.getMessage(), e);
    }
}
