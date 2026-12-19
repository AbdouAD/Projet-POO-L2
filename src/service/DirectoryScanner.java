package service;

import modele.Mp3Metadata;
import modele.Track;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Service de scan de répertoires pour la recherche de fichiers MP3.
 * <p>
 * Ce service parcourt récursivement un répertoire et tous ses sous-répertoires
 * à la recherche de fichiers MP3 valides. Chaque fichier trouvé est validé
 * via le détecteur de type MIME avant d'extraire ses métadonnées.
 * </p>
 *
 * @author abdoulaye_diagne,sonia
 * @version 1.0
 */
public class DirectoryScanner {

    /** Extracteur de métadonnées MP3 */
    private Mp3MetadataExtractor extractor = new Mp3MetadataExtractor();

    /** Détecteur de type MIME pour validation des fichiers MP3 */
    private final MimeTypeDetector mimeDetector = new MimeTypeDetector();

    /**
     * Scanne un répertoire de manière récursive pour trouver tous les fichiers MP3.
     * <p>
     * Le scan s'effectue en profondeur : tous les sous-répertoires sont explorés.
     * Seuls les fichiers validés comme MP3 (via extension et type MIME) sont conservés.
     * </p>
     *
     * @param directory Le répertoire à scanner
     * @return Une liste de {@link Track} contenant tous les MP3 trouvés
     */
    public List<Track> scanDirectory(File directory) {

        List<Track> tracks = new ArrayList<>();

        if (directory == null || !directory.isDirectory()) {
            return tracks;
        }

        File[] files = directory.listFiles();
        if (files == null) {
            return tracks;
        }

        // Parcours des fichiers du dossier
        for (File file : files) {
            // Vérification si c'est un dossier
            if (file.isDirectory()) {
                // Récursion dans les sous-dossiers
                tracks.addAll(scanDirectory(file));
            }
            // Vérification si c'est bien un fichier mp3 (avec validation MIME)
            else if (mimeDetector.isMp3(file)) {
                Mp3Metadata metadata = extractor.extract(file);
                Track track = new Track(file, metadata);
                tracks.add(track);
            }
        }

        return tracks;
    }
}