package de.Gruppe_8_4.Multimodal_Explorer.Handlers;

import de.Gruppe_8_4.Multimodal_Explorer.Classes.Parser.SpeechParser;
import de.Gruppe_8_4.Multimodal_Explorer.Interfaces.ThreadHandler;
import org.apache.commons.io.IOUtils;
import org.bson.Document;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.net.URL;


public class DataCollectHandler implements ThreadHandler {
    private MongoDatabaseHandler mongoDatabaseHandler;

    private HashSet<String> indizies;

    private String bundestagProtokollURL = "https://www.bundestag.de/ajax/filterlist/de/services/opendata/866354-866354?limit=10&noFilterSet=true&offset=";
    private String bundestagBildURL = "https://www.bundestag.de/ajax/filterlist/de/abgeordnete/862712-862712?limit=12&noFilterSet=true&offset=";
    private String wahlperiode;

    /**
     * Constructor for DataCollectHandler
     *
     * @param mongoDatabaseHandler MongoDBHandler
     * @param Wahlperiode String
     * @author Nick Brandelski
     * @lastModified 25-02-2025
     */
    public DataCollectHandler(MongoDatabaseHandler mongoDatabaseHandler, String Wahlperiode) {
        this.mongoDatabaseHandler = mongoDatabaseHandler;
        this.wahlperiode = Wahlperiode;
    }

    /**
     * Run DataCollector as a Timer (Aufgabe 2d)
     *
     * @author Nick Brandelski
     * @lastModified 27-02-2025
     */
    public void run() {
        System.out.println("DataCollectHandler started");
        indizies = new HashSet<>();

        String[] jsonStruct = {"protocol"};
        HashSet<String> indizie_read = this.mongoDatabaseHandler.filterOccurencesinCollection("speech",
                "index",
                jsonStruct);
        indizies.addAll(indizie_read);

        checkURLS();

        int db_images = this.mongoDatabaseHandler.countDocuments("images");
        if (db_images == 0) {
            System.out.println("No Images in Database, starting Image Collection");
            getAllImages();
        }

        // https://stackoverflow.com/questions/2258066/run-a-java-function-after-a-specific-number-of-seconds
        new java.util.Timer().schedule(
                new java.util.TimerTask() {
                    @Override
                    public void run() {
                        checkURLS();
                    }
                }, 24*60*60*1000);
    }

