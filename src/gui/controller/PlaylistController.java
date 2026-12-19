package gui.controller;

import gui.view.MainView;
import modele.Mp3Metadata;
import modele.Playlist;
import modele.Track;
import service.DirectoryScanner;
import service.Mp3MetadataExtractor;
import service.PlaylistWriter;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.util.List;

/**
 * Contrôleur de l'application selon le pattern MVC.
 * Gère la logique métier et fait le lien entre la vue et le modèle.
 * Utilise les classes du package modele (Playlist, Track, Mp3Metadata).
 *
 * @author abdoulaye_diagne,sonia_zeghbib
 * @version 1.0
 */
public class PlaylistController {

    private MainView view;
    private Playlist playlist;
    private Mp3MetadataExtractor extractor;
    private DirectoryScanner scanner;
    private PlaylistWriter writer;
    private JFileChooser fileChooser;

    /**
     * Constructeur du contrôleur.
     *
     * @param view La vue principale
     */
    public PlaylistController(MainView view) {
        this.view = view;
        this.playlist = view.getPlaylist();
        this.extractor = new Mp3MetadataExtractor();
        this.scanner = new DirectoryScanner();
        this.writer = new PlaylistWriter();
        this.fileChooser = new JFileChooser();

        // Configuration du file chooser
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        attachListeners();
    }

