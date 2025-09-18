package de.Gruppe_8_4.Multimodal_Explorer.extra;

import de.Gruppe_8_4.Multimodal_Explorer.Handlers.MongoDatabaseHandler;
import org.bson.Document;

import java.util.*;

public class MongoDBHelper {
    private MongoDatabaseHandler mongoDatabaseHandler;

    public MongoDBHelper(MongoDatabaseHandler mongoDatabaseHandler) {
        this.mongoDatabaseHandler = mongoDatabaseHandler;
    }

    /**
     * Generiert gefilterte Daten für das Sentiment Radar Chart
     * @author Ekin Ala
     */
    public List<Map<String, Object>> getSentimentDataForRadarChartFiltered(List<String> ids) {
        List<Map<String, Object>> sentimentRadarData = new ArrayList<>();
        Map<String, Double> avgSentiments = new LinkedHashMap<>();

        avgSentiments.put("Positiv", 0.0);
        avgSentiments.put("Neutral", 0.0);
        avgSentiments.put("Negativ", 0.0);
        avgSentiments.put("Gesamt", 0.0);

        List<Document> sentimentPipeline = Arrays.asList(
                new Document("$match", new Document("_id", new Document("$in", ids))),
                new Document("$match", new Document("vaderSentiment", new Document("$exists", true))),
                new Document("$project", new Document("firstSentiment",
                        new Document("$arrayElemAt", Arrays.asList("$vaderSentiment", 0)))),
                new Document("$group", new Document("_id", null)
                        .append("avgPositive", new Document("$avg", "$firstSentiment.pos"))
                        .append("avgNeutral", new Document("$avg", "$firstSentiment.neu"))
                        .append("avgNegative", new Document("$avg", "$firstSentiment.neg"))
                        .append("avgSentiment", new Document("$avg", "$firstSentiment.sentiment")))
        );

        Document sentimentDoc = mongoDatabaseHandler.aggregateFirst("textAnalysis", sentimentPipeline);

        if (sentimentDoc != null) {
            avgSentiments.put("Positiv", sentimentDoc.getDouble("avgPositive"));
            avgSentiments.put("Neutral", sentimentDoc.getDouble("avgNeutral"));
            avgSentiments.put("Negativ", sentimentDoc.getDouble("avgNegative"));
            avgSentiments.put("Gesamt", sentimentDoc.getDouble("avgSentiment"));
        }

        for (Map.Entry<String, Double> entry : avgSentiments.entrySet()) {
            Map<String, Object> dataPoint = new HashMap<>();
            dataPoint.put("category", entry.getKey());
            dataPoint.put("value", entry.getValue());
            sentimentRadarData.add(dataPoint);
        }

        return sentimentRadarData;
    }

    /**
     * Generiert gefilterte Daten für das Topics Bubble Chart
     * @param ids Liste von Dokument-IDs zur Filterung
     * @return Liste mit Bubble-Daten
     * @author Ekin Ala
     */
    public List<Map<String, Object>> getTopicsForBubbleChartFiltered(List<String> ids) {
        List<Map<String, Object>> topicBubbles = new ArrayList<>();

        // Berechnung der Wichtigkeit mit Filter nach IDs
        List<Document> importancePipeline = Arrays.asList(
                new Document("$match", new Document("_id", new Document("$in", ids))),
                new Document("$match", new Document("topics", new Document("$exists", true))),
                new Document("$unwind", "$topics"),
                new Document("$group", new Document("_id", "$topics.value")
                        .append("totalScore", new Document("$sum", "$topics.score"))
                        .append("avgScore", new Document("$avg", "$topics.score"))),
                new Document("$sort", new Document("totalScore", -1))
        );

        List<Document> importanceResults = mongoDatabaseHandler.aggregate("textAnalysis", importancePipeline);

        for (Document doc : importanceResults) {
            Map<String, Object> bubble = new HashMap<>();

            String id = doc.getString("_id");
            if (id == null || id.isEmpty()) {
                continue; // Leere Topic-IDs überspringen
            }

            Double totalScore = doc.getDouble("totalScore");
            Double avgScore = doc.getDouble("avgScore");

            bubble.put("id", id);
            bubble.put("value", totalScore != null ? totalScore : 0);
            bubble.put("score", avgScore != null ? avgScore : 0.0);

            topicBubbles.add(bubble);
        }

        return topicBubbles;
    }

