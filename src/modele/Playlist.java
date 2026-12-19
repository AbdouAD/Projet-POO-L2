package modele;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente une playlist de morceaux MP3.
 * <p>
 * Une playlist contient un nom et une liste ordonnée de morceaux ({@link Track}).
 * </p>
 *
 * @author abdouaye_diagne,sonia
 * @version 1.0
 * @since 2025
 */
public class Playlist {

    /** Le nom de la playlist */
    private String name;

    /** La liste des morceaux de la playlist */
    private List<Track> tracks = new ArrayList<>();

    /**
     * Constructeur d'une playlist.
     *
     * @param name Le nom de la playlist
     */
    public Playlist(String name) {
        this.name = name;
    }

    /**
     * Ajoute un morceau à la playlist.
     *
     * @param track Le morceau à ajouter
     */
    public void addTrack(Track track) {
        tracks.add(track);
    }

    /**
     * Ajoute plusieurs morceaux à la playlist.
     *
     * @param tracks La liste des morceaux à ajouter
     */
    public void addTracks(List<Track> tracks) {
        this.tracks.addAll(tracks);
    }

    /**
     * Obtient le nom de la playlist.
     *
     * @return Le nom de la playlist
     */
    public String getName() {
        return name;
    }

    /**
     * Obtient la liste des morceaux de la playlist.
     *
     * @return La liste des morceaux
     */
    public List<Track> getTracks() {
        return tracks;
    }
}