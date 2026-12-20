package borne.affaires;

import borne.api.BorneException;
import borne.api.Pret;
import borne.api.TypeRecu;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Tests du Rôle 2, sans librairie externe (pas besoin de JUnit) :
 * lancer {@code main} ; chaque vérification affiche OK ou ÉCHEC.
 *
 * @author Alex Ndayibagira (Rôle 2 — Catalogue et gestion des données)
 */
public class TestDonnees {

    private static int reussis = 0;
    private static int echecs = 0;

    public static void main(String[] args) throws Exception {
        // 1. Vrais fichiers du projet
        DepotExcel depot = new DepotExcel();
        CatalogueLivres cat = depot.chargerCatalogue();
        RegistreUsagers reg = depot.chargerUsagers();

        verifier("10 livres chargés", cat.nombreLivres() == 10);
        verifier("14 exemplaires chargés", cat.nombreExemplaires() == 14);

        Exemplaire peste = cat.trouverExemplaire("10000001");
        verifier("RFID 10000001 → La peste", peste != null && peste.getTitre().equals("La peste"));
        verifier("La peste a 2 exemplaires", peste != null && peste.getLivre().getExemplaires().size() == 2);
        verifier("Les 2 exemplaires partagent le même Livre",
                cat.trouverExemplaire("10000002").getLivre() == peste.getLivre());

        Exemplaire prince = cat.trouverExemplaire("  10000005 ");
        verifier("Espaces ignorés à la saisie", prince != null && prince.getTitre().equals("Le Petit Prince"));
        verifier("Le Petit Prince : 2 disponibles sur 3",
                prince.getLivre().nombreExemplairesDisponibles() == 2);
        verifier("10000007 est déjà emprunté", !cat.trouverExemplaire("10000007").estDisponible());
        verifier("RFID inconnu → null", cat.trouverExemplaire("99999999") == null);
        verifier("RFID null → null", cat.trouverExemplaire(null) == null);

        verifier("Format : 8 chiffres valide", Exemplaire.estRfidValide("12345678"));
        verifier("Format : 7 chiffres refusé", !Exemplaire.estRfidValide("1234567"));
        verifier("Format : 9 chiffres refusé", !Exemplaire.estRfidValide("123456789"));
        verifier("Format : lettre refusée", !Exemplaire.estRfidValide("1234567a"));

        peste.marquerEmprunte();
        verifier("marquerEmprunte change le statut", peste.getStatut() == StatutExemplaire.EMPRUNTE);
        verifier("Emprunter deux fois est refusé", leveException(peste::marquerEmprunte));
        peste.marquerDisponible();

        verifier("sara123 / 12345 acceptée", reg.trouverUsager("sara123") != null
                && reg.trouverUsager("sara123").verifierNip("12345"));
        verifier("oscar456 / 54321 accepté", reg.trouverUsager("oscar456") != null
                && reg.trouverUsager("oscar456").verifierNip("54321"));
        verifier("Mauvais NIP refusé", !reg.trouverUsager("sara123").verifierNip("54321"));
        verifier("Compte inconnu → null", reg.trouverUsager("inconnu") == null);

        // Intégration avec la Borne du Rôle 1 (événements-système du DSS)
        Borne b = GestionDonnees.creerBorne();
        verifier("Identification de Sara", "Sara".equals(b.identifierUsager("sara123", "12345")));
        Pret pret = b.saisirExemplaire("10000003");
        verifier("Saisie 10000003 → Les misérables", "Les misérables".equals(pret.titre()));
        verifier("Métadonnées du livre transmises à la borne",
                !pret.edition().isEmpty() && pret.anneeParution() > 0 && pret.nombrePages() > 0);
        verifier("Disponibilité transmise à la borne", pret.disponible());
        verifier("Exemplaire déjà emprunté refusé par la borne",
                refuse(() -> b.saisirExemplaire("10000007")));
        verifier("RFID inconnu refusé par la borne", refuse(() -> b.saisirExemplaire("99999999")));
        b.terminerEmprunt();
        String recu = b.choisirRecu(TypeRecu.IMPRIME);
        verifier("Reçu contient le titre", recu.contains("Les misérables"));
        verifier("Reçu contient l'édition, l'année et le nombre de pages",
                recu.contains(pret.edition()) && recu.contains(String.valueOf(pret.anneeParution()))
                        && recu.contains(String.valueOf(pret.nombrePages())));

        // 2. Fichiers fabriqués pour tester la robustesse du chargement
        Path tmp = Files.createTempDirectory("borne-test");
        String[] entete = {"RFID", "Titre", "Auteur", "Édition", "Date parution", "Nombre pages"};

        ecrireXlsx(tmp.resolve("catalogue.xlsx"), new String[][] {
                entete, {"20000001", "Titre A", "Auteur A", "Éd", "2000", "100"}});
        CatalogueLivres petit = new DepotExcel(tmp).chargerCatalogue();
        verifier("RFID stocké comme nombre dans Excel accepté", petit.contientExemplaire("20000001"));
        verifier("Statut absent → DISPONIBLE", petit.trouverExemplaire("20000001").estDisponible());

        ecrireXlsx(tmp.resolve("catalogue.xlsx"), new String[][] {
                entete, {"20000001", "A", "B", "C", "2000", "100"}, {"20000001", "D", "E", "F", "2001", "50"}});
        verifier("RFID en double refusé (ligne 3)", messageErreur(tmp).contains("ligne 3"));

        ecrireXlsx(tmp.resolve("catalogue.xlsx"), new String[][] {
                entete, {"123456", "A", "B", "C", "2000", "100"}});
        verifier("RFID de 6 chiffres refusé", messageErreur(tmp).contains("8 chiffres"));

        ecrireXlsx(tmp.resolve("catalogue.xlsx"), new String[][] {
                {"RFID", "Titre", "Auteur"}, {"20000001", "A", "B"}});
        verifier("Colonne manquante signalée", messageErreur(tmp).contains("colonne"));

        System.out.println();
        System.out.println(reussis + " réussis, " + echecs + " échecs.");
        if (echecs > 0) {
            System.exit(1);
        }
    }

