package borne.presentation;

import borne.api.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Fenêtre unique de la borne : quatre écrans alternés avec un CardLayout. */
public class FenetreBorne extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color ENCRE = new Color(0x17324D), FOND = new Color(0xF3F6F8),
            VERT = new Color(0x1F7A4D), ROUGE = new Color(0xB3261E);
    private static final Font TEXTE = new Font("SansSerif", Font.PLAIN, 18),
            TITRE = new Font("SansSerif", Font.BOLD, 28);

    private final ServiceBorne service;
    private final CardLayout cartes = new CardLayout();
    private final JPanel ecrans = new JPanel(cartes);
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);
    private final JTextField compte = new JTextField(14);
    private final JPasswordField nip = new JPasswordField(14);
    private final JTextField rfid = new JTextField(12);
    private final JLabel bonjour = new JLabel();
    private final JLabel compteur = new JLabel();
    private final JTextArea resume = new JTextArea(10, 36);
    private final JButton terminer = bouton("Terminer", VERT);
    private final DefaultTableModel prets = new DefaultTableModel(
            new String[] {"Titre", "Auteur", "Édition", "Année de parution", "Pages", "Disponibilité",
                    "Date de retour"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override
        public boolean isCellEditable(int l, int c) {
            return false;
        }
    };

    /** Action qui appelle le back-end et peut échouer. */
    private interface Action {
        void executer() throws BorneException;
    }

    public FenetreBorne(ServiceBorne service) {
        super("Borne de prêt en libre-service");
        this.service = service;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 600);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null);

        JLabel entete = new JLabel("Bibliothèque  |  Prêt en libre-service");
        entete.setOpaque(true);
        entete.setBackground(ENCRE);
        entete.setForeground(Color.WHITE);
        entete.setFont(TITRE.deriveFont(22f));
        entete.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        message.setFont(TEXTE);
        message.setBorder(BorderFactory.createEmptyBorder(10, 10, 14, 10));

        ecrans.add(ecranIdentification(), "id");
        ecrans.add(ecranSaisie(), "saisie");
        ecrans.add(ecranRecu(), "recu");
        ecrans.add(ecranFin(), "fin");

        ecrans.setBackground(FOND);
        add(entete, BorderLayout.NORTH);
        add(ecrans, BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
        getContentPane().setBackground(FOND);
        message.setOpaque(true);
        message.setBackground(FOND);
    }

    private JPanel ecranIdentification() {
        JButton ok = bouton("S’identifier", ENCRE);
        ok.addActionListener(e -> identifier());
        compte.addActionListener(e -> nip.requestFocusInWindow());
        nip.addActionListener(e -> identifier());
        return colonne(titre("Identifiez-vous"), etiquette("Numéro de compte", compte), compte,
                etiquette("NIP (5 chiffres)", nip), nip, ok);
    }

    private JPanel ecranSaisie() {
        JButton ajouter = bouton("Ajouter", ENCRE);
        ajouter.addActionListener(e -> ajouter());
        rfid.addActionListener(e -> ajouter());
        rfid.setFont(TEXTE);
        JButton annuler = bouton("Annuler", ROUGE);
        annuler.addActionListener(e -> recommencer("Emprunt annulé."));
        terminer.addActionListener(e -> essayer(() -> {
            service.terminerEmprunt();
            afficher("recu");
        }));

        JTable table = new JTable(prets);
        table.setFont(TEXTE.deriveFont(16f));
        table.setRowHeight(32);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] largeurs = {160, 135, 120, 110, 60, 100, 105};
        for (int i = 0; i < largeurs.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        table.getTableHeader().setReorderingAllowed(false);

        bonjour.setFont(TITRE);
        compteur.setFont(TEXTE);
        JPanel haut = new JPanel(new GridLayout(0, 1, 0, 6));
        haut.setOpaque(false);
        haut.add(bonjour);
        haut.add(rangee(FlowLayout.LEFT, etiquette("Code RFID", rfid), rfid, ajouter));
        haut.add(compteur);

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(16, 24, 0, 24));
        p.add(haut, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(rangee(FlowLayout.RIGHT, annuler, terminer), BorderLayout.SOUTH);
        return p;
    }

    private JPanel ecranRecu() {
        JButton imprime = bouton("Reçu imprimé", ENCRE);
        JButton courriel = bouton("Reçu par courriel", ENCRE);
        JButton aucun = bouton("Pas de reçu", ENCRE);
        imprime.addActionListener(e -> finir(TypeRecu.IMPRIME));
        courriel.addActionListener(e -> finir(TypeRecu.COURRIEL));
        aucun.addActionListener(e -> finir(TypeRecu.AUCUN));
        JButton retour = bouton("Revenir en arrière", Color.DARK_GRAY);
        retour.addActionListener(e -> {
            afficher("saisie");
            rfid.requestFocusInWindow();
        });
        return colonne(titre("Quel type de reçu souhaitez-vous ?"),
                rangee(FlowLayout.CENTER, imprime, courriel, aucun), retour);
    }

    private JPanel ecranFin() {
        resume.setEditable(false);
        resume.setFont(TEXTE.deriveFont(16f));
        resume.setMargin(new Insets(12, 16, 12, 16));
        JButton fin = bouton("Quitter la session", VERT);
        fin.addActionListener(e -> recommencer(" "));
        return colonne(titre("Emprunt enregistré"), new JScrollPane(resume), fin);
    }

    private void identifier() {
        String c = compte.getText().trim();
        String n = new String(nip.getPassword());
        if (c.isEmpty() || !n.matches("\\d{5}")) {
            erreur("Entrez votre numéro de compte et un NIP de 5 chiffres.");
            return;
        }
        essayer(() -> {
            bonjour.setText("Bonjour " + service.identifierUsager(c, n));
            nip.setText("");
            prets.setRowCount(0);
            majCompteur();
            afficher("saisie");
            rfid.requestFocusInWindow();
        });
    }

    private void ajouter() {
        String code = rfid.getText().trim();
        rfid.selectAll();
        rfid.requestFocusInWindow();
        if (!code.matches("\\d{8}")) {
            erreur("Le code RFID doit contenir 8 chiffres.");
            return;
        }
        essayer(() -> {
            Pret p = service.saisirExemplaire(code);
            prets.addRow(new Object[] {p.titre(), p.auteur(), p.edition(),
                    p.anneeParution(), p.nombrePages(), p.disponible() ? "Disponible" : "Emprunté",
                    p.dateRetour().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))});
            rfid.setText("");
            majCompteur();
        });
    }

    private void finir(TypeRecu type) {
        essayer(() -> {
            String recu = service.choisirRecu(type);
            resume.setText(type == TypeRecu.AUCUN ? "Aucun reçu demandé. Bonne lecture !" : recu);
            resume.setCaretPosition(0);
            afficher("fin");
        });
    }

    private void recommencer(String info) {
        service.annuler();
        compte.setText("");
        nip.setText("");
        rfid.setText("");
        afficher("id");
        message.setForeground(ENCRE);
        message.setText(info);
        compte.requestFocusInWindow();
    }

    private void essayer(Action action) {
        message.setText(" ");
        try {
            action.executer();
        } catch (BorneException ex) {
            erreur(ex.getMessage());
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            erreur("Erreur interne. Adressez-vous au comptoir de prêt.");
        }
    }

    private void erreur(String texte) {
        message.setForeground(ROUGE);
        message.setText(texte);
    }

    private void afficher(String nom) {
        message.setText(" ");
        cartes.show(ecrans, nom);
    }

    private void majCompteur() {
        compteur.setText("Documents : " + prets.getRowCount());
        terminer.setEnabled(prets.getRowCount() > 0);
    }

    private static JLabel titre(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(TITRE);
        return l;
    }

    private static JLabel etiquette(String texte, JComponent champ) {
        JLabel l = new JLabel(texte);
        l.setFont(TEXTE);
        l.setLabelFor(champ);
        champ.setFont(TEXTE);
        return l;
    }

    private static JButton bouton(String texte, Color couleur) {
        JButton b = new JButton(texte);
        b.setFont(TEXTE.deriveFont(Font.BOLD));
        b.setForeground(couleur);
        b.setMargin(new Insets(10, 20, 10, 20));
        return b;
    }

    private static JPanel rangee(int alignement, JComponent... elements) {
        JPanel p = new JPanel(new FlowLayout(alignement, 10, 4));
        p.setOpaque(false);
        for (JComponent c : elements) {
            p.add(c);
        }
        return p;
    }

    private static JPanel colonne(JComponent... elements) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.insets = new Insets(7, 7, 7, 7);
        for (JComponent c : elements) {
            p.add(c, g);
        }
        return p;
    }
}
