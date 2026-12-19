package modele;
/**
 * Représente les métadonnées d'un fichier audio MP3.
 * Cette classe sert de modèle de données pour stocker
 * les informations extraites d'un fichier MP3 telles que
 * le titre, l'artiste, l'album, l'année, la durée et la pochette.
 * Elle est utilisée par les services d'extraction et
 * les interfaces utilisateur (mode console).
 *
 * @author Abdoulaye_Diagne,Sonia.
 * @version 1.0
 */


public class Mp3Metadata {

    private String title;
    private String artist;
    private String album;
    private String year;
    private long duration;  // en millisecondes
    private byte[] cover;   // faut voir


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public byte[] getCover() {
        return cover;
    }

    public void setCover(byte[] cover) {
        this.cover = cover;
    }
}



