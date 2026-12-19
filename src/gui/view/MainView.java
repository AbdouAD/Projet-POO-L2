package gui.view;

import modele.Playlist;
import modele.Track;
import modele.Mp3Metadata;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Vue principale de l'interface graphique.
 * Gère l'affichage et les composants visuels selon le pattern MVC.
 * Utilise directement les classes du package modele.
 *
 * @author abdoulaye_diagne,sonia
 * @version 1.0
 */
public class MainView extends JFrame {

    private Playlist playlist;
    private DefaultTableModel tableModel;
    private JTable trackTable;
    private JTextArea metadataArea;
    private JLabel statusLabel;
    private JLabel countLabel;

    // Boutons
    private JButton btnAddFile;
    private JButton btnAddDirectory;
    private JButton btnRemove;
    private JButton btnClear;
    private JButton btnSaveXSPF;
    private JButton btnSaveM3U8;
    private JButton btnSaveJSPF;

    /**
     * Constructeur de la vue principale.
     */
    public MainView() {
        this.playlist = new Playlist("Ma Playlist");
        initializeUI();
    }

    /**
     * Initialise l'interface utilisateur.
     */
    private void initializeUI() {
        setTitle("Gestionnaire de Playlists MP3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);

        // Layout principal
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        // Barre de menu
        createMenuBar();

        // Panel supérieur : boutons d'action
        add(createTopPanel(), BorderLayout.NORTH);

        // Panel central : tableau des morceaux
        add(createCenterPanel(), BorderLayout.CENTER);

        // Panel droit : métadonnées
        add(createRightPanel(), BorderLayout.EAST);

        // Barre de statut
        add(createStatusBar(), BorderLayout.SOUTH);
    }

    /**
     * Crée la barre de menu.
     */
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Menu Fichier
        JMenu fileMenu = new JMenu("Fichier");
        JMenuItem openFileItem = new JMenuItem("Ouvrir fichier MP3...");
        JMenuItem openDirItem = new JMenuItem("Ouvrir dossier...");
        JMenuItem exitItem = new JMenuItem("Quitter");

        openFileItem.setAccelerator(KeyStroke.getKeyStroke("control O"));
        openDirItem.setAccelerator(KeyStroke.getKeyStroke("control D"));
        exitItem.setAccelerator(KeyStroke.getKeyStroke("control Q"));

        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(openFileItem);
        fileMenu.add(openDirItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Menu Playlist
        JMenu playlistMenu = new JMenu("Playlist");
        JMenuItem saveXSPFItem = new JMenuItem("Sauvegarder en XSPF...");
        JMenuItem saveM3U8Item = new JMenuItem("Sauvegarder en M3U8...");
        JMenuItem saveJSPFItem = new JMenuItem("Sauvegarder en JSPF...");
        JMenuItem clearItem = new JMenuItem("Vider la playlist");

        saveXSPFItem.setAccelerator(KeyStroke.getKeyStroke("control S"));
        clearItem.setAccelerator(KeyStroke.getKeyStroke("control W"));

        playlistMenu.add(saveXSPFItem);
        playlistMenu.add(saveM3U8Item);
        playlistMenu.add(saveJSPFItem);
        playlistMenu.addSeparator();
        playlistMenu.add(clearItem);

        // Menu Aide
        JMenu helpMenu = new JMenu("Aide");
        JMenuItem aboutItem = new JMenuItem("À propos");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(playlistMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    /**
     * Crée le panel supérieur avec les boutons d'action.
     */
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Actions"));

        btnAddFile = new JButton(" Ajouter fichier");
        btnAddDirectory = new JButton(" Ajouter dossier");
        btnRemove = new JButton(" Supprimer");
        btnClear = new JButton(" Vider");

        btnAddFile.setToolTipText("Ajouter un fichier MP3");
        btnAddDirectory.setToolTipText("Ajouter tous les MP3 d'un dossier");
        btnRemove.setToolTipText("Supprimer les morceaux sélectionnés");
        btnClear.setToolTipText("Vider toute la playlist");

        panel.add(btnAddFile);
        panel.add(btnAddDirectory);
        panel.add(btnRemove);
        panel.add(btnClear);

        panel.add(Box.createHorizontalStrut(20));

        JLabel saveLabel = new JLabel("Sauvegarder:");
        panel.add(saveLabel);

        btnSaveXSPF = new JButton("💾 XSPF");
        btnSaveM3U8 = new JButton("💾 M3U8");
        btnSaveJSPF = new JButton("💾 JSPF");

        btnSaveXSPF.setToolTipText("Sauvegarder en format XSPF");
        btnSaveM3U8.setToolTipText("Sauvegarder en format M3U8");
        btnSaveJSPF.setToolTipText("Sauvegarder en format JSPF");

        panel.add(btnSaveXSPF);
        panel.add(btnSaveM3U8);
        panel.add(btnSaveJSPF);

        return panel;
    }

    /**
     * Crée le panel central avec le tableau des morceaux.
     */
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Playlist: " + playlist.getName()));

        // Modèle de table
        String[] columnNames = {"#", "Titre", "Artiste", "Album", "Année", "Durée"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };

        trackTable = new JTable(tableModel);
        trackTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        trackTable.setFillsViewportHeight(true);
        trackTable.getTableHeader().setReorderingAllowed(false);

        // Largeur des colonnes
        trackTable.getColumnModel().getColumn(0).setPreferredWidth(40);  // #
        trackTable.getColumnModel().getColumn(1).setPreferredWidth(250); // Titre
        trackTable.getColumnModel().getColumn(2).setPreferredWidth(150); // Artiste
        trackTable.getColumnModel().getColumn(3).setPreferredWidth(150); // Album
        trackTable.getColumnModel().getColumn(4).setPreferredWidth(60);  // Année
        trackTable.getColumnModel().getColumn(5).setPreferredWidth(60);  // Durée

        // Alignement de la colonne #
        trackTable.getColumnModel().getColumn(0).setCellRenderer(
                new javax.swing.table.DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(JTable table, Object value,
                                                                   boolean isSelected, boolean hasFocus, int row, int column) {
                        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                        setHorizontalAlignment(SwingConstants.CENTER);
                        return c;
                    }
                }
        );

        JScrollPane scrollPane = new JScrollPane(trackTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Crée le panel droit pour afficher les métadonnées.
     */
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Métadonnées détaillées"));
        panel.setPreferredSize(new Dimension(280, 0));

        metadataArea = new JTextArea();
        metadataArea.setEditable(false);
        metadataArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        metadataArea.setLineWrap(true);
        metadataArea.setWrapStyleWord(true);
        metadataArea.setText("\n  Sélectionnez un morceau\n  pour afficher ses\n  métadonnées complètes.");

        JScrollPane scrollPane = new JScrollPane(metadataArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Crée la barre de statut.
     */
    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEtchedBorder());

        statusLabel = new JLabel(" Prêt");
        statusLabel.setBorder(new EmptyBorder(2, 5, 2, 5));

        countLabel = new JLabel("0 morceaux ");
        countLabel.setBorder(new EmptyBorder(2, 5, 2, 5));

        panel.add(statusLabel, BorderLayout.WEST);
        panel.add(countLabel, BorderLayout.EAST);

        return panel;
    }

    /**
     * Affiche la boîte de dialogue "À propos".
     */
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "Gestionnaire de Playlists MP3\n" +
                        "Version 1.0\n\n" +
                        "Projet L2 Informatique - 2025\n\n" +
                        "Architecture MVC (Modèle-Vue-Contrôleur)\n" +
                        "Formats supportés: XSPF, M3U8, JSPF\n\n" +
                        "Bibliothèque: mp3agic 0.9.1",
                "À propos",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Ajoute un morceau à la table.
     *
     * @param track Le morceau à ajouter
     */
    public void addTrackToTable(Track track) {
        Mp3Metadata metadata = track.getMetadata();

        int rowNumber = tableModel.getRowCount() + 1;
        String title = metadata != null && metadata.getTitle() != null
                ? metadata.getTitle()
                : track.getFile().getName();
        String artist = metadata != null && metadata.getArtist() != null
                ? metadata.getArtist()
                : "Unknown";
        String album = metadata != null && metadata.getAlbum() != null
                ? metadata.getAlbum()
                : "Unknown";
        String year = metadata != null && metadata.getYear() != null
                ? metadata.getYear()
                : "----";

        String duration = "--:--";
        if (metadata != null && metadata.getDuration() > 0) {
            long seconds = metadata.getDuration() / 1000;
            duration = String.format("%d:%02d", seconds / 60, seconds % 60);
        }

        tableModel.addRow(new Object[]{rowNumber, title, artist, album, year, duration});
        updateTrackCount();
    }

    /**
     * Supprime les lignes sélectionnées de la table.
     *
     * @param selectedRows Les indices des lignes à supprimer
     */
    public void removeSelectedRows(int[] selectedRows) {
        // Supprimer en partant de la fin pour éviter les décalages d'index
        for (int i = selectedRows.length - 1; i >= 0; i--) {
            tableModel.removeRow(selectedRows[i]);
        }

        // Renuméroter les lignes
        renumberRows();
        updateTrackCount();
    }

    /**
     * Vide complètement la table.
     */
    public void clearTable() {
        tableModel.setRowCount(0);
        updateTrackCount();
        metadataArea.setText("\n  Sélectionnez un morceau\n  pour afficher ses\n  métadonnées complètes.");
    }

    /**
     * Renumérotation des lignes après suppression.
     */
    private void renumberRows() {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            tableModel.setValueAt(i + 1, i, 0);
        }
    }

