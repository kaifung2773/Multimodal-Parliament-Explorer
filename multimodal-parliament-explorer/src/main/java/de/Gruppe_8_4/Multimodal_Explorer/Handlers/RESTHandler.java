package de.Gruppe_8_4.Multimodal_Explorer.Handlers;


import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Projections;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speaker;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.SpeakerImage;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speech;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.TextHighlighter;
import de.Gruppe_8_4.Multimodal_Explorer.Handlers.MongoDatabaseHandler;
import de.Gruppe_8_4.Multimodal_Explorer.extra.FreemarkerConfig;
import de.Gruppe_8_4.Multimodal_Explorer.extra.JavalinConfig;
import de.Gruppe_8_4.Multimodal_Explorer.extra.MongoDBHelper;
import freemarker.template.Configuration;
import freemarker.template.Template;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import org.bson.Document;
import io.javalin.http.Context;

import java.io.File;
import java.io.StringWriter;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static com.mongodb.client.model.Projections.fields;
import static com.mongodb.client.model.Projections.include;

/**
 * Die Klasse RESTHandler ist die Schnittstelle zwischen der Datenbank und den Templates.
 * Javalin wird initialisiert und über die REST Routen werden Daten geholt aus der Datenbank.
 *
 * @author Ekin Ala
 */
public class RESTHandler {
    private Javalin javalin;
    private MongoDatabaseHandler mongoDatabaseHandler;
    private JavalinConfig config;
    private ExportHandler exportHandler;

    /**
     * @author Ekin Ala
     */
    public RESTHandler(MongoDatabaseHandler mongoDatabaseHandler) {
        this.config = new JavalinConfig();
        this.mongoDatabaseHandler = mongoDatabaseHandler;
        initializeServer();
    }

    /**
     * Erstellt eine neue Javalin-Instanz und ruft setupRoutes() auf, um die REST-Routen aufzurufen.
     *
     * @author Ekin Ala
     */
    private void initializeServer() {
        javalin = Javalin.create(config -> {
            // Konfiguriere statische Dateien für die API-Dokumentation
            config.staticFiles.add(staticFiles -> {
                staticFiles.directory = "/static";  // Verzeichnis in resources
                staticFiles.location = Location.CLASSPATH;
            });

            // Verwende den absoluten Pfad für das temp-Verzeichnis
            File tempDir = new File("./multimodal-parliament-explorer/temp");
            if (!tempDir.exists()) {
                tempDir.mkdirs();
            }
            config.staticFiles.add(staticFiles -> {
                staticFiles.directory = tempDir.getAbsolutePath();
                staticFiles.location = Location.EXTERNAL;
            });
        });

        // TODO: fix this
//        javalin = Javalin.create(config -> {
//            // Serve static files from src/main/resources/videos
//            config.staticFiles.add("/static", Location.CLASSPATH);
//        });
        setupRoutes();
    }

    /**
     * Definiert die REST-Routen der Anwendung und verknüpft sie mit den entsprechenden Handler Methoden.
     *
     * @author Ekin Ala
     */
    private void setupRoutes() {
        javalin.get("/speaker", this::renderSpeaker);
        javalin.get("/speaker/{id}", this::renderSpeakerPage);
        javalin.get("/", this::renderAgendaItems);
        javalin.get("/agenda/{id}", this::renderAgendaPage);
        javalin.get("/nlp", this::renderNLPAnalysis);
        javalin.get("/api-docs", this::renderSwaggerUI);
        javalin.get("/nlp/ids", this::getNLPDocumentIds);
        javalin.post("/nlp/filter", this::filterNLPData);
        javalin.post("/export/pdf", this::exportToPDF);
    }


    /**
     * Rendert die Swagger UI für die REST API-Dokumentation.
     *
     * @param ctx Der Javalin-Kontext.
     * @throws Exception
     * @author Ekin Ala
     */
    public void renderSwaggerUI(Context ctx) throws Exception {
        Configuration cfg = FreemarkerConfig.getConfiguration();
        Template template = cfg.getTemplate("SwaggerUI.ftl");

        Map<String, Object> model = new HashMap<>();

        StringWriter writer = new StringWriter();
        template.process(model, writer);

        ctx.html(writer.toString());
    }


