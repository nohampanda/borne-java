package borne.affaires;

import java.util.HashMap;
import java.util.Map;

/**
 * Registre des usagers, indexé par numéro de compte.
 */
public class RegistreUsagers {

    private final Map<String, Usager> usagers = new HashMap<>();

    public void ajouterUsager(Usager u) {
        usagers.put(u.getNumeroCompte(), u);
    }

    /**
     * @return l'usager, ou null si le compte est inconnu
     */
    public Usager trouverUsager(String compte) {
        return usagers.get(compte);
    }
}
