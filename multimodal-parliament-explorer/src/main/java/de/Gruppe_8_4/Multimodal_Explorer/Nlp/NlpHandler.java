package de.Gruppe_8_4.Multimodal_Explorer.Nlp;

import com.mongodb.client.MongoCollection;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speech;
import de.Gruppe_8_4.Multimodal_Explorer.Handlers.MongoDatabaseHandler;
import de.tudarmstadt.ukp.dkpro.core.api.metadata.type.DocumentMetaData;
import org.apache.uima.cas.CASException;
import org.apache.uima.fit.util.JCasUtil;
import org.apache.uima.jcas.JCas;
import org.bson.Document;
import org.texttechnologylab.DockerUnifiedUIMAInterface.DUUIComposer;
import org.texttechnologylab.DockerUnifiedUIMAInterface.driver.DUUIRemoteDriver;
import org.texttechnologylab.DockerUnifiedUIMAInterface.driver.DUUIUIMADriver;
import org.texttechnologylab.DockerUnifiedUIMAInterface.lua.DUUILuaContext;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.mongodb.client.model.Projections.*;
import static de.Gruppe_8_4.Multimodal_Explorer.Nlp.NlpHelper.videoToJCas;

/**
 * Processes text and video data using an NLP pipeline and saves results to MongoDB.
 * <p>
 * This class uses external services (SpaCy, GerVader, ParlBERT, WhisperX) via a DUUIComposer
 * and then stores the analysis in MongoDB.
 * </p>
 *
 * @author Chingis Shamuratov
 * @author Leo Steiner
 */
public class NlpHandler {

    /**
     * The composer used to build and run the NLP pipeline.
     */
    private static DUUIComposer composer = null;

    /**
     * Number of worker threads for the pipeline.
     */
    private final static int workers = 1;

    /**
     * The MongoDB handler used to save analysis results.
     */
    MongoDatabaseHandler mongoDatabaseHandler;

    /**
     * Creates a new NlpHandler.
     *
     * @param mongoDatabaseHandler the MongoDB handler for saving documents.
     * @throws IOException        if there is an I/O error.
     * @throws URISyntaxException if a URI is invalid.
     * @author Chingis Shamuratov
     */
    public NlpHandler(MongoDatabaseHandler mongoDatabaseHandler) throws IOException, URISyntaxException {
        this.mongoDatabaseHandler = mongoDatabaseHandler;

        // Create a Lua context with JSON support.
        DUUILuaContext ctx = new DUUILuaContext().withJsonLibrary();

        // Set up the DUUIComposer.
        composer = new DUUIComposer()
                .withSkipVerification(true)
                .withLuaContext(ctx)
                .withWorkers(workers);

        // Initialize UIMA drivers.
        DUUIUIMADriver uima_driver = new DUUIUIMADriver();
        DUUIRemoteDriver remoteDriver = new DUUIRemoteDriver();

        // Add the drivers to the composer.
        composer.addDriver(uima_driver, remoteDriver);
    }

    /**
     * Processes a list of Speech objects that have not been processed yet.
     * For each speech, it runs the NLP pipeline and saves the results to MongoDB.
     *
     * @param speechList the list of Speech objects to process.
     * @throws CASException if an error occurs during CAS conversion or processing.
     * @author Chingis Shamuratov
     */
    public void processTextAndSaveToDB(HashMap<String,Speech> speechList) throws CASException {
        System.out.println("processTextAndSaveToDB.");

        MongoCollection<Document> textAnalysisColl = mongoDatabaseHandler.getDatabase().getCollection("textAnalysis");

        // Collect IDs from the given speeches.
        ArrayList<String> speechIds = new ArrayList<>();
        for (String key : speechList.keySet()) {
            speechIds.add(speechList.get(key).getID());
        }
        System.out.println("speechIds size: " + speechIds.size());

        // Get IDs of speeches already processed in MongoDB.
        List<Document> textAnalysisDocument = new ArrayList<>();
        textAnalysisColl.find().projection(fields(include("_id"))).into(textAnalysisDocument);
        ArrayList<String> textAnalysisIds = new ArrayList<>();
        for (Document doc : textAnalysisDocument) {
            textAnalysisIds.add(doc.getString("_id"));
        }
        System.out.println("textAnalysisIds size: " + textAnalysisIds.size());

        // Filter out speeches that have already been processed.
        List<Speech> missingSpeeches = new ArrayList<>();
        for (String key : speechList.keySet()) {
            String id = speechList.get(key).getID();
            if (id != null && !textAnalysisIds.contains(id)) {
                missingSpeeches.add(speechList.get(key));
            }
        }
        System.out.println("missingSpeeches size: " + missingSpeeches.size());

        // Process each missing speech.
        for (Speech speech : missingSpeeches) {
            String speechId = speech.getID();
            Document speechDocument = new Document().append("_id", speechId);
            System.out.println("Processing speech: " + speechId);

            // Convert Speech to a CAS and run text processing.
            JCas speechJCas = NlpHelper.toCAS(speech);
            processText(speechJCas);

            // Convert the CAS annotations to a MongoDB document.
            NlpHelper.analysisToDocument(speechDocument, speechJCas);

            // Save the document to MongoDB (collection "textAnalysis").
            mongoDatabaseHandler.insertDocument("textAnalysis", speechDocument);

            System.out.println("Speech was uploaded: " + speechId);
            speechJCas.reset();
        }

        System.out.println("All speeches have been processed and saved. Total: " + missingSpeeches.size());
    }

