package service;

import com.mpatric.mp3agic.Mp3File;

import java.io.File;

/**
 * Service de détection du type MIME des fichiers MP3.
 * <p>
 * Utilise mp3agic pour valider qu'un fichier est bien un fichier MP3 valide,
 * en vérifiant à la fois l'extension et la structure interne du fichier.
 * </p>
 *
 * @author abdoulaye_diagne,sonia
 * @version 1.0
 */
public class MimeTypeDetector {

    /**
     * Vérifie si un fichier est un fichier MP3 valide.
     * <p>
     * La vérification s'effectue en deux étapes :
     * </p>
     * <ol>
     *   <li>Vérification de l'extension (.mp3)</li>
     *   <li>Tentative de lecture du fichier avec mp3agic pour valider sa structure</li>
     * </ol>
     *
     * @param file Le fichier à vérifier
     * @return true si le fichier est un MP3 valide, false sinon
     */
    public boolean isMp3(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }

        // Vérification de l'extension
        if (!file.getName().toLowerCase().endsWith(".mp3")) {
            return false;
        }

        // Vérification en tentant de lire le fichier avec mp3agic
        try {
            Mp3File mp3file = new Mp3File(file);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}