package borne;

import borne.affaires.GestionDonnees;
import borne.api.ServiceBorne;
import borne.presentation.FenetreBorne;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // SEULE LIGNE À CHANGER pour brancher le vrai back-end
        ServiceBorne service = GestionDonnees.creerBorne();
        SwingUtilities.invokeLater(() -> new FenetreBorne(service).setVisible(true));
    }
}
