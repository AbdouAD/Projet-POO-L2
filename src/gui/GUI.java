package gui;

import gui.controller.PlaylistController;
import gui.view.MainView;

import javax.swing.*;

/**
 * Point d'entrée de l'interface graphique (GUI).
 * Lance l'application avec l'interface Swing en respectant le pattern MVC.
 *
 * Architecture MVC:
 * - Modèle : Classes du package modele (Playlist, Track, Mp3Metadata)
 * - Vue : MainView (package gui.view)
 * - Contrôleur : PlaylistController (package gui.controller)
 *
 * @author abdoulaye_diagne,sonia_zeghbib
 * @version 1.0
 */
public class GUI {

    /**
     * Méthode principale pour lancer l'interface graphique.
     *
     * @param args Arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        // Utiliser le Look and Feel du système
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Impossible de charger le Look and Feel du système : " + e.getMessage());
        }

        // Lancer l'interface graphique dans le thread EDT (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            MainView mainView = new MainView();
            PlaylistController controller = new PlaylistController(mainView);
            mainView.setVisible(true);
        });
    }
}