    /**
     * Verarbeitet die Ergebnisse der NLP Analyse aus der Datenbank und rendert diese auf das NLP Template.
     * Verwendet MongoDB-Aggregationspipelines, um Daten effizient zu verarbeiten.
     *
     * @param ctx Der Javalin-Kontext
     * @throws Exception
     * @author Ekin Ala
     */
    public void renderNLPAnalysis(Context ctx) throws Exception {
        Configuration cfg = FreemarkerConfig.getConfiguration();
        Template template = cfg.getTemplate("NLP.ftl");

        if (mongoDatabaseHandler.countDocuments("textAnalysis") == 0) {
            ctx.status(404).result("Keine NLP-Analysen gefunden");
            return;
        }
        MongoDBHelper mongoDBHelper = new MongoDBHelper(this.mongoDatabaseHandler);

        // Topics für Bubble Chart
        List<Map<String, Object>> topicBubbles = mongoDBHelper.getTopicsForBubbleChart();
        Map<String, Object> topicsForBubbleChart = new HashMap<>();
        topicsForBubbleChart.put("children", topicBubbles);

        // POS Types für bar chart
        List<Map<String, Object>> posBarData = mongoDBHelper.getPosDataForBarChart();

        // Sentiment für radar chart
        List<Map<String, Object>> sentimentRadarData = mongoDBHelper.getSentimentDataForRadarChart();

        // named entities für Sunburst
        Map<String, Object> namedEntitiesHierarchy = mongoDBHelper.getNamedEntitiesForSunburstChart();

        // Modell für das Template erstellen
        Map<String, Object> model = new HashMap<>();
        model.put("topicBubbleData", topicsForBubbleChart);
        model.put("posBarData", posBarData);
        model.put("sentimentRadarData", sentimentRadarData);

        // Named Entities Daten für Sunburst Chart
        Gson gson = new Gson();
        String entitiesJson = gson.toJson(namedEntitiesHierarchy);
        model.put("namedEntitiesData", entitiesJson);

        // Template rendern
        StringWriter writer = new StringWriter();
        template.process(model, writer);

        ctx.html(writer.toString());
    }

    /**
     * Gibt alle verfügbaren Dokument-IDs der NLP-Analysen zurück.
     * JSON Erstellung manuell.
     *
     * @author Ekin Ala
     */
    public void getNLPDocumentIds(Context ctx) throws Exception {
        List<String> ids = new ArrayList<>();

        List<Document> pipeline = Arrays.asList(
                new Document("$project", new Document("_id", 1)),
                new Document("$sort", new Document("_id", 1))
        );

        List<Document> results = mongoDatabaseHandler.aggregate("textAnalysis", pipeline);
        for (Document doc : results) {
            ids.add(doc.getString("_id"));
        }

        // Manuell ein JSON-Array erstellen
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{\"ids\":[");

        for (int i = 0; i < ids.size(); i++) {
            jsonBuilder.append("\"").append(ids.get(i)).append("\"");
            if (i < ids.size() - 1) {
                jsonBuilder.append(",");
            }
        }

        jsonBuilder.append("]}");

        ctx.contentType("application/json");
        ctx.result(jsonBuilder.toString());
    }

