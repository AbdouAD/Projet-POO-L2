package cli;

import modele.Mp3Metadata;
import modele.Track;
import service.DirectoryScanner;
import service.Mp3MetadataExtractor;
import modele.Playlist;
import service.PlaylistWriter;

import java.io.File;
import java.util.List;

public class TestMain {

    public static void main(String[] args) {

        System.out.println("TEST EXTRACTION METADATA");

        // 1️⃣ Test extraction d'un fichier MP3
        File mp3File = new File("/Users/abdou/music/Meant To Be.mp3"); // chemin relatif ou absolu

        Mp3MetadataExtractor extractor = new Mp3MetadataExtractor();
        Mp3Metadata metadata = extractor.extract(mp3File);

        if (metadata != null) {
            System.out.println("Fichier : " + mp3File.getName());
            System.out.println("Titre   : " + metadata.getTitle());
            System.out.println("Artiste : " + metadata.getArtist());
            System.out.println("Album   : " + metadata.getAlbum());
            System.out.println("Durée   : " + metadata.getDuration() + " ms");
        } else {
            System.out.println("Impossible d'extraire les métadonnées");
        }

        System.out.println("\nTEST SCAN RÉCURSIF DOSSIER");

        // 2️⃣ Test scan récursif d’un dossier
        File musicDir = new File("/Users/abdou/Documents/music"); // dossier contenant des MP3

        DirectoryScanner scanner = new DirectoryScanner();
        List<Track> tracks = scanner.scanDirectory(musicDir);

        System.out.println("Nombre de fichiers MP3 trouvés : " + tracks.size());

        for (Track t : tracks) {
            System.out.println(t);
        }


        System.out.println("\n===== TEST PLAYLIST XSPF =====");

        Playlist playlist = new Playlist("Playlist de test");
        playlist.addTracks(tracks);

        File output = new File("playlist_test.xspf");

        PlaylistWriter writer = new PlaylistWriter();
        writer.writeXSPF(tracks, output.getAbsolutePath());

        System.out.println("Playlist générée : " + output.getAbsolutePath());
    }
}

