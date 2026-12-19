package service;

import com.mpatric.mp3agic.ID3v1;
import com.mpatric.mp3agic.ID3v2;
import com.mpatric.mp3agic.Mp3File;
import modele.Mp3Metadata;

import java.io.File;

/**
 * Service d'extraction des métadonnées MP3.
 * <p>
 * Utilise la bibliothèque mp3agic pour lire les tags ID3v1 et ID3v2
 * des fichiers MP3 et extraire les informations (titre, artiste, album, etc.).
 * </p>
 *
 * @author abdoulaye_diagne,sonia
 * @version 1.0
 * @since 2025
 */
public class Mp3MetadataExtractor {

    /**
     * Extrait les métadonnées d'un fichier MP3.
     * <p>
     * Priorité d'extraction :
     * </p>
     * <ol>
     *   <li>Tags ID3v2 (plus récents et complets)</li>
     *   <li>Tags ID3v1 (si ID3v2 non disponible)</li>
     * </ol>
     * <p>
     * Les informations extraites incluent :
     * </p>
     * <ul>
     *   <li>Titre</li>
     *   <li>Artiste</li>
     *   <li>Album</li>
     *   <li>Année</li>
     *   <li>Durée (en millisecondes)</li>
     *   <li>Pochette d'album (uniquement avec ID3v2)</li>
     * </ul>
     *
     * @param file Le fichier MP3 à analyser
     * @return Un objet {@link } contenant les métadonnées, ou null en cas d'erreur
     */
    public Mp3Metadata extract(File file) {

        if (file == null || !file.exists() || !file.getName().toLowerCase().endsWith(".mp3")) {
            System.out.println("Not an MP3 file: " + file);
            return null;
        }

        try {
            Mp3File mp3file = new Mp3File(file);
            Mp3Metadata meta = new Mp3Metadata();

            // Priorité aux tags ID3v2, puis ID3v1
            if (mp3file.hasId3v2Tag()) {
                ID3v2 id3v2Tag = mp3file.getId3v2Tag();

                meta.setTitle(id3v2Tag.getTitle());
                meta.setArtist(id3v2Tag.getArtist());
                meta.setAlbum(id3v2Tag.getAlbum());
                meta.setYear(id3v2Tag.getYear());

                // Récupération de la pochette d'album à voir ...
                byte[] imageData = id3v2Tag.getAlbumImage();
                if (imageData != null) {
                    meta.setCover(imageData);
                }

            } else if (mp3file.hasId3v1Tag()) {
                ID3v1 id3v1Tag = mp3file.getId3v1Tag();

                meta.setTitle(id3v1Tag.getTitle());
                meta.setArtist(id3v1Tag.getArtist());
                meta.setAlbum(id3v1Tag.getAlbum());
                meta.setYear(id3v1Tag.getYear());
            }

            // Durée en millisecondes
            long durationInSeconds = mp3file.getLengthInSeconds();
            meta.setDuration(durationInSeconds * 1000);

            return meta;

        } catch (Exception e) {
            System.err.println("Cannot extract metadata: " + file.getName() + " - " + e.getMessage());
            return null;
        }
    }
}