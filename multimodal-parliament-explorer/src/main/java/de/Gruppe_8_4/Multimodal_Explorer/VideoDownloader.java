package de.Gruppe_8_4.Multimodal_Explorer;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import de.Gruppe_8_4.Multimodal_Explorer.Handlers.DataCollectHandler;

import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Klasse zum Test-Download von Videos basierend auf einer JSON-Datei mit Video-URLs.
 * Die Videos werden heruntergeladen und lokal gespeichert.
 *
 * @author Leo Steiner
 */
public class VideoDownloader {

    /**
     * Interne Klasse zur Abbildung der Video-Daten aus der JSON-Datei.
     */
    static class VideoData {
        String name;      // Name der Videodatei (wird als Speichername genutzt)
        String url;       // URL zum Herunterladen des Videos
        String redner_id; // Redner-ID (optional für den Download-Prozess)
    }

    /**
     * Führt den Download-Prozess der Videos durch.
     */
    public void run() {
        downloadVideos();
    }

    /**
     * Liest die JSON-Datei mit den Video-Informationen ein und lädt die Videos herunter.
     * Der Download erfolgt über die DataCollectHandler-Klasse.
     *
     * @author Leo Steiner
     */
    public void downloadVideos() {
        String jsonFilePath = "multimodal-parliament-explorer/src/main/resources/sitzung_196_top_5.json";

        // DataCollectHandler für den Download initialisieren (Jahrgang optional übergeben)
        DataCollectHandler dataCollectHandler = new DataCollectHandler(null, "20");

        try (FileReader reader = new FileReader(jsonFilePath)) {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<VideoData>>() {}.getType();

            // Lade die Video-Daten aus der JSON-Datei
            List<VideoData> videos = gson.fromJson(reader, listType);

            // Lade und speichere jedes Video
            for (VideoData video : videos) {
                System.out.println("Lade Video herunter: " + video.name);
                dataCollectHandler.downloadAndStoreVideo(video.name, video.url);
            }

        } catch (IOException e) {
            System.err.println("Fehler beim Lesen der JSON-Datei oder beim Download.");
            e.printStackTrace();
        }
    }
}
