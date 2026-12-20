package borne.affaires;

/**
 * Exemplaire physique d'un {@link Livre}, identifié de façon unique
 * par le code RFID de la puce collée dans le livre.
 * <p>
 * Dans le prototype, la lecture de la puce est simulée par la saisie
 * au clavier du code RFID (8 chiffres).
 *
 * @author Alex Ndayibagira (Rôle 2 — Catalogue et gestion des données)
 */
public class Exemplaire {

    /** Nombre de chiffres d'un code RFID (hypothèse de l'énoncé). */
    public static final int LONGUEUR_RFID = 8;

    private final String rfid;
    private final Livre livre;
    private StatutExemplaire statut;

    /**
     * Constructeur réservé au paquetage : un exemplaire est toujours créé
     * par son livre ({@link Livre#creerExemplaire}).
     */
    Exemplaire(String rfid, Livre livre, StatutExemplaire statut) {
        if (!estRfidValide(rfid)) {
            throw new IllegalArgumentException(
                    "RFID invalide « " + rfid + " » : il faut exactement " + LONGUEUR_RFID + " chiffres.");
        }
        if (livre == null) {
            throw new IllegalArgumentException("Un exemplaire doit appartenir à un livre.");
        }
        this.rfid = rfid.trim();
        this.livre = livre;
        this.statut = (statut == null) ? StatutExemplaire.DISPONIBLE : statut;
    }

    /**
     * Vérifie le format d'un code RFID (exactement 8 chiffres).
     * La couche de présentation peut l'appeler avant de chercher
     * l'exemplaire, pour afficher un message d'erreur de saisie.
     *
     * @param rfid code saisi
     * @return {@code true} si le code a le bon format
     */
    public static boolean estRfidValide(String rfid) {
        return rfid != null && rfid.trim().matches("\\d{" + LONGUEUR_RFID + "}");
    }

    /** @return {@code true} si l'exemplaire peut être emprunté */
    public boolean estDisponible() {
        return statut == StatutExemplaire.DISPONIBLE;
    }

    /**
     * Marque l'exemplaire comme emprunté (appelé lors de la saisie d'un emprunt).
     *
     * @throws IllegalStateException si l'exemplaire est déjà emprunté
     */
    public void marquerEmprunte() {
        if (!estDisponible()) {
            throw new IllegalStateException("L'exemplaire " + rfid + " est déjà emprunté.");
        }
        statut = StatutExemplaire.EMPRUNTE;
    }

    /** Remet l'exemplaire en rayon (retour, ou annulation d'un emprunt). */
    public void marquerDisponible() {
        statut = StatutExemplaire.DISPONIBLE;
    }

    public String getRfid() { return rfid; }
    public Livre getLivre() { return livre; }
    public StatutExemplaire getStatut() { return statut; }

    /** Raccourci pratique pour l'affichage à la borne. */
    public String getTitre() { return livre.getTitre(); }

    @Override
    public String toString() {
        return "[" + rfid + "] " + livre.getTitre() + " — " + livre.getAuteur() + " (" + statut + ")";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Exemplaire && ((Exemplaire) o).rfid.equals(rfid);
    }

    @Override
    public int hashCode() {
        return rfid.hashCode();
    }
}
