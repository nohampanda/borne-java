package borne.affaires;

import java.util.Scanner;

/**
 * Petite démonstration en console du Rôle 2 : charge les fichiers Excel,
 * affiche le catalogue et les usagers, puis simule la lecture RFID
 * (on tape le code, la borne affiche l'exemplaire trouvé).
 *
 * @author Alex Ndayibagira (Rôle 2 — Catalogue et gestion des données)
 */
public class DemoCatalogue {

    public static void main(String[] args) {
        DepotDonnees depot = new DepotExcel();
        CatalogueLivres catalogue;
        RegistreUsagers usagers;
        try {
            catalogue = depot.chargerCatalogue();
            usagers = depot.chargerUsagers();
        } catch (ChargementDonneesException e) {
            System.err.println("Erreur au démarrage : " + e.getMessage());
            return;
        }

        System.out.println("=== Catalogue : " + catalogue.nombreLivres() + " livres, "
                + catalogue.nombreExemplaires() + " exemplaires ===");
        for (Livre l : catalogue.getLivres()) {
            System.out.println("- " + l + "  [" + l.nombreExemplairesDisponibles() + "/"
                    + l.getExemplaires().size() + " disponibles]");
            for (Exemplaire e : l.getExemplaires()) {
                System.out.println("    RFID " + e.getRfid() + " : " + e.getStatut());
            }
        }
        System.out.println();
        System.out.println("=== Usagers de test ===");
        for (String compte : new String[] {"sara123", "oscar456"}) {
            Usager u = usagers.trouverUsager(compte);
            System.out.println("- " + compte + " : "
                    + (u == null ? "INTROUVABLE" : u.getPrenom() + " " + u.getNom() + " " + u.getCourriel()));
        }

        System.out.println("Simulation de la lecture RFID (ligne vide pour quitter).");
        Scanner clavier = new Scanner(System.in);
        while (true) {
            System.out.print("RFID > ");
            if (!clavier.hasNextLine()) {
                break;
            }
            String saisie = clavier.nextLine().trim();
            if (saisie.isEmpty()) {
                break;
            }
            if (!Exemplaire.estRfidValide(saisie)) {
                System.out.println("  Code invalide : un RFID contient exactement 8 chiffres.");
                continue;
            }
            Exemplaire e = catalogue.trouverExemplaire(saisie);
            if (e == null) {
                System.out.println("  RFID inconnu : aucun exemplaire ne porte ce code.");
            } else if (!e.estDisponible()) {
                System.out.println("  « " + e.getTitre() + " » : cet exemplaire est déjà emprunté.");
            } else {
                System.out.println("  Trouvé : " + e.getLivre());
            }
        }
        System.out.println("Fin de la démonstration.");
    }
}
