package modele;

import java.io.File;

/**
 * Représente un morceau de musique MP3.
 * <p>
 * Cette classe associe un fichier MP3 physique à ses métadonnées extraites.
 * Elle fournit une représentation textuelle formatée pour l'affichage.
 * </p>
 *
 * @author abdoulaye_diagne;sonia
 * @version 1.0
 */
public class Track {

    /** Le fichier MP3 phisyque */
    private File file;

    /** Les métadonnées du morceau */
    private Mp3Metadata metadata;

    /**
     * Constructeur d'un morceau.
     *
     * @param file Le fichier MP3
     * @param metadata Les métadonnées associées
     */
    public Track(File file, Mp3Metadata metadata) {
        this.file = file;
        this.metadata = metadata;
    }

    /**
     * Obtient le fichier MP3.
     *
     * @return Le fichier MP3
     */
    public File getFile() {
        return file;
    }

    /**
     * Obtient les métadonnées du morceau.
     *
     * @return Les métadonnées, ou null si non disponibles
     */
    public Mp3Metadata getMetadata() {
        return metadata;
    }

    /**
     * Génère un nom d'affichage formaté pour le morceau.
     * <p>
     * Format : "Artiste | Album | Titre | Année"
     * </p>
     * <p>
     * Si certaines métadonnées sont manquantes, des valeurs par défaut sont utilisées :
     * </p>
     * <ul>
     *   <li>Artiste : "Unknown Artist"</li>
     *   <li>Album : "Unknown Album"</li>
     *   <li>Titre : nom du fichier</li>
     *   <li>Année : "Unknown Year"</li>
     * </ul>
     *
     * @return Une chaîne formatée représentant le morceau
     */
    public String getDisplayName() {

        if (metadata == null) {
            return file.getName();
        }

        String artist = metadata.getArtist() != null ? metadata.getArtist() : "Unknown Artist";
        String album  = metadata.getAlbum()  != null ? metadata.getAlbum()  : "Unknown Album";
        String title  = metadata.getTitle()  != null ? metadata.getTitle()  : file.getName();
        String year   = metadata.getYear()   != null ? metadata.getYear()   : "Unknown Year";

        return artist + " | " + album + " | " + title + " | " + year;
    }

    /**
     * Retourne une représentation textuelle du morceau.
     *
     * @return Le nom d'affichage formaté
     * @see #getDisplayName()
     */
    @Override
    public String toString() {
        return getDisplayName();
    }
}