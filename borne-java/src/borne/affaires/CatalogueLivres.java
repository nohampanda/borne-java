package borne.affaires;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Catalogue de la bibliothèque : tous les livres et tous leurs exemplaires.
 * <p>
 * Équivalent de {@code ProductCatalog} dans NextGen POS. Il est rempli une
 * seule fois au démarrage du système (par un {@code DepotDonnees}) et permet
 * ensuite de retrouver un exemplaire à partir de son code RFID en temps
 * constant (table de hachage).
 *
 * @author Alex Ndayibagira (Rôle 2 — Catalogue et gestion des données)
 */
public class CatalogueLivres {

    /** Livres indexés par leur clé (titre|auteur|édition|année), dans l'ordre d'ajout. */
    private final Map<String, Livre> livres = new LinkedHashMap<>();

    /** Exemplaires indexés par leur RFID, dans l'ordre d'ajout. */
    private final Map<String, Exemplaire> exemplairesParRfid = new LinkedHashMap<>();

    /**
     * Ajoute un livre au catalogue, ou renvoie celui qui existe déjà
     * s'il a le même titre, auteur, édition et année.
     *
     * @return le livre (nouveau ou existant)
     */
    public Livre ajouterLivre(String titre, String auteur, String edition, int anneeParution, int nombrePages) {
        String cle = Livre.cle(titre, auteur, edition, anneeParution);
        Livre existant = livres.get(cle);
        if (existant != null) {
            if (existant.getNombrePages() != nombrePages) {
                throw new IllegalArgumentException("Nombre de pages incohérent pour « " + titre
                        + " » : " + existant.getNombrePages() + " et " + nombrePages + ".");
            }
            return existant;
        }
        Livre livre = new Livre(titre, auteur, edition, anneeParution, nombrePages);
        livres.put(cle, livre);
        return livre;
    }

    /**
     * Crée un exemplaire du livre donné et l'enregistre sous son RFID.
     *
     * @param livre  livre déjà présent dans ce catalogue
     * @param rfid   code RFID de 8 chiffres, unique dans la bibliothèque
     * @param statut statut initial
     * @return l'exemplaire créé
     * @throws IllegalArgumentException si le RFID est mal formé ou déjà utilisé,
     *                                  ou si le livre n'appartient pas au catalogue
     */
    public Exemplaire ajouterExemplaire(Livre livre, String rfid, StatutExemplaire statut) {
        if (livre == null || livres.get(livre.getCle()) != livre) {
            throw new IllegalArgumentException("Le livre doit d'abord être ajouté au catalogue.");
        }
        if (!Exemplaire.estRfidValide(rfid)) {
            throw new IllegalArgumentException(
                    "RFID invalide « " + rfid + " » : il faut exactement " + Exemplaire.LONGUEUR_RFID + " chiffres.");
        }
        String cle = rfid.trim();
        if (exemplairesParRfid.containsKey(cle)) {
            throw new IllegalArgumentException("Le RFID " + cle + " est déjà attribué à « "
                    + exemplairesParRfid.get(cle).getTitre() + " ».");
        }
        Exemplaire e = livre.creerExemplaire(cle, statut);
        exemplairesParRfid.put(cle, e);
        return e;
    }

    /**
     * Retrouve un exemplaire grâce au code RFID lu (ou saisi) à la borne.
     * C'est l'opération appelée pour chaque exemplaire déposé sur la tablette.
     *
     * @param rfid code RFID (les espaces autour sont ignorés)
     * @return l'exemplaire, ou {@code null} si aucun exemplaire ne porte ce code
     */
    public Exemplaire trouverExemplaire(String rfid) {
        if (rfid == null) {
            return null;
        }
        return exemplairesParRfid.get(rfid.trim());
    }

    /** @return {@code true} si un exemplaire porte ce RFID */
    public boolean contientExemplaire(String rfid) {
        return trouverExemplaire(rfid) != null;
    }

    /** @return tous les livres (non modifiable), dans l'ordre du fichier */
    public Collection<Livre> getLivres() {
        return Collections.unmodifiableCollection(livres.values());
    }

    /** @return tous les exemplaires (non modifiable), dans l'ordre du fichier */
    public Collection<Exemplaire> getExemplaires() {
        return Collections.unmodifiableCollection(exemplairesParRfid.values());
    }

    public int nombreLivres() { return livres.size(); }

    public int nombreExemplaires() { return exemplairesParRfid.size(); }
}