    /**
     * Filtert NLP-Daten nach angegebenen IDs.
     * JSON Erstellung manuell.
     *
     * @author Ekin Ala
     */
    public void filterNLPData(Context ctx) throws Exception {
        String requestBodyStr = ctx.body();

        List<String> ids = new ArrayList<>();

        // Extrahiere die IDs aus dem JSON
        if (!requestBodyStr.isEmpty()) {
            int idsStart = requestBodyStr.indexOf("\"ids\"");
            if (idsStart >= 0) {
                int arrayStart = requestBodyStr.indexOf('[', idsStart);
                int arrayEnd = requestBodyStr.indexOf(']', arrayStart);

                if (arrayStart >= 0 && arrayEnd >= 0) {
                    String idsArrayString = requestBodyStr.substring(arrayStart + 1, arrayEnd);
                    String[] idParts = idsArrayString.split(",");

                    for (String idPart : idParts) {
                        String cleanId = idPart.trim().replace("\"", "");
                        if (!cleanId.isEmpty()) {
                            ids.add(cleanId);
                        }
                    }
                }
            }
        }

        if (ids.isEmpty()) {
            ctx.status(400).result("Keine IDs zum Filtern angegeben");
            return;
        }
        MongoDBHelper mongoDBHelper = new MongoDBHelper(this.mongoDatabaseHandler);

        List<Map<String, Object>> topicBubbles = mongoDBHelper.getTopicsForBubbleChartFiltered(ids);
        List<Map<String, Object>> posBarData = mongoDBHelper.getPosDataForBarChartFiltered(ids);
        List<Map<String, Object>> sentimentRadarData = mongoDBHelper.getSentimentDataForRadarChartFiltered(ids);
        Map<String, Object> namedEntitiesHierarchy = mongoDBHelper.getNamedEntitiesForSunburstChartFiltered(ids);

        // Ergebnisse vorbereiten und als manuelles JSON zurückgeben
        StringBuilder jsonResult = new StringBuilder();
        jsonResult.append("{");

        // Topic Bubble Data hinzufügen
        jsonResult.append("\"topicBubbleData\":{\"children\":[");
        for (int i = 0; i < topicBubbles.size(); i++) {
            Map<String, Object> bubble = topicBubbles.get(i);
            jsonResult.append("{");
            jsonResult.append("\"id\":\"").append(bubble.get("id")).append("\",");
            jsonResult.append("\"value\":").append(bubble.get("value")).append(",");
            jsonResult.append("\"score\":").append(bubble.get("score"));
            jsonResult.append("}");
            if (i < topicBubbles.size() - 1) {
                jsonResult.append(",");
            }
        }
        jsonResult.append("]},");

        // POS Bar Data hinzufügen
        jsonResult.append("\"posBarData\":[");
        for (int i = 0; i < posBarData.size(); i++) {
            Map<String, Object> bar = posBarData.get(i);
            jsonResult.append("{");
            jsonResult.append("\"category\":\"").append(bar.get("category")).append("\",");
            jsonResult.append("\"value\":").append(bar.get("value"));
            jsonResult.append("}");
            if (i < posBarData.size() - 1) {
                jsonResult.append(",");
            }
        }
        jsonResult.append("],");

        // Sentiment Radar Data hinzufügen
        jsonResult.append("\"sentimentRadarData\":[");
        for (int i = 0; i < sentimentRadarData.size(); i++) {
            Map<String, Object> point = sentimentRadarData.get(i);
            jsonResult.append("{");
            jsonResult.append("\"category\":\"").append(point.get("category")).append("\",");
            jsonResult.append("\"value\":").append(point.get("value"));
            jsonResult.append("}");
            if (i < sentimentRadarData.size() - 1) {
                jsonResult.append(",");
            }
        }
        jsonResult.append("],");

        // Named Entities Data hinzufügen
        Gson gson = new Gson();
        jsonResult.append("\"namedEntitiesData\":").append(gson.toJson(namedEntitiesHierarchy));

        jsonResult.append("}");

        ctx.contentType("application/json");
        ctx.result(jsonResult.toString());
    }

