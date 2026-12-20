package borne.affaires;

/**
 * Usager de la bibliothèque.
 */
public class Usager {

    private final String numeroCompte;
    private final String nip;
    private final String prenom;
    private final String nom;
    private final String courriel;

    public Usager(String numeroCompte, String nip, String prenom, String nom, String courriel) {
        this.numeroCompte = numeroCompte;
        this.nip = nip;
        this.prenom = prenom;
        this.nom = nom;
        this.courriel = courriel;
    }

    /**
     * Vérifie le NIP saisi.
     * @return true si le NIP est correct
     */
    public boolean verifierNip(String nipSaisi) {
        return nip.equals(nipSaisi);
    }

    public String getNumeroCompte() {
        return numeroCompte;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNom() {
        return nom;
    }

    public String getCourriel() {
        return courriel;
    }
}
