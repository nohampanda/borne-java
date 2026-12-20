package borne.affaires;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * Lecteur minimal de fichiers Excel (.xlsx) qui n'utilise que la
 * bibliothèque standard de Java (aucune librairie externe à installer).
 * <p>
 * Un fichier .xlsx est une archive ZIP contenant des fichiers XML :
 * <ul>
 *   <li>{@code xl/workbook.xml} : la liste des feuilles ;</li>
 *   <li>{@code xl/sharedStrings.xml} : les textes, partagés entre cellules ;</li>
 *   <li>{@code xl/worksheets/sheetN.xml} : les cellules de chaque feuille.</li>
 * </ul>
 * Seule la <strong>première feuille</strong> est lue, et chaque cellule est
 * rendue sous forme de texte. Les formules ne sont pas évaluées (on lit la
 * dernière valeur calculée enregistrée par Excel).
 *
 * @author Alex Ndayibagira (Rôle 2 — Catalogue et gestion des données)
 */
public final class LecteurXlsx {

    private LecteurXlsx() {
    }

    /** Une ligne non vide de la feuille, avec son numéro tel qu'affiché dans Excel. */
    public static final class Ligne {
        private final int numero;
        private final String[] cellules;

        Ligne(int numero, String[] cellules) {
            this.numero = numero;
            this.cellules = cellules;
        }

        /** @return numéro de la ligne dans Excel (la 1re ligne vaut 1) */
        public int getNumero() { return numero; }

        /** @return la cellule à l'indice donné (0 = colonne A), ou "" si absente */
        public String cellule(int indice) {
            return (indice >= 0 && indice < cellules.length) ? cellules[indice] : "";
        }

        /** @return le nombre de cellules lues dans cette ligne */
        public int taille() { return cellules.length; }
    }

    /**
     * Lit la première feuille d'un classeur.
     *
     * @param flux contenu du fichier .xlsx (le flux est lu en entier mais pas fermé)
     * @return les lignes non vides, dans l'ordre (une cellule vide donne une chaîne vide)
     * @throws IOException si le fichier n'est pas un .xlsx valide
     */
    public static List<Ligne> lirePremiereFeuille(InputStream flux) throws IOException {
        Map<String, byte[]> parties = lireArchive(flux);
        try {
            DocumentBuilder constructeur = creerConstructeur();
            List<String> textesPartages = lireTextesPartages(constructeur, parties.get("xl/sharedStrings.xml"));
            String cheminFeuille = trouverPremiereFeuille(constructeur, parties);
            byte[] feuille = parties.get(cheminFeuille);
            if (feuille == null) {
                throw new IOException("Feuille introuvable dans le classeur : " + cheminFeuille);
            }
            return lireCellules(constructeur, feuille, textesPartages);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Fichier Excel illisible : " + e.getMessage(), e);
        }
    }

    /* ------------------------------------------------------------------ */

    private static Map<String, byte[]> lireArchive(InputStream flux) throws IOException {
        Map<String, byte[]> parties = new HashMap<>();
        ZipInputStream zip = new ZipInputStream(flux);
        ZipEntry entree;
        byte[] tampon = new byte[8192];
        while ((entree = zip.getNextEntry()) != null) {
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            int n;
            while ((n = zip.read(tampon)) > 0) {
                sortie.write(tampon, 0, n);
            }
            parties.put(entree.getName(), sortie.toByteArray());
        }
        if (!parties.containsKey("xl/workbook.xml")) {
            throw new IOException("Ce fichier n'est pas un classeur Excel .xlsx.");
        }
        return parties;
    }