    /* ------------------------------------------------------------------ */

    private static void verifier(String description, boolean condition) {
        System.out.println((condition ? "OK     " : "ÉCHEC  ") + description);
        if (condition) {
            reussis++;
        } else {
            echecs++;
        }
    }

    /** Action de la borne qui peut lever une BorneException. */
    private interface ActionBorne {
        void executer() throws BorneException;
    }

    private static boolean refuse(ActionBorne action) {
        try {
            action.executer();
            return false;
        } catch (BorneException e) {
            return true;
        }
    }

    private static boolean leveException(Runnable action) {
        try {
            action.run();
            return false;
        } catch (RuntimeException e) {
            return true;
        }
    }

    private static String messageErreur(Path dossier) {
        try {
            new DepotExcel(dossier).chargerCatalogue();
            return "";
        } catch (ChargementDonneesException e) {
            return e.getMessage();
        }
    }

    /** Écrit un .xlsx minimal (textes en ligne, nombres en cellules numériques). */
    private static void ecrireXlsx(Path fichier, String[][] lignes) throws IOException {
        StringBuilder feuille = new StringBuilder(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?><worksheet xmlns=\""
                + "http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
        for (int i = 0; i < lignes.length; i++) {
            feuille.append("<row r=\"").append(i + 1).append("\">");
            for (int j = 0; j < lignes[i].length; j++) {
                String ref = (char) ('A' + j) + String.valueOf(i + 1);
                String v = lignes[i][j];
                if (v.matches("\\d+")) {
                    feuille.append("<c r=\"").append(ref).append("\"><v>").append(v).append("</v></c>");
                } else {
                    feuille.append("<c r=\"").append(ref).append("\" t=\"inlineStr\"><is><t>")
                            .append(v).append("</t></is></c>");
                }
            }
            feuille.append("</row>");
        }
        feuille.append("</sheetData></worksheet>");
        try (OutputStream out = Files.newOutputStream(fichier); ZipOutputStream zip = new ZipOutputStream(out)) {
            ajouter(zip, "xl/workbook.xml", "<?xml version=\"1.0\"?><workbook xmlns=\""
                    + "http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheets/></workbook>");
            ajouter(zip, "xl/worksheets/sheet1.xml", feuille.toString());
        }
    }

    private static void ajouter(ZipOutputStream zip, String nom, String contenu) throws IOException {
        zip.putNextEntry(new ZipEntry(nom));
        zip.write(contenu.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }
}