    /**
     * Verarbeitet eine Anfrage zum Exportieren von Reden als PDF
     *
     * @param ctx Der Javalin-Kontext
     * @throws Exception
     * @author Ekin Ala
     */
    public void exportToPDF(Context ctx) throws Exception {
        String requestBody = ctx.body();
        List<String> speechIds = new ArrayList<>();

        // IDs holen aus dem JSON
        try {
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(requestBody, JsonObject.class);
            if (jsonObject.has("ids") && jsonObject.get("ids").isJsonArray()) {
                JsonArray idsArray = jsonObject.getAsJsonArray("ids");
                for (JsonElement idElement : idsArray) {
                    if (idElement.isJsonPrimitive()) {
                        speechIds.add(idElement.getAsString());
                    }
                }
            }
        } catch (Exception e) {
            ctx.status(400).result("Ungültiges Anfrage-Format");
            return;
        }

        if (speechIds.isEmpty()) {
            ctx.status(400).result("{\"error\":\"Bitte wählen Sie mindestens eine Rede für den Export aus.\"}");
            return;
        }

        // Daten aus der Datenbank abrufen
        Map<Speech, Speaker> speeches = new HashMap<>();
        for (String id : speechIds) {
            Document speechDoc = mongoDatabaseHandler.getDocument("speech", id);
            if (speechDoc != null) {
                Speech speech = new Speech(speechDoc);
                String speakerId = speech.getSpeaker();
                Document speakerDoc = mongoDatabaseHandler.getDocument("speaker", speakerId);
                if (speakerDoc != null) {
                    Speaker speaker = new Speaker(speakerDoc);
                    speeches.put(speech, speaker);
                }
            }
        }

        if (speeches.isEmpty()) {
            ctx.status(404).result("{\"error\":\"Keine der angegebenen Reden wurde in der Datenbank gefunden.\"}");
            return;
        }

        // Analysedaten abrufen
        MongoDBHelper mongoDBHelper = new MongoDBHelper(this.mongoDatabaseHandler);
        List<Map<String, Object>> topics = mongoDBHelper.getTopicsForBubbleChartFiltered(speechIds);
        List<Map<String, Object>> sentiments = mongoDBHelper.getSentimentDataForRadarChartFiltered(speechIds);
        List<Map<String, Object>> pos = mongoDBHelper.getPosDataForBarChartFiltered(speechIds);
        Map<String, Object> namedEntities = mongoDBHelper.getNamedEntitiesForSunburstChartFiltered(speechIds);


        PDFHandler pdfHandler = new PDFHandler(mongoDatabaseHandler);
        String filename = pdfHandler.transposetoPDF(speeches, topics, sentiments, pos, namedEntities);

        if (filename != null) {
            ctx.contentType("application/json");
            ctx.result("{\"filename\":\"" + filename + "\"}");
        } else {
            ctx.status(500).result("{\"error\":\"PDF konnte nicht erstellt werden. Bitte überprüfe die Serverprotokolle.\"}");
        }
    }


    /**
     * Rendert die Daten auf das Template Speaker.ftl, um eine Seite mit einer Liste aller Abgeordneten zu erzeugen.
     *
     * @param ctx
     * @throws Exception
     * @author Ekin Ala
     */
    public void renderSpeaker(Context ctx) throws Exception {
        Configuration cfg = FreemarkerConfig.getConfiguration();
        Template template = cfg.getTemplate("Speaker.ftl");

        List<Speaker> speakers = new ArrayList<>();
        for (Document doc : mongoDatabaseHandler.getDocuments("speaker")) {
            Speaker speaker = new Speaker(doc);
            speakers.add(speaker);
        }

        Map<String, Object> model = new HashMap<>();
        model.put("speakers", speakers);

        StringWriter writer = new StringWriter();
        template.process(model, writer);

        ctx.html(writer.toString());
    }

    /**
     * Rendert die Daten auf das Template SpeakerPage.ftl, um die Informationsseite eines einzelnen Abgeordneten darzustellen.
     *
     * @param ctx
     * @throws Exception
     * @author Ekin Ala
     */
    public void renderSpeakerPage(Context ctx) throws Exception {
        // Get Freemarker configuration and load the SpeakerPage template.
        Configuration cfg = FreemarkerConfig.getConfiguration();
        Template template = cfg.getTemplate("SpeakerPage.ftl");

        // Retrieve the speaker ID from the request path parameter.
        String speakerId = ctx.pathParam("id");
        Speaker speaker = null;
        // Retrieve the speaker document from MongoDB and create a Speaker object.
        if (mongoDatabaseHandler.getDocument("speaker", speakerId) != null) {
            speaker = new Speaker(mongoDatabaseHandler.getDocument("speaker", speakerId));

            // If the speaker is not found, return a 404 response.
            if (speaker == null) {
                ctx.status(404).result("Abgeordneter nicht gefunden");
                return;
            }

            List<Speech> speeches = mongoDatabaseHandler.getSpeechesForSpeaker(speakerId);
            SpeakerImage speakerImage = null;
            if (mongoDatabaseHandler.getDocument("images", speakerId) != null) {
                speakerImage = new SpeakerImage(mongoDatabaseHandler.getDocument("images", speakerId));
            }

            // Retrieve video data.
            List<Map<String, String>> videoData = getAllFileNames();

            // Build the model for the Freemarker template.
            Map<String, Object> model = new HashMap<>();
            model.put("speaker", speaker);
            model.put("speeches", speeches);
            model.put("speakerImage", speakerImage);
            model.put("videoData", videoData);

            // Process the template with the model and write the output to a StringWriter.
            StringWriter writer = new StringWriter();
            template.process(model, writer);

            // Render the final HTML in the HTTP response.
            ctx.html(writer.toString());
        }
    }


