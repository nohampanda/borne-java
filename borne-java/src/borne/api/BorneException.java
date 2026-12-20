package borne.api;

/** Erreur dont le message est affiché tel quel à l'usager. */
public class BorneException extends Exception {
    private static final long serialVersionUID = 1L;

    public BorneException(String message) {
        super(message);
    }
}