    /**
     * Generiert gefilterte Daten für das POS Bar Chart
     * @param ids Liste von Dokument-IDs zur Filterung
     * @return Liste mit Bar-Chart-Daten
     * @author Ekin Ala
     */
    public List<Map<String, Object>> getPosDataForBarChartFiltered(List<String> ids) {
        List<Map<String, Object>> posBarData = new ArrayList<>();

        List<Document> posPipeline = Arrays.asList(
                new Document("$match", new Document("_id", new Document("$in", ids))),
                new Document("$match", new Document("poses", new Document("$exists", true))),
                new Document("$unwind", "$poses"),
                new Document("$group", new Document("_id", "$poses.coarseValue")
                        .append("count", new Document("$sum", 1))),
                new Document("$match", new Document("_id", new Document("$ne", ""))),
                new Document("$sort", new Document("count", -1))
        );

        List<Document> results = mongoDatabaseHandler.aggregate("textAnalysis", posPipeline);

        for (Document doc : results) {
            String category = doc.getString("_id");
            if (category != null && !category.isEmpty()) {
                Map<String, Object> bar = new HashMap<>();
                bar.put("category", category);
                bar.put("value", doc.getInteger("count"));
                posBarData.add(bar);
            }
        }
        return posBarData;
    }

    /**
     * Generiert gefilterte Daten für das Named Entities Sunburst Chart
     * @param ids Liste von Dokument-IDs zur Filterung
     * @return Hierarchische Map-Struktur für das Sunburst Chart
     * @author Ekin Ala
     */
    public Map<String, Object> getNamedEntitiesForSunburstChartFiltered(List<String> ids) {
        Map<String, Object> namedEntitiesHierarchy = new HashMap<>();
        namedEntitiesHierarchy.put("name", "Entities");
        List<Map<String, Object>> namedEntitiesChildren = new ArrayList<>();

        List<Document> entitiesPipeline = Arrays.asList(
                new Document("$match", new Document("_id", new Document("$in", ids))),
                new Document("$match", new Document("namedEntities", new Document("$exists", true))),
                new Document("$unwind", "$namedEntities"),
                new Document("$group", new Document("_id", "$namedEntities.namedEntityValue")
                        .append("count", new Document("$sum", 1))),
                new Document("$match", new Document("_id",
                        new Document("$ne", null).append("$ne", ""))),
                new Document("$sort", new Document("count", -1))
        );

        List<Document> results = mongoDatabaseHandler.aggregate("textAnalysis", entitiesPipeline);

        for (Document doc : results) {
            String entityType = doc.getString("_id");
            if (entityType != null && !entityType.isEmpty()) {
                Map<String, Object> entityNode = new HashMap<>();
                entityNode.put("name", entityType);
                entityNode.put("value", doc.getInteger("count"));
                entityNode.put("colname", "type");
                namedEntitiesChildren.add(entityNode);
            }
        }

        namedEntitiesHierarchy.put("children", namedEntitiesChildren);
        return namedEntitiesHierarchy;
    }

    /**
     * Diese Methode berechnet die Relevanz der verschiedenen Topics in der Datenbank
     * durch Summierung ihrer Score-Werte über alle Dokumente. Die zurückgegebenen Daten
     * werden für die Darstellung der Topics als Bubbles
     * @return
     * @author Ekin Ala
     */
    public List<Map<String, Object>> getTopicsForBubbleChart() {
        List<Map<String, Object>> topicBubbles = new ArrayList<>();

        // Berechnung der Wichtigkeit
        List<Document> importancePipeline = Arrays.asList(
                new Document("$match", new Document("topics", new Document("$exists", true))),
                new Document("$unwind", "$topics"),
                new Document("$group", new Document("_id", "$topics.value")
                        .append("totalScore", new Document("$sum", "$topics.score"))
                        .append("avgScore", new Document("$avg", "$topics.score"))),
                new Document("$sort", new Document("totalScore", -1))
        );

        List<Document> importanceResults = mongoDatabaseHandler.aggregate("textAnalysis", importancePipeline);

        // Daten für die Visualisierung aufbereiten
        for (Document doc : importanceResults) {
            Map<String, Object> bubble = new HashMap<>();

            String id = doc.getString("_id");
            if (id == null || id.isEmpty()) {
                continue; // Leere Topic-IDs überspringen
            }

            Double totalScore = doc.getDouble("totalScore");
            Double avgScore = doc.getDouble("avgScore");

            bubble.put("id", id);
            bubble.put("value", totalScore != null ? totalScore : 0);
            bubble.put("score", avgScore != null ? avgScore : 0.0);

            topicBubbles.add(bubble);
        }

        return topicBubbles;
    }

