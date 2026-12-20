package borne.affaires;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Description d'un livre du catalogue (titre, auteur, édition, année, pages).
 * <p>
 * Un livre est une <em>description</em> : il peut avoir plusieurs
 * exemplaires physiques, chacun identifié par sa propre puce RFID.
 * C'est l'équivalent de {@code ProductDescription} dans NextGen POS,
 * mais sans « lignes de livres », puisque chaque exemplaire est unique
 * et saisi séparément.
 * <p>
 * Patron GRASP Créateur : le livre contient ses exemplaires, c'est donc lui
 * qui les crée ({@link #creerExemplaire(String, StatutExemplaire)}).
 *
 * @author Alex Ndayibagira (Rôle 2 — Catalogue et gestion des données)
 */
public class Livre {

    private final String titre;
    private final String auteur;
    private final String edition;
    private final int anneeParution;
    private final int nombrePages;
    private final List<Exemplaire> exemplaires = new ArrayList<>();

    /**
     * @param titre         titre du livre (obligatoire)
     * @param auteur        auteur (obligatoire)
     * @param edition       maison d'édition ou collection (obligatoire)
     * @param anneeParution année de parution de cette édition
     * @param nombrePages   nombre de pages (&gt; 0)
     * @throws IllegalArgumentException si une valeur est invalide
     */
    public Livre(String titre, String auteur, String edition, int anneeParution, int nombrePages) {
        this.titre = exiger(titre, "titre");
        this.auteur = exiger(auteur, "auteur");
        this.edition = exiger(edition, "édition");
        if (nombrePages <= 0) {
            throw new IllegalArgumentException("Le nombre de pages doit être positif : " + nombrePages);
        }
        this.anneeParution = anneeParution;
        this.nombrePages = nombrePages;
    }

    /**
     * Crée un nouvel exemplaire de ce livre et l'ajoute à sa liste.
     * <p>
     * Le contrôle d'unicité du RFID dans toute la bibliothèque est fait par
     * {@link CatalogueLivres}, qui est le seul à appeler cette méthode.
     *
     * @param rfid   code RFID de 8 chiffres
     * @param statut statut initial de l'exemplaire
     * @return l'exemplaire créé
     */
    Exemplaire creerExemplaire(String rfid, StatutExemplaire statut) {
        Exemplaire e = new Exemplaire(rfid, this, statut);
        exemplaires.add(e);
        return e;
    }

    /**
     * Clé qui identifie un livre de façon unique dans le catalogue :
     * deux lignes du fichier ayant même titre, auteur, édition et année
     * sont deux exemplaires du même livre.
     *
     * @return la clé normalisée (insensible à la casse et aux espaces superflus)
     */
    public String getCle() {
        return cle(titre, auteur, edition, anneeParution);
    }

    /** Calcule la clé d'un livre sans avoir à créer l'objet. */
    static String cle(String titre, String auteur, String edition, int annee) {
        return normaliser(titre) + "|" + normaliser(auteur) + "|" + normaliser(edition) + "|" + annee;
    }

    /** @return le nombre d'exemplaires actuellement disponibles */
    public int nombreExemplairesDisponibles() {
        int n = 0;
        for (Exemplaire e : exemplaires) {
            if (e.estDisponible()) {
                n++;
            }
        }
        return n;
    }

    public String getTitre() { return titre; }
    public String getAuteur() { return auteur; }
    public String getEdition() { return edition; }
    public int getAnneeParution() { return anneeParution; }
    public int getNombrePages() { return nombrePages; }

    /** @return la liste (non modifiable) des exemplaires de ce livre */
    public List<Exemplaire> getExemplaires() {
        return Collections.unmodifiableList(exemplaires);
    }

    @Override
    public String toString() {
        return titre + " — " + auteur + " (" + edition + ", " + anneeParution + ", " + nombrePages + " p.)";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Livre && ((Livre) o).getCle().equals(getCle());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getCle());
    }

    private static String exiger(String valeur, String nomChamp) {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new IllegalArgumentException("Le champ « " + nomChamp + " » est obligatoire.");
        }
        return valeur.trim();
    }

    private static String normaliser(String s) {
        return s.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}