    /** Analyseur XML sécurisé (pas de DTD ni d'entités externes). */
    private static DocumentBuilder creerConstructeur() throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        f.setExpandEntityReferences(false);
        return f.newDocumentBuilder();
    }

    private static Document analyser(DocumentBuilder c, byte[] xml) throws Exception {
        return c.parse(new java.io.ByteArrayInputStream(xml));
    }

    private static List<String> lireTextesPartages(DocumentBuilder c, byte[] xml) throws Exception {
        List<String> textes = new ArrayList<>();
        if (xml == null) {
            return textes; // classeur sans texte partagé
        }
        NodeList items = analyser(c, xml).getElementsByTagNameNS("*", "si");
        for (int i = 0; i < items.getLength(); i++) {
            textes.add(texteDe((Element) items.item(i)));
        }
        return textes;
    }

    /** Concatène les éléments &lt;t&gt; (texte simple ou texte enrichi), sauf la phonétique. */
    private static String texteDe(Element parent) {
        StringBuilder sb = new StringBuilder();
        NodeList ts = parent.getElementsByTagNameNS("*", "t");
        for (int i = 0; i < ts.getLength(); i++) {
            Node t = ts.item(i);
            if (!"rPh".equals(t.getParentNode().getLocalName())) {
                sb.append(t.getTextContent());
            }
        }
        return sb.toString();
    }

    /** Suit workbook.xml puis ses relations pour trouver le fichier de la 1re feuille. */
    private static String trouverPremiereFeuille(DocumentBuilder c, Map<String, byte[]> parties) throws Exception {
        String parDefaut = "xl/worksheets/sheet1.xml";
        NodeList feuilles = analyser(c, parties.get("xl/workbook.xml")).getElementsByTagNameNS("*", "sheet");
        byte[] rels = parties.get("xl/_rels/workbook.xml.rels");
        if (feuilles.getLength() == 0 || rels == null) {
            return parDefaut;
        }
        String rid = ((Element) feuilles.item(0)).getAttributeNS(
                "http://schemas.openxmlformats.org/officeDocument/2006/relationships", "id");
        NodeList relations = analyser(c, rels).getElementsByTagNameNS("*", "Relationship");
        for (int i = 0; i < relations.getLength(); i++) {
            Element r = (Element) relations.item(i);
            if (r.getAttribute("Id").equals(rid)) {
                String cible = r.getAttribute("Target");
                return cible.startsWith("/") ? cible.substring(1) : "xl/" + cible;
            }
        }
        return parDefaut;
    }

    private static List<Ligne> lireCellules(DocumentBuilder c, byte[] xml, List<String> partages) throws Exception {
        List<Ligne> lignes = new ArrayList<>();
        NodeList rangs = analyser(c, xml).getElementsByTagNameNS("*", "row");
        for (int i = 0; i < rangs.getLength(); i++) {
            Element rang = (Element) rangs.item(i);
            String r = rang.getAttribute("r");
            int numero = r.isEmpty() ? i + 1 : Integer.parseInt(r);
            Map<Integer, String> cellules = new HashMap<>();
            int max = -1;
            NodeList cs = rang.getElementsByTagNameNS("*", "c");
            for (int j = 0; j < cs.getLength(); j++) {
                Element cel = (Element) cs.item(j);
                String ref = cel.getAttribute("r");
                int col = ref.isEmpty() ? j : indiceColonne(ref);
                String valeur = valeurCellule(cel, partages).trim();
                cellules.put(col, valeur);
                max = Math.max(max, col);
            }
            String[] ligne = new String[max + 1];
            boolean vide = true;
            for (int k = 0; k <= max; k++) {
                ligne[k] = cellules.getOrDefault(k, "");
                vide &= ligne[k].isEmpty();
            }
            if (!vide) {
                lignes.add(new Ligne(numero, ligne));
            }
        }
        return lignes;
    }

    private static String valeurCellule(Element cel, List<String> partages) {
        String type = cel.getAttribute("t");
        if ("inlineStr".equals(type)) {
            NodeList is = cel.getElementsByTagNameNS("*", "is");
            return is.getLength() == 0 ? "" : texteDe((Element) is.item(0));
        }
        NodeList vs = cel.getElementsByTagNameNS("*", "v");
        if (vs.getLength() == 0) {
            return "";
        }
        String v = vs.item(0).getTextContent();
        switch (type) {
            case "s":
                return partages.get(Integer.parseInt(v.trim()));
            case "b":
                return "1".equals(v) ? "VRAI" : "FAUX";
            case "str":
            case "e":
                return v;
            default:
                return nombreEnTexte(v);
        }
    }

    /** « 1947.0 » → « 1947 », « 1.0000001E7 » → « 10000001 ». */
    private static String nombreEnTexte(String v) {
        try {
            BigDecimal d = new BigDecimal(v.trim()).stripTrailingZeros();
            return d.scale() < 0 ? d.setScale(0).toPlainString() : d.toPlainString();
        } catch (NumberFormatException e) {
            return v;
        }
    }

    /** « B12 » → 1 (A = 0). */
    static int indiceColonne(String reference) {
        int col = 0;
        for (char ch : reference.toCharArray()) {
            if (Character.isLetter(ch)) {
                col = col * 26 + (Character.toUpperCase(ch) - 'A' + 1);
            } else {
                break;
            }
        }
        return col - 1;
    }
}
