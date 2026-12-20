package borne.simulation;

import borne.api.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Faux back-end en mémoire, pour tester l'interface. */
public class ServiceBorneSimule implements ServiceBorne {
    private final Map<String, String[]> usagers = Map.of(
            "sara123", new String[] {"Sara", "12345"},
            "oscar456", new String[] {"Oscar", "54321"});
    private final Map<String, String[]> catalogue = Map.of(
            "00123456", new String[] {"La peste", "Albert Camus", "Gallimard", "1947", "335"},
            "00789012", new String[] {"Les misérables", "Victor Hugo", "A. Lacroix", "1862", "1488"});
    private final Set<String> empruntes = new HashSet<>();
    private final List<Pret> panier = new ArrayList<>();

    @Override
    public String identifierUsager(String compte, String nip) throws BorneException {
        String[] u = usagers.get(compte);
        if (u == null || !u[1].equals(nip)) {
            throw new BorneException("Numéro de compte ou NIP incorrect. Réessayez.");
        }
        panier.clear();
        return u[0];
    }

    @Override
    public Pret saisirExemplaire(String code) throws BorneException {
        String[] livre = catalogue.get(code);
        if (livre == null) {
            throw new BorneException("Code RFID inconnu : " + code);
        }
        if (empruntes.contains(code) || panier.stream().anyMatch(p -> p.codeRfid().equals(code))) {
            throw new BorneException("Cet exemplaire est déjà emprunté.");
        }
        Pret pret = new Pret(code, livre[0], livre[1], livre[2],
                Integer.parseInt(livre[3]), Integer.parseInt(livre[4]), true, LocalDate.now().plusDays(14));
        panier.add(pret);
        return pret;
    }

    @Override
    public void terminerEmprunt() throws BorneException {
        if (panier.isEmpty()) {
            throw new BorneException("Aucun exemplaire saisi.");
        }
    }

    @Override
    public String choisirRecu(TypeRecu type) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder recu = new StringBuilder("Reçu de prêt\n\n");
        for (Pret p : panier) {
            empruntes.add(p.codeRfid());
            recu.append(p.titre())
                    .append("\n   Édition : ").append(p.edition())
                    .append("\n   Année de parution : ").append(p.anneeParution())
                    .append("\n   Nombre de pages : ").append(p.nombrePages())
                    .append("\n   À retourner le ").append(f.format(p.dateRetour())).append('\n');
        }
        panier.clear();
        return type == TypeRecu.AUCUN ? "" : recu.toString();
    }

    @Override
    public void annuler() {
        panier.clear();
    }
}
