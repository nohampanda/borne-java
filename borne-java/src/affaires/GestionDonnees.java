package borne.affaires;

/**
 * INF1163 — Borne de prêt en libre-service (Groupe 11)
 * Rôle 2 — Catalogue et gestion des données — Alex Ndayibagira
 * <p>
 * Point d'entrée des données (Rôle 2). Les classes du Rôle 2, dans le paquetage
 * {@code borne.affaires}, sont :
 * <ul>
 *   <li>couche d'affaires : {@link StatutExemplaire}, {@link Livre}, {@link Exemplaire},
 *       {@link CatalogueLivres} ;</li>
 *   <li>chargement des données : {@link ChargementDonneesException}, {@link DepotDonnees},
 *       {@link LecteurXlsx}, {@link DepotExcel} ;</li>
 *   <li>démonstration et tests : {@link DemoCatalogue}, {@link TestDonnees}.</li>
 * </ul>
 * {@code Usager}, {@code RegistreUsagers}, {@code Emprunt} et {@code Borne} sont fournis
 * par le Rôle 1 ; le Rôle 2 les remplit à partir de {@code donnees/catalogue.xlsx}
 * et {@code donnees/usagers.xlsx}.
 * <p>
 * Démarrage du système (inspiré de NextGen POS) : {@code Main} appelle
 * {@link #creerBorne()}, qui charge le catalogue et les usagers, puis crée la borne.
 */
public class GestionDonnees {

    private GestionDonnees() {
    }

    /**
     * Charge les fichiers de données et crée le contrôleur de la borne.
     * À utiliser dans {@code Main} :
     * {@code ServiceBorne service = GestionDonnees.creerBorne();}
     *
     * @return la borne prête à recevoir les événements-système
     * @throws IllegalStateException si un fichier de données est absent ou invalide
     *                               (le message indique le fichier et la ligne)
     */
    public static Borne creerBorne() {
        DepotDonnees depot = new DepotExcel();
        try {
            CatalogueLivres catalogue = depot.chargerCatalogue();
            RegistreUsagers usagers = depot.chargerUsagers();
            return new Borne(usagers, catalogue);
        } catch (ChargementDonneesException e) {
            throw new IllegalStateException("Démarrage impossible : " + e.getMessage(), e);
        }
    }

    /**
     * Sert à tester le Rôle 2 seul : sans argument, lance la démonstration
     * en console ; avec l'argument {@code test}, lance les tests.
     */
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equalsIgnoreCase("test")) {
            TestDonnees.main(args);
        } else {
            DemoCatalogue.main(args);
        }
    }
}
