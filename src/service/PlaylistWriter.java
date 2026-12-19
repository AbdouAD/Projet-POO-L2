package service;
import modele.Mp3Metadata;
import modele.Track;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Service d'écriture de playlists dans différents formats.
 * <p>
 * Supporte trois formats de playlist :
 * </p>
 * <ul>
 *   <li>XSPF (XML Shareable Playlist Format) - Format XML standard</li>
 *   <li>M3U8 (Extended M3U UTF-8) - Format texte simple largement supporté</li>
 *   <li>JSPF (JSON Shareable Playlist Format) - Format JSON</li>
 * </ul>
 *
 * @author Votre Nom
 * @version 1.0
 * @since 2025
 * @see <a href="https://xspf.org/">XSPF Specification</a>
 */
public class PlaylistWriter {

    /**
     * Génère une playlist au format XSPF (XML).
     * <p>
     * Le format XSPF est un format XML standardisé pour les playlists.
     * Il inclut les métadonnées complètes de chaque morceau (titre, artiste, album, durée).
     * </p>
     * <p>
     * Format de sortie validable sur : <a href="https://validator.xspf.org/">validator.xspf.org</a>
     * </p>
     *
     * @param tracks La liste des morceaux à inclure dans la playlist
     * @param outputPath Le chemin du fichier de sortie (.xspf)
     */
    public void writeXSPF(List<Track> tracks, String outputPath) {
        try (FileWriter writer = new FileWriter(outputPath)) {

            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<playlist version=\"1\" xmlns=\"http://xspf.org/ns/0/\">\n");
            writer.write("  <trackList>\n");

            for (Track t : tracks) {
                writer.write("    <track>\n");
                writer.write("      <location>file://" + escapeURL(t.getFile().getAbsolutePath()) + "</location>\n");

                if (t.getMetadata() != null) {
                    if (t.getMetadata().getTitle() != null)
                        writer.write("      <title>" + escapeXML(t.getMetadata().getTitle()) + "</title>\n");

                    if (t.getMetadata().getArtist() != null)
                        writer.write("      <creator>" + escapeXML(t.getMetadata().getArtist()) + "</creator>\n");

                    if (t.getMetadata().getAlbum() != null)
                        writer.write("      <album>" + escapeXML(t.getMetadata().getAlbum()) + "</album>\n");

                    // Durée en millisecondes pour XSPF
                    if (t.getMetadata().getDuration() > 0)
                        writer.write("      <duration>" + t.getMetadata().getDuration() + "</duration>\n");
                }

                writer.write("    </track>\n");
            }

            writer.write("  </trackList>\n");
            writer.write("</playlist>\n");

            System.out.println("✓ Playlist XSPF générée : " + outputPath);

        } catch (IOException e) {
            System.err.println("Erreur écriture XSPF : " + e.getMessage());
        }
    }


    /**
     * Génère une playlist au format JSPF (JSON).
     * <p>
     * Le format JSPF est l'équivalent JSON du format XSPF.
     * Il est facilement lisible par les applications web et JavaScript.
     * </p>
     *
     * @param tracks La liste des morceaux à inclure dans la playlist
     * @param outputPath Le chemin du fichier de sortie (.jspf ou .json)
     */
    public void writeJSPF(List<Track> tracks, String outputPath) {
        try (FileWriter writer = new FileWriter(outputPath)) {

            writer.write("{\n");
            writer.write("  \"playlist\": {\n");
            writer.write("    \"track\": [\n");

            for (int i = 0; i < tracks.size(); i++) {
                Track t = tracks.get(i);

                writer.write("      {\n");
                writer.write("        \"location\": \"file://" + escapeJSON(t.getFile().getAbsolutePath()) + "\"");

                if (t.getMetadata() != null) {
                    if (t.getMetadata().getTitle() != null)
                        writer.write(",\n        \"title\": \"" + escapeJSON(t.getMetadata().getTitle()) + "\"");

                    if (t.getMetadata().getArtist() != null)
                        writer.write(",\n        \"creator\": \"" + escapeJSON(t.getMetadata().getArtist()) + "\"");

                    if (t.getMetadata().getAlbum() != null)
                        writer.write(",\n        \"album\": \"" + escapeJSON(t.getMetadata().getAlbum()) + "\"");

                    // Durée en millisecondes pour JSPF
                    if (t.getMetadata().getDuration() > 0)
                        writer.write(",\n        \"duration\": " + t.getMetadata().getDuration());
                }

                writer.write("\n      }");

                if (i < tracks.size() - 1)
                    writer.write(",");

                writer.write("\n");
            }

            writer.write("    ]\n");
            writer.write("  }\n");
            writer.write("}\n");

            System.out.println("✓ Playlist JSPF générée : " + outputPath);

        } catch (IOException e) {
            System.err.println("Erreur écriture JSPF : " + e.getMessage());
        }
    }


    /**
     * Génère une playlist au format M3U8 (Extended M3U UTF-8).
     * <p>
     * Le format M3U8 est un format texte simple largement supporté par
     * la plupart des lecteurs multimédia (VLC, iTunes, Winamp, etc.).
     * Chaque ligne #EXTINF contient la durée (en secondes) et les informations du morceau.
     * </p>
     *
     * @param tracks La liste des morceaux à inclure dans la playlist
     * @param outputPath Le chemin du fichier de sortie (.m3u8 ou .m3u)
     */
    public void writeM3U8(List<Track> tracks, String outputPath) {
        try (FileWriter writer = new FileWriter(outputPath)) {

            writer.write("#EXTM3U\n");

            for (Track t : tracks) {
                // Durée en SECONDES pour M3U8 (important !)
                int durationSec = -1;

                if (t.getMetadata() != null && t.getMetadata().getDuration() > 0) {
                    durationSec = (int)(t.getMetadata().getDuration() / 1000);
                }

                String artist = "Unknown";
                String title = t.getFile().getName();

                if (t.getMetadata() != null) {
                    if (t.getMetadata().getArtist() != null)
                        artist = t.getMetadata().getArtist();

                    if (t.getMetadata().getTitle() != null)
                        title = t.getMetadata().getTitle();
                }

                writer.write("#EXTINF:" + durationSec + "," + artist + " - " + title + "\n");
                writer.write(t.getFile().getAbsolutePath() + "\n");
            }

            System.out.println("✓ Playlist M3U8 générée : " + outputPath);

        } catch (IOException e) {
            System.err.println("Erreur écriture M3U8 : " + e.getMessage());
        }
    }


    /**
     * Échappe les caractères spéciaux XML.
     * <p>
     * Remplace les caractères qui ont une signification spéciale en XML
     * par leurs entités correspondantes pour éviter les erreurs de parsing.
     * </p>
     *
     * @param s La chaîne à échapper
     * @return La chaîne échappée, ou une chaîne vide si s est null
     */
    private String escapeXML(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    /**
     * Échappe les caractères spéciaux JSON.
     * <p>
     * Remplace les caractères qui doivent être échappés en JSON
     * (backslash, guillemets, retours à la ligne, etc.).
     * </p>
     *
     * @param s La chaîne à échapper
     * @return La chaîne échappée, ou une chaîne vide si s est null
     */
    private String escapeJSON(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * Échappe les espaces dans les URLs (file://).
     * <p>
     * Remplace les espaces par %20 pour créer des URLs valides
     * selon la spécification RFC 3986.
     * </p>
     *
     * @param s Le chemin à échapper
     * @return Le chemin avec les espaces échappés, ou une chaîne vide si s est null
     */
    private String escapeURL(String s) {
        if (s == null) return "";
        return s.replace(" ", "%20");
    }
}