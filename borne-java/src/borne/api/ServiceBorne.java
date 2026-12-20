package borne.api;

/** Contrat entre l'interface et la couche d'affaires (évènements-système du DSS). */
public interface ServiceBorne {

    /** Ouvre une session. @return le nom à afficher de l'usager. */
    String identifierUsager(String numeroCompte, String nip) throws BorneException;

    /** Ajoute un exemplaire à l'emprunt en cours (code RFID de 8 chiffres). */
    Pret saisirExemplaire(String codeRfid) throws BorneException;

    /** Fin de la saisie. Ne doit rien rendre définitif : l'usager peut encore revenir en arrière. */
    void terminerEmprunt() throws BorneException;

    /** Enregistre les prêts, ferme la session et retourne le texte du reçu (vide si AUCUN). */
    String choisirRecu(TypeRecu type) throws BorneException;

    /** Abandonne la session sans rien enregistrer. Sans effet s'il n'y a pas de session. */
    void annuler();
}