    /**
     * Rendert die Daten auf das Template AgendaItems.ftl, um eine Übersicht aller Tagesordnungspunkte zu erstellen.
     *
     * @param ctx
     * @throws Exception
     * @author Ekin Ala
     */
    public void renderAgendaItems(Context ctx) throws Exception {
        // Load the Freemarker configuration and the AgendaItems template.
        Configuration cfg = FreemarkerConfig.getConfiguration();
        Template template = cfg.getTemplate("AgendaItems.ftl");

        // Retrieve all agenda items from the MongoDB collection.
        List<Document> agendaItems = mongoDatabaseHandler.getAllAgendaItems();

        // Retrieve video IDs from the "videoAnalysis" collection.
        // First, query the collection with a projection to include only the "_id" field.
        List<Document> videoIdsDoc = new ArrayList<>();
        MongoCollection<Document> videoAnalysisColl = mongoDatabaseHandler.getDatabase().getCollection("videoAnalysis");
        videoAnalysisColl.find().projection(fields(include("_id"))).into(videoIdsDoc);

        // Convert the list of video ID documents into a list of Strings.
        List<String> videoIds = new ArrayList<>();
        for (Document doc : videoIdsDoc) {
            videoIds.add(doc.getString("_id"));
        }

        // Retrieve video file data.
        List<Map<String, String>> videoData = getAllFileNames();

        // Build the model for the Freemarker template.
        Map<String, Object> model = new HashMap<>();
        model.put("agendaItems", agendaItems);
        model.put("videoIds", videoIds);
        model.put("videoData", videoData);

        // Process the template with the provided model and write the output to a StringWriter.
        StringWriter writer = new StringWriter();
        template.process(model, writer);

        // Render the resulting HTML in the HTTP response.
        ctx.html(writer.toString());
    }

