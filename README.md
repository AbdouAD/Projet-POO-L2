# Playlist MP3 – Application Java (POO, L2 informatique)

Application Java de gestion de fichiers MP3 et de playlists, réalisée en binôme dans le cadre
du module **Programmation orientée objet** de la L2 informatique à CY Cergy Paris Université.

Membres : **Abdoulaye Diagne**, **Sonia Zeghbib** (groupe C)

![Interface graphique](docs/interface-swing.png)

## Fonctionnalités

- Extraction des métadonnées MP3 (tags ID3v1 / ID3v2) : titre, artiste, album, année, durée, pochette
- Exploration d'un dossier (et de ses sous-dossiers) pour constituer une playlist
- Ajout, suppression et consultation des morceaux
- Export des playlists aux formats **XSPF**, **M3U8** et **JSPF**
- Deux modes d'utilisation :
  - **CLI** (ligne de commande) : rapide et automatisable
  - **GUI** (Swing) : interface graphique avec traitement en arrière-plan (`SwingWorker`)

## Architecture

Architecture **MVC** avec une séparation nette entre le cœur métier et les interfaces :

| Package | Rôle |
|---|---|
| `modele` | `Track`, `Playlist`, `Mp3Metadata` |
| `service` | `Mp3MetadataExtractor`, `DirectoryScanner`, `PlaylistWriter`, `MimeTypeDetector` |
| `cli` | Interface en ligne de commande (`CLI`) |
| `gui.view` / `gui.controller` | Vue Swing (`MainView`) et contrôleur (`PlaylistController`) |

![Diagramme de classes](docs/diagramme-classes.png)

La lecture des tags MP3 utilise la bibliothèque [mp3agic](https://github.com/mpatric/mp3agic) (`lib/mp3agic-0.9.1.jar`).

## Lancer le projet

Prérequis : Java 17 ou plus.

```bash
# Compilation
mkdir -p out
javac -d out -cp lib/mp3agic-0.9.1.jar $(find src -name "*.java")

# Interface graphique
java -cp out:lib/mp3agic-0.9.1.jar gui.GUI

# Ligne de commande
java -cp out:lib/mp3agic-0.9.1.jar cli.CLI -h
java -cp out:lib/mp3agic-0.9.1.jar cli.CLI -f musique.mp3
java -cp out:lib/mp3agic-0.9.1.jar cli.CLI -d ./musique/ -o playlist.xspf
```

Sous Windows, remplacer `:` par `;` dans le classpath.

## Options de la CLI

| Option | Effet |
|---|---|
| `-h`, `--help` | Affiche l'aide |
| `-f <fichier>` | Analyse un fichier MP3 et affiche ses métadonnées |
| `-d <dossier>` | Scanne un dossier et crée une playlist |
| `-o <fichier>` | Exporte la playlist (extension `.xspf`, `.m3u8` ou `.jspf`) |

## Documentation

- Rapport du projet : [`rapport/rapport-projet-mp3.pdf`](rapport/rapport-projet-mp3.pdf)
- Cas d'utilisation : [`docs/cas-utilisation.png`](docs/cas-utilisation.png)
