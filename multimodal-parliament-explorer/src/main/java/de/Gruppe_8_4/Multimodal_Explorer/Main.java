package de.Gruppe_8_4.Multimodal_Explorer;

import de.Gruppe_8_4.Multimodal_Explorer.Handlers.*;
import de.Gruppe_8_4.Multimodal_Explorer.extra.MongoDBConfig;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speaker;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.SpeakerImage;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speech;
import de.Gruppe_8_4.Multimodal_Explorer.Handlers.DataCollectHandler;
import de.Gruppe_8_4.Multimodal_Explorer.Handlers.ExportHandler;

import de.Gruppe_8_4.Multimodal_Explorer.Nlp.NlpHandler;
import de.Gruppe_8_4.Multimodal_Explorer.Nlp.XmiParser;
import org.apache.uima.cas.CASException;
import org.apache.uima.resource.ResourceInitializationException;
import org.bson.Document;


import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.util.*;

public class Main {
    private static MongoDatabaseHandler mongoDatabaseHandler;
    private static DataCollectHandler dataCollectHandler;

    private static HashMap<String, Speaker> speakers;
    private static HashMap<String,Speech> speeches;
    private static HashMap<String,SpeakerImage> images;

    // NLP
    private static NlpHandler nlpHandler;


    /**
     * Entry Point
     *
     * @param args Input arguments
     * @author Nick Brandelski
     * @lastModified 24-02-2025
     */
    public static void main(String[] args) throws Exception {
        System.out.println("Starting Parliament Explorer");
        initExplorer();
        new VideoDownloader().run();   // Videos herunterladen
        RESTHandler restHandler = new RESTHandler(mongoDatabaseHandler);
        restHandler.start();
        System.out.println("---------------------------------------------------------------------------------------");
        System.out.println("Bitte öffnen Sie http://localhost:7070/ in Ihrem Browser um loszulegen.");
        System.out.println("Für die Dokumentation der REST API öffnen Sie http://localhost:7070/api-docs");
//        readSpeeches();
//        readSpeakers();
//        readImages();
//        restHandler.insertDatatoHandler(speakers, speeches, images);


        // Running NLP analysis.
        nlpHandler = new NlpHandler(mongoDatabaseHandler);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Do you want to read and upload XMI files to MongoDB? (y/n): ");
        String answer = scanner.nextLine().trim().toLowerCase();

        if (answer.equals("y") || answer.equals("yes")) {
            System.out.println("Reading and uploading XMI files to MongoDB...");
            XmiParser.parseXmiFilesAndSave(mongoDatabaseHandler);
        }

        System.out.print("Do you want to run NLP analysis on speeches and upload it to MongoDB? (y/n): ");
        answer = scanner.nextLine().trim().toLowerCase();

        if (answer.equals("y") || answer.equals("yes")) {
            System.out.println("Analysing speeches and uploading to MongoDB...");
            nlpHandler.processTextAndSaveToDB(speeches);
        }

        System.out.print("Do you want to run NLP analysis on videos and upload it to MongoDB? (y/n): ");
        answer = scanner.nextLine().trim().toLowerCase();

        if (answer.equals("y") || answer.equals("yes")) {
            System.out.println("Analysing videos and uploading to MongoDB...");
            nlpHandler.processVideosAndSaveToDB(speeches);
        }

        scanner.close();

        /*ExportHandler export = new ExportHandler(mongoDatabaseHandler, speakers, speeches, images);
        ArrayList<String> speechIDs = new ArrayList<>();
        speechIDs.add("ID201500100");
        speechIDs.add("ID201500200");
        speechIDs.add("ID201500300");
        export.exportReden(speechIDs);*/

    }

    /**
     * Initializing MongoDB, loading Classes and preparing to serve Client
     *
     * @author Nick Brandelski
     * @lastModified 25-02-2025
     */
    public static void initExplorer(){
        System.out.println("Initializing...");
        // PPR_WiSe24_Project_8_4
        Properties mongoprop = readProperties("PPR_WiSe24_Project_8_4.txt");
        if (mongoprop == null) {
            System.out.println("Closing Application...");
            return;
        }

        mongoDatabaseHandler = new MongoDatabaseHandler(new MongoDBConfig(mongoprop));

//        dataCollectHandler = new DataCollectHandler(mongoDatabaseHandler, "20");
//        dataCollectHandler.run();
    }

    /**
     * Read Speakers from DB
     * IMPORTED AND REWRITTEN FROM Übung 4 - Nick Brandelski
     *
     * @author Nick Brandelski
     * @lastModified 01-03-2025
     */
    public static void readSpeakers() {
        System.out.println("Reading Speakers...");

        speakers = new HashMap<>();

        List<Document> speakersDB = mongoDatabaseHandler.getDocuments("speaker");
        for (org.bson.Document speakerDoc : speakersDB) {
            Speaker speaker = new Speaker(speakerDoc);
            speakers.put(speaker.getID(), speaker);
        }
    }

    /**
     * Read Images from DB
     * IMPORTED AND REWRITTEN FROM Übung 4 - Nick Brandelski
     *
     * @author Nick Brandelski
     * @lastModified 02-03-2025
     */
    public static void readImages() {
        System.out.println("Reading Images...");

        images = new HashMap<>();

        List<Document> imagesDB = mongoDatabaseHandler.getDocuments("images");
        for (org.bson.Document imageDB : imagesDB) {
            SpeakerImage image = new SpeakerImage(imageDB);
            images.put(image.getID(), image);
        }
    }

    /**
     * Read Speeches from DB
     * IMPORTED AND REWRITTEN FROM Übung 4 - Nick Brandelski
     *
     * @author Nick Brandelski
     * @lastModified 02-03-2025
     */
    public static void readSpeeches() {
        System.out.println("Reading speeches...");

        speeches = new HashMap<>();

        List<Document> speechesDB = mongoDatabaseHandler.getDocuments("speech");
        for (org.bson.Document speechDB : speechesDB) {
            Speech speech = new Speech(speechDB);
            speeches.put(speech.getID(), speech);
        }

    }

    /**
     * Read TXT Files as Properties from resources/ Folder
     *
     * @param file String - Filename in resources Folder
     * @author Nick Brandelski
     * @lastModified 25-02-2025
     */
    public static Properties readProperties(String file) {
        Properties properties = new Properties();
        try (InputStream input = Main.class.getClassLoader().getResourceAsStream(file)) {
            if (input == null) {
                System.out.println("Could not find " + file );
                return null;
            }
            properties.load(input);
        } catch (IOException e) {
            //e.printStackTrace();
            System.out.println("Could not locate Resource " + file );
        }
        return properties;
    }

    /**
     * For Debugging Purposes - Copy Source Database to Target Database
     * WARNING: This will clear the Target Database, so data will be lost!
     *
     * @author Nick Brandelski
     * @lastModified 25-02-2025
     */
    public static void debugCopySourceDB(){
        // Select collections, that exist in Source, to copy from
         String[] collections = {"speaker", "speech"};
         Properties source = readProperties("Local_Source.txt");

         mongoDatabaseHandler.debugClearAllTargetCollectionsAndCopySource(collections, source);
         mongoDatabaseHandler.createCollection("images");
    }
}