    /**
     * Generiert Daten für das POS Bar Chart mittels MongoDB-Aggregationspipeline
     * @return Liste mit POS-Balken
     * @author Ekin Ala
     */
    public List<Map<String, Object>> getPosDataForBarChart() {
        List<Map<String, Object>> posBarData = new ArrayList<>();

        List<Document> posPipeline = Arrays.asList(
                new Document("$match", new Document("poses", new Document("$exists", true))),
                new Document("$unwind", "$poses"),
                new Document("$group", new Document("_id", "$poses.coarseValue")
                        .append("count", new Document("$sum", 1))),
                new Document("$match", new Document("_id", new Document("$ne", ""))),
                new Document("$sort", new Document("count", -1))
        );

        List<Document> results = mongoDatabaseHandler.aggregate("textAnalysis", posPipeline);

        for (Document doc : results) {
            String category = doc.getString("_id");
            if (category != null && !category.isEmpty()) {
                Map<String, Object> bar = new HashMap<>();
                bar.put("category", category);
                bar.put("value", doc.getInteger("count"));
                posBarData.add(bar);
            }
        }
        return posBarData;
    }



    /**
     * Generiert Daten für das Sentiment Radar Chart mittels MongoDB-Aggregationspipeline.
     * Berücksichtigt nur das erste Element des vaderSentiment-Arrays (Gesamtsentiment)
     * @return Liste mit Sentiment-Daten
     * @author Ekin Ala
     */
    public List<Map<String, Object>> getSentimentDataForRadarChart() {
        List<Map<String, Object>> sentimentRadarData = new ArrayList<>();
        Map<String, Double> avgSentiments = new LinkedHashMap<>(); // LinkedHashMap für konsistente Reihenfolge

        avgSentiments.put("Positiv", 0.0);
        avgSentiments.put("Neutral", 0.0);
        avgSentiments.put("Negativ", 0.0);
        avgSentiments.put("Gesamt", 0.0);

        List<Document> sentimentPipeline = Arrays.asList(
                new Document("$match", new Document("vaderSentiment", new Document("$exists", true))),
                // $project, um nur das erste Element zu extrahieren
                new Document("$project", new Document("firstSentiment",
                        new Document("$arrayElemAt", Arrays.asList("$vaderSentiment", 0)))),
                new Document("$group", new Document("_id", null)
                        .append("avgPositive", new Document("$avg", "$firstSentiment.pos"))
                        .append("avgNeutral", new Document("$avg", "$firstSentiment.neu"))
                        .append("avgNegative", new Document("$avg", "$firstSentiment.neg"))
                        .append("avgSentiment", new Document("$avg", "$firstSentiment.sentiment"))
                        .append("count", new Document("$sum", 1)))
        );

        Document sentimentDoc = mongoDatabaseHandler.aggregateFirst("textAnalysis", sentimentPipeline);

        if (sentimentDoc != null) {
            avgSentiments.put("Positiv", sentimentDoc.getDouble("avgPositive"));
            avgSentiments.put("Neutral", sentimentDoc.getDouble("avgNeutral"));
            avgSentiments.put("Negativ", sentimentDoc.getDouble("avgNegative"));
            avgSentiments.put("Gesamt", sentimentDoc.getDouble("avgSentiment"));
        }

        for (Map.Entry<String, Double> entry : avgSentiments.entrySet()) {
            Map<String, Object> dataPoint = new HashMap<>();
            dataPoint.put("category", entry.getKey());
            dataPoint.put("value", entry.getValue());
            sentimentRadarData.add(dataPoint);
        }

        return sentimentRadarData;
    }

    /**
     * Generiert Daten für das Named Entities Sunburst Chart mittels MongoDB-Aggregationspipeline
     * @return Hierarchische Map-Struktur für den Sunburst Chart
     * @author Ekin Ala
     */
    public Map<String, Object> getNamedEntitiesForSunburstChart() {
        Map<String, Object> namedEntitiesHierarchy = new HashMap<>();
        namedEntitiesHierarchy.put("name", "Entities");
        List<Map<String, Object>> namedEntitiesChildren = new ArrayList<>();

        List<Document> entitiesPipeline = Arrays.asList(
                new Document("$match", new Document("namedEntities", new Document("$exists", true))),
                new Document("$unwind", "$namedEntities"),
                new Document("$group", new Document("_id", "$namedEntities.namedEntityValue")
                        .append("count", new Document("$sum", 1))),
                new Document("$match", new Document("_id",
                        new Document("$ne", null).append("$ne", ""))),
                new Document("$sort", new Document("count", -1))
        );

        List<Document> results = mongoDatabaseHandler.aggregate("textAnalysis", entitiesPipeline);

        for (Document doc : results) {
            String entityType = doc.getString("_id");
            if (entityType != null && !entityType.isEmpty()) {
                Map<String, Object> entityNode = new HashMap<>();
                entityNode.put("name", entityType);
                entityNode.put("value", doc.getInteger("count"));
                entityNode.put("colname", "type");
                namedEntitiesChildren.add(entityNode);
            }
        }

        namedEntitiesHierarchy.put("children", namedEntitiesChildren);
        return namedEntitiesHierarchy;
    }
}