    /**
     * Met à jour le compteur de morceaux.
     */
    private void updateTrackCount() {
        int count = tableModel.getRowCount();
        countLabel.setText(count + " morceau" + (count > 1 ? "x" : "") + " ");
    }

    /**
     * Affiche les métadonnées détaillées d'un morceau.
     *
     * @param track Le morceau dont on veut afficher les métadonnées
     */
    public void displayTrackMetadata(Track track) {
        Mp3Metadata metadata = track.getMetadata();

        StringBuilder sb = new StringBuilder();
        sb.append("╔════════════════════════════════╗\n");
        sb.append("║      MÉTADONNÉES MP3           ║\n");
        sb.append("╚════════════════════════════════╝\n\n");

        sb.append(" Fichier:\n");
        sb.append("   ").append(track.getFile().getName()).append("\n\n");

        sb.append(" Chemin:\n");
        String path = track.getFile().getAbsolutePath();
        if (path.length() > 40) {
            sb.append("   ...").append(path.substring(path.length() - 37)).append("\n\n");
        } else {
            sb.append("   ").append(path).append("\n\n");
        }

        if (metadata != null) {
            sb.append(" Titre:\n");
            sb.append("   ").append(metadata.getTitle() != null ? metadata.getTitle() : "Non défini").append("\n\n");

            sb.append(" Artiste:\n");
            sb.append("   ").append(metadata.getArtist() != null ? metadata.getArtist() : "Non défini").append("\n\n");

            sb.append(" Album:\n");
            sb.append("   ").append(metadata.getAlbum() != null ? metadata.getAlbum() : "Non défini").append("\n\n");

            sb.append(" Année:\n");
            sb.append("   ").append(metadata.getYear() != null ? metadata.getYear() : "Non définie").append("\n\n");

            if (metadata.getDuration() > 0) {
                long seconds = metadata.getDuration() / 1000;
                long minutes = seconds / 60;
                long secs = seconds % 60;
                sb.append(" Durée:\n");
                sb.append("   ").append(String.format("%d:%02d (%d secondes)", minutes, secs, seconds)).append("\n\n");
            }

            if (metadata.getCover() != null) {
                int sizeKB = metadata.getCover().length / 1024;
                sb.append(" Pochette:\n");
                sb.append("   Disponible (").append(sizeKB).append(" KB)\n");
            } else {
                sb.append(" Pochette:\n");
                sb.append("   Non disponible\n");
            }
        } else {
            sb.append("⚠️ Aucune métadonnée disponible\n");
            sb.append("   pour ce fichier.\n");
        }

        metadataArea.setText(sb.toString());
        metadataArea.setCaretPosition(0);
    }

    // Getters pour le contrôleur

    public Playlist getPlaylist() {
        return playlist;
    }

    public JTable getTrackTable() {
        return trackTable;
    }

    public JTextArea getMetadataArea() {
        return metadataArea;
    }

    public JLabel getStatusLabel() {
        return statusLabel;
    }

    public JButton getBtnAddFile() {
        return btnAddFile;
    }

    public JButton getBtnAddDirectory() {
        return btnAddDirectory;
    }

    public JButton getBtnRemove() {
        return btnRemove;
    }

    public JButton getBtnClear() {
        return btnClear;
    }

    public JButton getBtnSaveXSPF() {
        return btnSaveXSPF;
    }

    public JButton getBtnSaveM3U8() {
        return btnSaveM3U8;
    }

    public JButton getBtnSaveJSPF() {
        return btnSaveJSPF;
    }
}
