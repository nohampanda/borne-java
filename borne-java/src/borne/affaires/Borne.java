package borne.affaires;

import borne.api.BorneException;
import borne.api.Pret;
import borne.api.ServiceBorne;
import borne.api.TypeRecu;

/**
 * Contrôleur de la borne : reçoit les événements-système du cas « Emprunter documents ».
 */
public class Borne implements ServiceBorne {

    private final RegistreUsagers registre;
    private final CatalogueLivres catalogue;
    private Emprunt empruntCourant;

    public Borne(RegistreUsagers registre, CatalogueLivres catalogue) {
        this.registre = registre;
        this.catalogue = catalogue;
    }

    /**
     * Identifie l'usager et ouvre une session d'emprunt.
     * @return le prénom de l'usager
     */
    @Override
    public String identifierUsager(String numeroCompte, String nip) throws BorneException {
        Usager u = registre.trouverUsager(numeroCompte);
        if (u == null || !u.verifierNip(nip)) {
            throw new BorneException("Numéro de compte ou NIP incorrect. Réessayez.");
        }
        empruntCourant = new Emprunt(u);
        return u.getPrenom();
    }

    /**
     * Ajoute à l'emprunt l'exemplaire correspondant au RFID saisi.
     */
    @Override
    public Pret saisirExemplaire(String codeRfid) throws BorneException {
        verifierSession();
        if (codeRfid == null || !codeRfid.matches("\\d{8}")) {
            throw new BorneException("Format invalide : un RFID contient 8 chiffres.");
        }
        Exemplaire e = catalogue.trouverExemplaire(codeRfid);
        if (e == null) {
            throw new BorneException("Code RFID inconnu : " + codeRfid);
        }
        if (!e.estDisponible()) {
            throw new BorneException("Cet exemplaire est déjà emprunté.");
        }
        empruntCourant.ajouterExemplaire(e);
        Livre l = e.getLivre();
        return new Pret(e.getRfid(), l.getTitre(), l.getAuteur(), l.getEdition(),
                l.getAnneeParution(), l.getNombrePages(), e.estDisponible(), empruntCourant.getDateRetour());
    }

    /**
     * Termine la saisie. Rien n'est enregistré à cette étape.
     */
    @Override
    public void terminerEmprunt() throws BorneException {
        verifierSession();
        if (empruntCourant.getNbExemplaires() == 0) {
            throw new BorneException("Aucun exemplaire saisi.");
        }
    }

    /**
     * Confirme l'emprunt, produit le reçu et termine la session.
     * @return le texte du reçu, ou une chaîne vide si aucun reçu n'est demandé
     */
    @Override
    public String choisirRecu(TypeRecu type) throws BorneException {
        verifierSession();
        empruntCourant.setTypeRecu(type);
        empruntCourant.confirmer();
        String recu = (type == TypeRecu.AUCUN) ? "" : empruntCourant.genererRecu();
        empruntCourant = null;
        return recu;
    }

    /**
     * Abandonne l'emprunt en cours sans modifier le catalogue.
     */
    @Override
    public void annuler() {
        empruntCourant = null;
    }

    /**
     * @return l'emprunt en cours, ou null si aucune session n'est ouverte
     */
    public Emprunt getEmpruntCourant() {
        return empruntCourant;
    }

    private void verifierSession() throws BorneException {
        if (empruntCourant == null) {
            throw new BorneException("Aucune session ouverte.");
        }
    }
}