    /**
     * Rendert die Daten auf das Template AgendaPage.ftl, um einen bestimmten Tagesordnungspunkt mit den zugehörigen Reden darzustellen
     *
     * @param ctx
     * @throws Exception
     * @author Ekin Ala
     * @author Chingis Shamuratov
     */
    public void renderAgendaPage(Context ctx) throws Exception {
        // Get the Freemarker configuration and load the template.
        Configuration cfg = FreemarkerConfig.getConfiguration();
        Template template = cfg.getTemplate("AgendaPage.ftl");

        // Decode the agenda ID from the URL parameter.
        String encodedAgendaId = ctx.pathParam("id");
        String agendaId = URLDecoder.decode(encodedAgendaId, StandardCharsets.UTF_8);

        // Retrieve the speeches for the given agenda item.
        List<Speech> speeches = mongoDatabaseHandler.getSpeechesForAgendaItem(agendaId);
        MongoCollection textAnalysisCollection = mongoDatabaseHandler.getDatabase().getCollection("textAnalysis");

        // If no speeches are found, return a 404 error.
        if (speeches.isEmpty()) {
            ctx.status(404).result("Tagesordnungspunkt nicht gefunden oder keine Reden vorhanden");
            return;
        }

        // Use the title and index from the first speech (all speeches share the same agenda item).
        String agendaTitle = speeches.get(0).getAgendaTitle();
        String agendaIndex = speeches.get(0).getAgendaIndex();

        // Retrieve video data for all files.
        List<Map<String, String>> videoData = getAllFileNames();

        // Create a map to hold the colored view modes for each speech.
        Map<String, Map<String, Object>> coloredSpeeches = new HashMap<>();
        TextHighlighter highlighter = new TextHighlighter();

        // Create a map to store speaker images.
        Map<String, SpeakerImage> speakerImages = new HashMap<>();
        SpeakerImage speakerImage = null;

        // Process each speech.
        for (Speech speech : speeches) {
            String speechId = speech.getID();
            String plainText = speech.getFullText();

            // Retrieve the text analysis document for the current speech.
            Document speechAnalysis = mongoDatabaseHandler.getDocument("textAnalysis", speechId);

            // Extract POS tags, Named Entities, and Vader sentiment from the analysis document.
            List<Document> poses = (List<Document>) speechAnalysis.get("poses");
            List<Document> namedEntities = (List<Document>) speechAnalysis.get("namedEntities");
            List<Document> vaderSentiment = (List<Document>) speechAnalysis.get("vaderSentiment");
            // Remove the first element from the vaderSentiment list.
            vaderSentiment = vaderSentiment.subList(1, vaderSentiment.size());

            // Highlight text for POS and Named Entities.
            TextHighlighter.HighlightResult result = highlighter.highlightText(plainText, poses, namedEntities);
            // Annotate the text with sentiment info icons.
            String sentiment = TextHighlighter.annotateSentiment(plainText, vaderSentiment);

            // Create a container for the different view modes for this speech.
            Map<String, Object> views = new HashMap<>();
            views.put("plain", plainText);
            views.put("pos", result.posesText);
            views.put("entity", result.namedEntitiesText);
            views.put("posesLegend", result.posesLegend);           // Legend for POS colors.
            views.put("namedEntitiesLegend", result.namedEntitiesLegend); // Legend for Named Entity colors.
            views.put("vaderSentiment", sentiment);

            // Save the views in the coloredSpeeches map keyed by speech ID.
            coloredSpeeches.put(speechId, views);

            // Retrieve speaker image document using the speaker ID.
            String speakerId = speech.getSpeaker();
            Document speakerImageDoc = mongoDatabaseHandler.getDocument("images", speakerId);
            if (speakerImageDoc != null) {
                // Create a SpeakerImage object and add it to the speakerImages map.
                speakerImage = new SpeakerImage(speakerImageDoc);
                speakerImages.put(speakerId, speakerImage);
            }
        }

        // Build the data model for the Freemarker template.
        Map<String, Object> model = new HashMap<>();
        model.put("speeches", speeches);
        model.put("agendaTitle", agendaTitle);
        model.put("agendaIndex", agendaIndex);
        model.put("videoData", videoData);
        model.put("coloredSpeeches", coloredSpeeches);
        model.put("speakerImages", speakerImages);

        // Retrieve speaker information and add it to the model.
        Map<String, Speaker> speakersMap = new HashMap<>();
        for (Speech speech : speeches) {
            String speakerId = speech.getSpeaker();
            if (!speakersMap.containsKey(speakerId)) {
                Document speakerDoc = mongoDatabaseHandler.getDocument("speaker", speakerId);
                if (speakerDoc != null) {
                    Speaker speaker = new Speaker(speakerDoc);
                    speakersMap.put(speakerId, speaker);
                }
            }
        }
        model.put("speakers", speakersMap);

        // Process the Freemarker template with the provided model.
        StringWriter writer = new StringWriter();
        template.process(model, writer);

        // Render the resulting HTML.
        ctx.html(writer.toString());
    }

    public List<Map<String, String>> getAllFileNames() {
        // Replace "yourCollection" with the actual collection name
        MongoCollection<Document> collection = mongoDatabaseHandler.getDatabase().getCollection("videoAnalysis");

        List<Map<String, String>> results = new ArrayList<>();

        // Include both _id and fileName fields in the projection
        collection.find()
                .projection(Projections.fields(Projections.include("_id", "fileName")))
                .forEach(doc -> {
                    Map<String, String> map = new HashMap<>();
                    // Convert _id to a string (if it's an ObjectId)
                    Object idObj = doc.get("_id");
                    map.put("_id", idObj != null ? idObj.toString() : null);
                    map.put("fileName", doc.getString("fileName"));
                    results.add(map);
                });
        return results;
    }


    /**
     * Startet Javalin auf dem in der Konfigurationsdatei angegebenen Port.
     *
     * @author Ekin Ala
     */
    public void start() {
        int port = Integer.parseInt(config.getProperty("server.port"));
        javalin.start(port);
    }

    /**
     * Put Data into variables
     *
     * @author Nick Brandelski
     * @lastModified 22.03.2025
     */
    public void insertDatatoHandler(HashMap<String, Speaker> speakersMap, HashMap<String, Speech> speechesMap, HashMap<String, SpeakerImage> imagesMap) {
        this.exportHandler = new ExportHandler(mongoDatabaseHandler, speakersMap, speechesMap, imagesMap);
    }
}
