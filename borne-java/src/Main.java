package borne;

import borne.api.ServiceBorne;
import borne.presentation.FenetreBorne;
import borne.simulation.ServiceBorneSimule;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // SEULE LIGNE À CHANGER pour brancher le vrai back-end
        ServiceBorne service = new ServiceBorneSimule();
        SwingUtilities.invokeLater(() -> new FenetreBorne(service).setVisible(true));
    }
}