    /**
     * Attache les listeners aux boutons et composants de la vue.
     */
    private void attachListeners() {
        view.getBtnAddFile().addActionListener(e -> addFile());
        view.getBtnAddDirectory().addActionListener(e -> addDirectory());
        view.getBtnRemove().addActionListener(e -> removeSelected());
        view.getBtnClear().addActionListener(e -> clearPlaylist());
        view.getBtnSaveXSPF().addActionListener(e -> savePlaylist("xspf"));
        view.getBtnSaveM3U8().addActionListener(e -> savePlaylist("m3u8"));
        view.getBtnSaveJSPF().addActionListener(e -> savePlaylist("jspf"));

        // Listener pour afficher les métadonnées lors de la sélection
        view.getTrackTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displayMetadata();
            }
        });
    }

    /**
     * Ajoute un fichier MP3 à la playlist.
     */
    public void addFile() {
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setDialogTitle("Sélectionner un fichier MP3");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Fichiers MP3 (*.mp3)", "mp3");
        fileChooser.setFileFilter(filter);

        int result = fileChooser.showOpenDialog(view);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            updateStatus("Chargement de " + file.getName() + "...");

            SwingWorker<Track, Void> worker = new SwingWorker<Track, Void>() {
                @Override
                protected Track doInBackground() {
                    Mp3Metadata metadata = extractor.extract(file);
                    return new Track(file, metadata);
                }

                @Override
                protected void done() {
                    try {
                        Track track = get();
                        playlist.addTrack(track);
                        view.addTrackToTable(track);
                        updateStatus("✓ Fichier ajouté : " + file.getName());
                    } catch (Exception e) {
                        showError("Erreur lors du chargement du fichier :\n" + e.getMessage());
                        updateStatus("✗ Erreur de chargement");
                    }
                }
            };
            worker.execute();
        }
    }

    /**
     * Ajoute tous les fichiers MP3 d'un dossier à la playlist.
     */
    public void addDirectory() {
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setDialogTitle("Sélectionner un dossier");
        fileChooser.resetChoosableFileFilters();

        int result = fileChooser.showOpenDialog(view);
        if (result == JFileChooser.APPROVE_OPTION) {
            File directory = fileChooser.getSelectedFile();
            updateStatus("Scan du dossier " + directory.getName() + " en cours...");

            SwingWorker<List<Track>, Void> worker = new SwingWorker<List<Track>, Void>() {
                @Override
                protected List<Track> doInBackground() {
                    return scanner.scanDirectory(directory);
                }

                @Override
                protected void done() {
                    try {
                        List<Track> tracks = get();

                        if (tracks.isEmpty()) {
                            showWarning("Aucun fichier MP3 trouvé dans ce dossier.");
                            updateStatus("⚠ Aucun MP3 trouvé");
                            return;
                        }

                        playlist.addTracks(tracks);

                        for (Track track : tracks) {
                            view.addTrackToTable(track);
                        }

                        updateStatus("✓ " + tracks.size() + " fichier(s) MP3 ajouté(s) depuis " + directory.getName());
                        showInfo(tracks.size() + " fichier(s) MP3 trouvé(s) et ajouté(s) à la playlist.");
                    } catch (Exception e) {
                        showError("Erreur lors du scan du dossier :\n" + e.getMessage());
                        updateStatus("✗ Erreur de scan");
                    }
                }
            };
            worker.execute();
        }
    }

    /**
     * Supprime les morceaux sélectionnés de la playlist.
     */
    public void removeSelected() {
        int[] selectedRows = view.getTrackTable().getSelectedRows();

        if (selectedRows.length == 0) {
            showWarning("Veuillez sélectionner au moins un morceau à supprimer.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view,
                "Supprimer " + selectedRows.length + " morceau(x) de la playlist ?",
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // Supprimer les morceaux de la playlist (modèle)
            List<Track> tracksToRemove = playlist.getTracks();
            for (int i = selectedRows.length - 1; i >= 0; i--) {
                if (selectedRows[i] < tracksToRemove.size()) {
                    tracksToRemove.remove(selectedRows[i]);
                }
            }

            // Supprimer les lignes de la table (vue)
            view.removeSelectedRows(selectedRows);

            updateStatus("✓ " + selectedRows.length + " morceau(x) supprimé(s)");
        }
    }

    /**
     * Vide complètement la playlist.
     */
    public void clearPlaylist() {
        if (playlist.getTracks().isEmpty()) {
            showWarning("La playlist est déjà vide.");
            return;
        }

        int count = playlist.getTracks().size();
        int confirm = JOptionPane.showConfirmDialog(view,
                "Vider toute la playlist ?\n(" + count + " morceau(x) seront supprimé(s))",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            playlist.getTracks().clear();
            view.clearTable();
            updateStatus("✓ Playlist vidée");
        }
    }

    /**
     * Sauvegarde la playlist dans le format spécifié.
     *
     * @param format Le format de sortie ("xspf", "m3u8", "jspf")
     */
    public void savePlaylist(String format) {
        if (playlist.getTracks().isEmpty()) {
            showWarning("La playlist est vide.\nAjoutez des morceaux avant de sauvegarder.");
            return;
        }

        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        String extension = "." + format;
        String description = format.toUpperCase();

        fileChooser.setDialogTitle("Sauvegarder la playlist en " + description);
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Playlist " + description + " (*" + extension + ")", format);
        fileChooser.setFileFilter(filter);
        fileChooser.setSelectedFile(new File("ma_playlist" + extension));

        int result = fileChooser.showSaveDialog(view);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            // Ajouter l'extension si manquante
            if (!file.getName().toLowerCase().endsWith(extension)) {
                file = new File(file.getAbsolutePath() + extension);
            }

            File finalFile = file;
            updateStatus("Sauvegarde de la playlist en cours...");

            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    List<Track> tracks = playlist.getTracks();

                    switch (format.toLowerCase()) {
                        case "xspf":
                            writer.writeXSPF(tracks, finalFile.getAbsolutePath());
                            break;
                        case "m3u8":
                            writer.writeM3U8(tracks, finalFile.getAbsolutePath());
                            break;
                        case "jspf":
                            writer.writeJSPF(tracks, finalFile.getAbsolutePath());
                            break;
                    }
                    return null;
                }

                @Override
                protected void done() {
                    updateStatus("✓ Playlist sauvegardée : " + finalFile.getName());
                    showInfo("Playlist sauvegardée avec succès !\n\n" +
                            "Fichier : " + finalFile.getName() + "\n" +
                            "Format : " + format.toUpperCase() + "\n" +
                            "Morceaux : " + playlist.getTracks().size() + "\n\n" +
                            "Emplacement :\n" + finalFile.getAbsolutePath());
                }
            };
            worker.execute();
        }
    }

    /**
     * Affiche les métadonnées du morceau sélectionné.
     */
    public void displayMetadata() {
        int selectedRow = view.getTrackTable().getSelectedRow();

        if (selectedRow < 0) {
            view.getMetadataArea().setText("\n  Sélectionnez un morceau\n  pour afficher ses\n  métadonnées complètes.");
            return;
        }

        if (selectedRow < playlist.getTracks().size()) {
            Track track = playlist.getTracks().get(selectedRow);
            view.displayTrackMetadata(track);
        }
    }

    /**
     * Met à jour le texte de la barre de statut.
     *
     * @param message Le message à afficher
     */
    private void updateStatus(String message) {
        SwingUtilities.invokeLater(() -> view.getStatusLabel().setText(" " + message));
    }

    /**
     * Affiche une boîte de dialogue d'information.
     *
     * @param message Le message à afficher
     */
    private void showInfo(String message) {
        JOptionPane.showMessageDialog(view, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Affiche une boîte de dialogue d'avertissement.
     *
     * @param message Le message à afficher
     */
    private void showWarning(String message) {
        JOptionPane.showMessageDialog(view, message, "Avertissement", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Affiche une boîte de dialogue d'erreur.
     *
     * @param message Le message à afficher
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
