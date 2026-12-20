package borne.affaires;

/**
 * Source des données persistantes de la borne.
 * <p>
 * GRASP « Protection des variations » : la couche d'affaires ne dépend que
 * de cette interface. Le prototype utilise des fichiers Excel
 * ({@link DepotExcel}) ; une implémentation SQLite pourrait la remplacer
 * sans toucher au reste du code.
 *
 * @author Alex Ndayibagira (Rôle 2 — Catalogue et gestion des données)
 */
public interface DepotDonnees {

    /**
     * Charge le catalogue complet (livres et exemplaires).
     *
     * @return le catalogue rempli
     * @throws ChargementDonneesException si la source est absente ou invalide
     */
    CatalogueLivres chargerCatalogue() throws ChargementDonneesException;

    /**
     * Charge les usagers de la bibliothèque.
     *
     * @return le registre rempli
     * @throws ChargementDonneesException si la source est absente ou invalide
     */
    RegistreUsagers chargerUsagers() throws ChargementDonneesException;
}
