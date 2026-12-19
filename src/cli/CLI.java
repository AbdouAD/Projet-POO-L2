package cli;

import modele.Mp3Metadata;
import modele.Track;
import service.DirectoryScanner;
import service.Mp3MetadataExtractor;
import service.PlaylistWriter;

import java.io.File;
import java.util.List;

/**
 * Interface en ligne de commande  pour la gestion de playlists MP3.
 * <p>
 * Cette classe permet d'analyser des fichiers MP3 individuels ou de scanner
 * des répertoires entiers pour extraire les métadonnées et générer des playlists
 * dans différents formats (XSPF, M3U8, JSPF).
 * </p>
 *
 * @author Abdoulaye_bamar;Sonia.
 * @version 1.0
 * @since 2025
 */
public class CLI {

    /**
     * Point d'entrée principal de l'application CLI.
     * <p>
     * Analyse les arguments de la ligne de commande et exécute l'action appropriée :
     * </p>
     * <ul>
     *   <li>-h ou --help : Affiche l'aide</li>
     *   <li>-f &lt;fichier&gt; : Analyse un fichier MP3</li>
     *   <li>-d &lt;dossier&gt; : Scanne un dossier et ses sous-dossiers</li>
     *   <li>-o &lt;fichier&gt; : Exporte la playlist (XSPF, M3U8, JSPF)</li>
     * </ul>
     *
     * @param args Les arguments de la ligne de commande
     */
    public static void main(String[] args) {

        // --- Aucun paramètre ---
        if (args.length == 0) {
            System.out.println("Erreur : aucun paramètre spécifié.");
            System.out.println("Utilisez -h pour afficher l'aide.");
            return;
        }

        // --- Option d'aide ---
        if (args[0].equals("-h") || args[0].equals("--help")) {
            showHelp();
            return;
        }

        boolean isFileMode = false;
        boolean isDirectoryMode = false;
        String inputPath = null;
        String outputPath = null;

        // --- Analyse des arguments ---
        for (int i = 0; i < args.length; i++) {

            switch (args[i]) {

                case "-f":
                    isFileMode = true;
                    inputPath = args[i + 1];
                    i++;
                    break;

                case "-d":
                    isDirectoryMode = true;
                    inputPath = args[i + 1];
                    i++;
                    break;

                case "-o":
                    outputPath = args[i + 1];
                    i++;
                    break;

                default:
                    break;
            }
        }

        // --- Vérification des conflits ---
        if (isFileMode && isDirectoryMode) {
            System.out.println("Erreur : options -f et -d incompatibles.");
            return;
        }

        // --- Mode fichier ---
        if (isFileMode) {
            processFile(inputPath);
            return;
        }

        //  Mode dossier
        if (isDirectoryMode) {
            processDirectory(inputPath, outputPath);
            return;
        }

        // Si rien ne correspond
        System.out.println("Erreur : paramètres invalides. Tapez -h pour l'aide.");
    }


    /**
     * Traite un fichier MP3 unique et affiche ses métadonnées.
     * <p>
     * Extrait et affiche les informations suivantes :
     * </p>
     * <ul>
     *   <li>Titre</li>
     *   <li>Artiste</li>
     *   <li>Album</li>
     *   <li>Année</li>
     *   <li>Durée</li>
     * </ul>
     *
     * @param path Le chemin du fichier MP3 à analyser
     */
    private static void processFile(String path) {
        File file = new File(path);

        if (!file.exists()) {
            System.out.println("Fichier introuvable : " + path);
            return;
        }

        Mp3MetadataExtractor extractor = new Mp3MetadataExtractor();
        Mp3Metadata metadata = extractor.extract(file);

        Track track = new Track(file, metadata);

        System.out.println("=== Métadonnées du fichier ===");
        System.out.println(track);
    }


    /**
     * Traite un répertoire et génère une playlist.
     * <p>
     * Scanne récursivement le répertoire et tous ses sous-répertoires
     * à la recherche de fichiers MP3. Si un chemin de sortie est spécifié,
     * génère une playlist dans le format approprié (détecté automatiquement
     * selon l'extension du fichier).
     * </p>
     * <p>
     * Formats supportés :
     * </p>
     * <ul>
     *   <li>.xspf </li>
     *   <li>.m3u8 </li>
     *   <li>.jspf </li>
     * </ul>
     *
     * @param path Le chemin du répertoire à scanner
     * @param outputPath Le chemin du fichier de sortie (optionnel)
     */
    private static void processDirectory(String path, String outputPath) {
        File directory = new File(path);

        if (!directory.exists()) {
            System.out.println("Dossier introuvable : " + path);
            return;
        }

        DirectoryScanner scanner = new DirectoryScanner();
        List<Track> tracks = scanner.scanDirectory(directory);

        System.out.println("=== Playlist générée ===");
        System.out.println("Nombre de MP3 trouvés : " + tracks.size());

        for (Track t : tracks) {
            System.out.println(t);
        }

        // Sauvegarde éventuelle dans un fichier
        if (outputPath != null) {
            PlaylistWriter writer = new PlaylistWriter();

            // Détection automatique du format selon l'extension
            String lowerPath = outputPath.toLowerCase();

            if (lowerPath.endsWith(".xspf")) {
                writer.writeXSPF(tracks, outputPath);
            } else if (lowerPath.endsWith(".jspf") || lowerPath.endsWith(".json")) {
                writer.writeJSPF(tracks, outputPath);
            } else if (lowerPath.endsWith(".m3u8") || lowerPath.endsWith(".m3u")) {
                writer.writeM3U8(tracks, outputPath);
            } else {
                // Format par défaut : XSPF
                System.out.println("Format non reconnu, utilisation du format XSPF par défaut.");
                writer.writeXSPF(tracks, outputPath);
            }
        }
    }


    /**
     * Affiche l'aide et les instructions d'utilisation du programme.
     * <p>
     * Liste toutes les options disponibles avec des exemples d'utilisation.
     * </p>
     */
    private static void showHelp() {
        System.out.println("=== Aide cli.CLI ===");
        System.out.println("-h               : afficher l'aide");
        System.out.println("-f <fichier>     : analyser un fichier MP3");
        System.out.println("-d <dossier>     : scanner un dossier et créer une playlist");
        System.out.println("-o <fichier>     : exporter la playlist (XSPF, M3U8, JSPF)");
        System.out.println();
        System.out.println("Exemples :");
        System.out.println("  java -jar cli.jar -f music.mp3");
        System.out.println("  java -jar cli.jar -d ./music/");
        System.out.println("  java -jar cli.jar -d ./music/ -o playlist.xspf");
    }
}