    /**
     * Processes video files by transcribing and analyzing them, then saving the results to MongoDB.
     *
     * @param speechList a list of Speech objects used to match videos with speaker IDs.
     * @throws Exception if an error occurs during processing.
     * @author Chingis Shamuratov
     * @author Leo Steiner
     */
    public void processVideosAndSaveToDB(HashMap<String,Speech> speechList) throws Exception {
        System.out.println("Processing videos and saving to DB.");

        Document transkriptViewDocument;
        URL folderURL = NlpHandler.class.getResource("/static/videos/");
        if (folderURL == null) {
            throw new RuntimeException("Resource folder '/videos' not found.");
        }

        File folder = new File(folderURL.toURI());
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".mp4"));
        if (files == null || files.length == 0) {
            System.out.println("No .mp4 files found.");
            return;
        }

        // Process each video file.
        for (File file : files) {
            JCas jCas = videoToJCas(file);
            DocumentMetaData metaData = JCasUtil.selectSingle(jCas, DocumentMetaData.class);
            String speechId = NlpHelper.getSpeechIdFromVideo(speechList, metaData.getDocumentId());
            transkriptViewDocument = new Document().append("_id", speechId).append("fileName", file.getName());

            boolean done = false;
            int attempt = 1;
            while(!done)
            {
                try{
                    processVideo(jCas);
                    done = true;
                }
                catch(Exception e){
                    System.out.println(attempt++);

                }
            }


            NlpHelper.transcriptToDocument(transkriptViewDocument, jCas.getView("transcriptView"));
            NlpHelper.analysisToDocument(transkriptViewDocument, jCas.getView("transcriptView"));

            mongoDatabaseHandler.insertDocument("videoAnalysis", transkriptViewDocument);
            System.out.println("Video is uploaded.");
//            jCas.reset();
        }
    }

    /**
     * Runs the NLP pipeline on a CAS containing text.
     *
     * @param jCas the CAS with text to process.
     * @author Chingis Shamuratov
     * @author Leo Steiner
     */
    public void processText(JCas jCas) {
        try {
            composer.resetPipeline();

            // Add components for text processing.
            composer.add(new DUUIRemoteDriver.Component("http://spacy.lehre.texttechnologylab.org")
                    .withScale(workers)
                    .build());

            composer.add(new DUUIRemoteDriver.Component("http://gervader.lehre.texttechnologylab.org")
                    .withScale(workers)
                    .withParameter("selection", "text")
                    .build());

            composer.add(new DUUIRemoteDriver.Component("http://parlbert.lehre.texttechnologylab.org")
                    .withScale(workers)
                    .build());

            composer.run(jCas);
        } catch (Exception e) {
            throw new RuntimeException("Error during text processing: " + e.getMessage());
        }
    }

    /**
     * Runs the NLP pipeline on a CAS containing video data.
     * It transcribes the video and processes the transcript.
     *
     * @param jCas the CAS with video data.
     * @author Chingis Shamuratov
     * @author Leo Steiner
     */
    public void processVideo(JCas jCas) {
        try {
            composer.resetPipeline();

            // Add component to generate transcript from video.
            composer.add(new DUUIRemoteDriver.Component("http://whisperx.lehre.texttechnologylab.org")
                    .withScale(workers)
                    .withSourceView("videoView")
                    .withTargetView("transcriptView")
                    .build());

            // Add components to analyze the transcript.
            composer.add(new DUUIRemoteDriver.Component("http://spacy.lehre.texttechnologylab.org")
                    .withScale(workers)
                    .withView("transcriptView")
                    .build());

            composer.add(new DUUIRemoteDriver.Component("http://gervader.lehre.texttechnologylab.org")
                    .withScale(workers)
                    .withParameter("selection", "text")
                    .withView("transcriptView")
                    .build());

            composer.add(new DUUIRemoteDriver.Component("http://parlbert.lehre.texttechnologylab.org")
                    .withScale(workers)
                    .withView("transcriptView")
                    .build());

            composer.run(jCas);
        } catch (Exception e) {
            throw new RuntimeException("Error during video processing: " + e.getMessage());
        }
    }
}
