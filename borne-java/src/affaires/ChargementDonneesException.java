package borne.affaires;

/**
 * Erreur levée quand un fichier de données est introuvable, illisible
 * ou contient une valeur invalide. Le message indique le fichier et,
 * si possible, le numéro de ligne fautive (tel qu'affiché dans Excel).
 *
 * @author Alex Ndayibagira (Rôle 2 — Catalogue et gestion des données)
 */
public class ChargementDonneesException extends Exception {

    private static final long serialVersionUID = 1L;

    public ChargementDonneesException(String message) {
        super(message);
    }

    public ChargementDonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}
