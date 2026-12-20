package borne.affaires;

/**
 * État d'un exemplaire physique dans la bibliothèque.
 *
 * @author Alex Ndayibagira (Rôle 2 — Catalogue et gestion des données)
 */
public enum StatutExemplaire {

    /** L'exemplaire est sur les rayons et peut être emprunté. */
    DISPONIBLE,

    /** L'exemplaire est déjà prêté à un usager. */
    EMPRUNTE;

    /**
     * Convertit le texte lu dans un fichier en statut.
     * Une cellule vide donne {@link #DISPONIBLE}. La casse et les accents
     * sont ignorés (« Emprunté » et « EMPRUNTE » sont acceptés).
     *
     * @param texte valeur lue dans le fichier
     * @return le statut correspondant
     * @throws IllegalArgumentException si le texte ne correspond à aucun statut
     */
    public static StatutExemplaire depuisTexte(String texte) {
        if (texte == null || texte.trim().isEmpty()) {
            return DISPONIBLE;
        }
        String t = texte.trim().toUpperCase()
                .replace('É', 'E').replace('È', 'E').replace('Ê', 'E');
        for (StatutExemplaire s : values()) {
            if (s.name().equals(t)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Statut inconnu : « " + texte + " »");
    }
}