    /**
     * Check all Bundestag Datapoints for new Data
     *
     * @author Nick Brandelski
     * @lastModified 27-02-2025
     */
    private void checkURLS() {
        HashMap<String, String> protocols = getXMLFilesfromPage(bundestagProtokollURL + "0");
        assert protocols != null;

        // "001" (HTML) != "1" (MongoDB) -> Integer.parseInt
        protocols.entrySet().removeIf(entry ->
                indizies.contains(String.valueOf(Integer.parseInt(entry.getKey()))));

        if (this.mongoDatabaseHandler.existsCollection("metadata")) {
            ArrayList<Integer> skipprotocols = (ArrayList<Integer>) this.mongoDatabaseHandler.getDocument("metadata", "0").get("skipping");
            protocols.entrySet().removeIf(entry ->
                    skipprotocols.contains(Integer.parseInt(entry.getKey())));
        }

        System.out.println("Anzahl neuer gefundenen Protokolle: " + protocols.size());
        if (protocols.size() > 0) {
            LocalFileHandler localFileHandler = new LocalFileHandler();
            try{
                byte[] dbt = IOUtils.toByteArray(
                        URI.create("https://www.bundestag.de/resource/blob/575720/100244acc72762143d8056e7d3190a96/dbtplenarprotokoll.dtd"));
                localFileHandler.saveTemporaryFile("dbtplenarprotokoll.dtd", dbt);
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Konnte DBT nicht speichern");
                return;
            }
            for (Map.Entry<String, String> entry : protocols.entrySet()) {
                String filename = entry.getValue().split("/")[
                        entry.getValue().split("/").length - 1];
                System.out.println("Getting Protocol: " + entry.getKey());
                try {
                    byte[] xml = IOUtils.toByteArray(URI.create(entry.getValue()));
                    localFileHandler.saveTemporaryFile(filename, xml);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                try{
                    SpeechParser parser = new SpeechParser(this.mongoDatabaseHandler);
                    parser.parseSpeech(localFileHandler.readTemporaryFile(filename));
                    localFileHandler.deleteTemporaryFile(filename);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            localFileHandler.deleteTemporaryFile("dbtplenarprotokoll.dtd");
        }
    }

    /**
     * Get all Images and save them to MongoDB
     *
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    private void getAllImages() {
        try {
            int offset = 0;
            String html = IOUtils.toString(URI.create(bundestagBildURL + offset), StandardCharsets.UTF_8);
            System.out.println("Getting Images");
            while (html.contains(".jpg") || html.contains(".jpeg") || html.contains(".png")) {
                System.out.println(bundestagBildURL + offset);
                String[] jpgs = html.split("data-img-md-normal=\"");
                jpgs = Arrays.copyOfRange(jpgs, 1, jpgs.length);
                for (String jpg : jpgs) {
                    String fileurl = jpg.split("\"")[0];
                    String name = fileurl.split("/")[
                            fileurl.split("/").length-1].split("\\.")[0];
                    String firstname = name.split("_")[1];
                    String lastname = name.split("_")[0];

                    ArrayList<Document> names = this.mongoDatabaseHandler.filterStringOccurences("speaker", "name", new String[]{}, lastname);
                    Document speaker = null;
                        if (names.size() > 1) {
                            int countSize = 0;
                            int idx = 0;
                            for (Document nameDoc : names) {
                                if (nameDoc.getString("firstName").toLowerCase().equals(firstname)) {
                                    countSize++;
                                    idx = names.indexOf(nameDoc);
                                }
                            }
                            if (countSize > 1) {
                                //System.out.println("Given the Image Name, we could not find the correct Person");
                            } else if (countSize == 1) {
                                speaker = names.get(idx);
                            } else {
                                //System.out.println("Given the Image Name, we could not find the correct Person");
                                continue;
                            }
                        }
                        else if (names.size() == 1) {
                                speaker = names.get(0);
                        } else {
                            continue;
                        }
                        if (speaker == null) {
                            continue;
                        }
                    Document image = new Document();
                    image.append("_id", speaker.getString("_id"));
                    image.append("imageURL", fileurl);
                    image.append("fileSize", IOUtils.toString(URI.create(fileurl)).getBytes().length);
                    image.append("fileType", fileurl.split("\\.")[
                            fileurl.split("\\.").length-1]);

                    this.mongoDatabaseHandler.insertDocument("images", image);
                }
                offset += 12;
                html = IOUtils.toString(URI.create(bundestagBildURL + offset), StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            //e.printStackTrace();
            System.out.println("Could not get Images");
        }

        System.out.println("Loaded Images into DB: " + this.mongoDatabaseHandler.countDocuments("images"));
    }

    /**
     * Get All XML Files from HTML Page with Protocol index
     *
     * @param url String - Start URL with offset 0
     * @author Nick Brandelski
     * @lastModified 27-02-2025
     */
    private HashMap<String, String> getXMLFilesfromPage(String url) {
        try {
            HashMap<String, String> xmlFiles = new HashMap<>();

            String html = IOUtils.toString(URI.create(url), StandardCharsets.UTF_8);
            int offset = 0;
            while (html.contains(".xml")){
                String[] xmls = html.split("href=\"");
                for (String xml : xmls) {
                    if (xml.contains(".xml")) {
                        String fileurl = xml.split("\"")[0];
                        String filename = fileurl.split("/")[
                                fileurl.split("/").length-1].split(".xml")[0];
                        String protocolIndex = filename.substring(2);
                        xmlFiles.put(protocolIndex, fileurl);
                    }
                }
                offset += 10;
                html = IOUtils.toString(URI.create(bundestagProtokollURL + offset), StandardCharsets.UTF_8);
            }
            return xmlFiles;
        } catch (Exception e) {
            //e.printStackTrace();
            System.out.println("Could not get Data from URL: " + url);
        }
        return null;
    }
    /**
     * Lädt ein Video von einer angegebenen URL herunter und speichert es lokal im Verzeichnis
     * 'src/main/resources/videos/'. Falls das Video bereits vorhanden ist, wird der Download übersprungen.
     *
     * @param videoName Name, unter dem das Video gespeichert werden soll (ohne Dateiendung)
     * @param videoUrl  URL des Videos, das heruntergeladen werden soll
     * @lastModified 18.03.2025
     * @author Leo Steiner
     */
    public void downloadAndStoreVideo(String videoName, String videoUrl) {
        // Speicherpfad in resources/videos/
        String directoryPath = "multimodal-parliament-explorer/src/main/resources/static/videos/";
        String localPath = directoryPath + videoName + ".mp4";  // Speichert mit dem gewünschten Namen

        // Falls das Video bereits existiert, nicht erneut herunterladen
        File videoFile = new File(localPath);
        if (videoFile.exists()) {
            System.out.println("Video existiert bereits: " + localPath);
            return;
        }

        // Falls der Ordner nicht existiert, erstelle ihn
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            directory.mkdirs();
            System.out.println("Verzeichnis 'src/main/resources/static/videos/' wurde erstellt.");
        }

        try (InputStream in = new URL(videoUrl).openStream();
             FileOutputStream out = new FileOutputStream(localPath)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            System.out.println("Video erfolgreich heruntergeladen: " + localPath);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
