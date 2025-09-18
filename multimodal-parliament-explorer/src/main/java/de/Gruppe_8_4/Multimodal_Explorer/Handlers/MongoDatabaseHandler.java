package de.Gruppe_8_4.Multimodal_Explorer.Handlers;

import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.*;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import com.mongodb.client.gridfs.model.GridFSUploadOptions;

import de.Gruppe_8_4.Multimodal_Explorer.extra.MongoDBConfig;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speech;
import de.Gruppe_8_4.Multimodal_Explorer.Interfaces.Handler;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.io.*;

import static com.mongodb.client.model.Filters.eq;

public class MongoDatabaseHandler implements Handler {
    private MongoClient mongoClient;
    private MongoDatabase database;

    /**
     * Instantiates a new MongoDBHandler.
     *
     * @param mongoDBConfig Config for MongoDB connection
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public MongoDatabaseHandler(MongoDBConfig mongoDBConfig) {
        String host = mongoDBConfig.getRemoteHost();
        int port = mongoDBConfig.getRemotePort();
        String user = mongoDBConfig.getRemoteUser();
        String password = mongoDBConfig.getRemotePassword();
        String databaseName = mongoDBConfig.getRemoteDatabase();

        ServerAddress serverAddress = new ServerAddress(host, port);
        MongoCredential credential = MongoCredential.createCredential(user, databaseName, password.toCharArray());

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyToClusterSettings(builder -> builder.hosts(Collections.singletonList(serverAddress)))
                .credential(credential)
                .build();

        mongoClient = MongoClients.create(settings);
        database = mongoClient.getDatabase(databaseName);
    }

    public void init(String[] args) {
        System.out.println("MongoDBHandler initialized");
    }

    public void start() {
        System.out.println("MongoDBHandler started");
    }

    /**
     * Return current database.
     * @return current database
     * @author Chingis Shamuratov
     */
    public MongoDatabase getDatabase() {
        return this.database;
    }


    /**
     * Update Key in Document
     *
     * @param collectionName Collection Name
     *                       _id Document ID
     *                       key Key to update
     *                       value New Value for Key
     * @lastModified 12-03-2025
     * @author Nick Brandelski
     */
    public void updateKey(String collectionName, String _id, String key, Object value) {
        MongoCollection<org.bson.Document> collection = database.getCollection(collectionName);
        collection.updateOne(eq("_id", _id), new Document("$set", new Document(key, value)));
    }


    /**
     * Filter and return all Occurences of a specific Key in a Collection
     *
     * @param collectionName Collection Name
     *                       key Keyfilter
     *                       jsonStructure JSON Structure to navigate
     * @author Nick Brandelski
     * @lastModified 25-02-2025
     */
    public HashSet<String> filterOccurencesinCollection(String collectionName, String key, String[] jsonStructure) {
        HashSet<String> result = new HashSet<>();
        MongoCollection<org.bson.Document> collection = database.getCollection(collectionName);

        MongoCursor cursor = collection.find().iterator();
        while (cursor.hasNext()) {
            org.bson.Document doc = (org.bson.Document) cursor.next();
            for (String jsonKey : jsonStructure) {
                doc = doc.get(jsonKey, org.bson.Document.class);
            }
            result.add(doc.get(key).toString());
        }
        return result;
    }

    /**
     * Filter String Occurences, usecase is for Names
     *
     * @param collectionName Collection Name
     *                       key Keyfilter
     *                       jsonStructure JSON Structure to navigate
     * @author Nick Brandelski
     * @lastModified 02-03-2025
     */
    public ArrayList<Document> filterStringOccurences(String collectionName, String key, String[] jsonStructure, String checkValue) {
        ArrayList<Document> result = new ArrayList<>();
        MongoCollection<org.bson.Document> collection = database.getCollection(collectionName);

        MongoCursor cursor = collection.find().iterator();
        while (cursor.hasNext()) {
            org.bson.Document doc = (org.bson.Document) cursor.next();
            for (String jsonKey : jsonStructure) {
                doc = doc.get(jsonKey, org.bson.Document.class);
            }
            if (doc.get(key) != null && doc.getString(key).toLowerCase().contains(checkValue)) {
                result.add(doc);
            }
        }
        return result;
    }

    /**
     * Count Occurences of a Values in a Collection
     *
     * @param collectionName Collection Name
     *                       ID ID Key
     *                       key Keyfilter
     *                       jsonStructure JSON Structure to navigate
     * @author Nick Brandelski
     * @lastModified 19-03-2025
     */
    public HashMap<Object, Integer> countOccurences(String collectionName, String ID,  String key, String[] jsonStructure) {
        MongoCollection<org.bson.Document> collection = database.getCollection(collectionName);
        HashMap<Object, Integer> result = new HashMap<>();


        MongoCursor cursor = collection.find().iterator();
        if (ID != null) {
            cursor = collection.find(eq("_id", ID)).cursor();
        }
        while (cursor.hasNext()) {
            org.bson.Document doc = (org.bson.Document) cursor.next();
            ArrayList<org.bson.Document> items = null;
            for (String jsonKey : jsonStructure) {
                if (jsonKey.contains("*")) {
                    items = doc.get(jsonKey.replace("*", ""), ArrayList.class);
                    doc = null;
                } else {
                    doc = doc.get(jsonKey, org.bson.Document.class);
                }
            }
            if (items != null) {
                for (Document item : items) {
                    if (result.containsKey(item.get(key).toString())) {
                        result.put(item.get(key).toString(), result.get(item.get(key).toString()) + 1);
                    } else {
                        result.put(item.get(key).toString(), 1);
                    }
                }
            } else {
                if (doc.get(key) != null) {
                    if (result.containsKey(doc.get(key).toString())) {
                        result.put(doc.get(key).toString(), result.get(doc.get(key).toString()) + 1);
                    } else {
                        result.put(doc.get(key).toString(), 1);
                    }
                }
            }
        }
        return result;
    }

    /**
     * Get MIN Value of specific Key
     *
     * @param collectionName Collection Name
     *                       key Keyfilter
     *                       jsonStructure JSON Structure to navigate
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public Object getMinValue(String collectionName, String key, String[] jsonStructure) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        MongoCursor cursor = collection.find().iterator();
        Object minValue = null;
        while (cursor.hasNext()) {
            org.bson.Document doc = (org.bson.Document) cursor.next();
            for (String jsonKey : jsonStructure) {
                doc = doc.get(jsonKey, org.bson.Document.class);
            }
            if (minValue == null || doc.get(key).toString().compareTo(minValue.toString()) < 0) {;
                minValue = doc.get(key);
            }
        }

        return minValue;
    }

    /**
     * Get MAX Value of specific Key
     *
     * @param collectionName Collection Name
     *                       key Keyfilter
     *                       jsonStructure JSON Structure to navigate
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public Object getMaxValue(String collectionName, String key, String[] jsonStructure) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        MongoCursor cursor = collection.find().iterator();
        Object maxVlaue = null;
        while (cursor.hasNext()) {
            org.bson.Document doc = (org.bson.Document) cursor.next();
            for (String jsonKey : jsonStructure) {
                doc = doc.get(jsonKey, org.bson.Document.class);
            }
            if (maxVlaue == null || doc.get(key).toString().compareTo(maxVlaue.toString()) > 0) {;
                maxVlaue = doc.get(key);
            }
        }

        return maxVlaue;
    }

    /**
     * Get SUM Value of specific Key
     *
     * @param collectionName Collection Name
     *                       key Keyfilter
     *                       jsonStructure JSON Structure to navigate
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public int getSumValue(String collectionName, String key, String[] jsonStructure) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        MongoCursor cursor = collection.find().iterator();
        int sum = 0;
        while (cursor.hasNext()) {
            org.bson.Document doc = (org.bson.Document) cursor.next();
            for (String jsonKey : jsonStructure) {
                doc = doc.get(jsonKey, org.bson.Document.class);
            }
            sum += doc.getInteger(key);
        }

        return sum;
    }

    /**
     * Get Average Value of specific Key
     *
     * @param collectionName Collection Name
     *                       key Keyfilter
     *                       jsonStructure JSON Structure to navigate
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public int getAVGValue(String collectionName, String key, String[] jsonStructure) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        MongoCursor cursor = collection.find().iterator();
        int avg = 0;
        int size = 0;
        while (cursor.hasNext()) {
            org.bson.Document doc = (org.bson.Document) cursor.next();
            for (String jsonKey : jsonStructure) {
                doc = doc.get(jsonKey, org.bson.Document.class);
            }
            avg += doc.getInteger(key);
            size++;
        }


        return avg/size;
    }

    /**
     * Create Collection in MongoDB
     *
     * @author Nick Brandelski
     * @lastModified 25-02-2025
     */
    public void createCollection(String collectionName) {
        database.createCollection(collectionName);
        System.out.println("Collection " + collectionName + " created");
    }

    /**
     * Close MongoDB Connection
     *
     * @author Nick Brandelski
     * @lastModified 24-02-2025
     */
    public void stop() {
        mongoClient.close();
        database = null;
    }

    /**
     * Insert Document into MongoDB in Specific Collection
     *
     * @param collectionName Collection Name
     *                       data Document Data
     * @author Nick Brandelski
     * @lastModified 02-03-2025
     */
    public void insertDocument(String collectionName, Document data) {
        MongoCollection<org.bson.Document> collection = database.getCollection(collectionName);
        if (collection.find(eq("_id", data.get("_id"))).first() == null) {
            collection.insertOne(data);
        }
        else System.out.println("Document with id: " + data.get("_id") + " is already in database");
    }

    /**
     * Exists Collection
     *
     * @param collectionName Collection Name
     * @author Nick Brandelski
     * @lastModified 16-03-2025
     */
    public boolean existsCollection(String collectionName) {
        for (String name : database.listCollectionNames()) {
            if (name.equals(collectionName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Drop specific Collection
     *
     * @param collectionName Collection Name
     * @author Nick Brandelski
     * @lastModified 24-02-2025
     */
    public void dropCollection(String collectionName) {
        MongoCollection<org.bson.Document> collection = database.getCollection(collectionName);
        collection.drop();
    }

    /**
     * Drop Single Document from specific Collection
     *
     * @param collectionName Collection Name
     *                       _id Document ID
     * @author Nick Brandelski
     * @lastModified 24-02-2025
     */
    public void dropDocument(String collectionName, String _id) {
        MongoCollection<org.bson.Document> collection = database.getCollection(collectionName);
        collection.deleteOne(eq("_id", new ObjectId(_id)));
    }

    /**
     * Get Documents from specific Collection
     *
     * @param collectionName Collection Name
     * @author Nick Brandelski
     * @lastModified 24-02-2025
     */
    public List<Document> getDocuments(String collectionName) {
        MongoCollection<org.bson.Document> collection = database.getCollection(collectionName);
        List<Document> documents = new ArrayList<>();
        collection.find().into(documents);
        return documents;
    }

    /**
     * Get One Document from specific Collection
     *
     * @param collectionName Collection Name
     * @author Nick Brandelski
     * @lastModified 19-03-2025
     */
    public Document getOneDocument(String collectionName) {
        MongoCollection<org.bson.Document> collection = database.getCollection(collectionName);
        return collection.find().first();
    }

    /**
     * Get Single Document from specific Collection
     *
     * @param collectionName Collection Name
     *                       _id Document ID
     * @author Nick Brandelski
     * @lastModified 24-02-2025
     */
    public org.bson.Document getDocument(String collectionName, String _id) {
        MongoCollection<org.bson.Document> collection = database.getCollection(collectionName);
        return collection.find(eq("_id", _id)).first();
    }

    /**
     * Count Documents in Collection
     *
     * @param collectionName Collection Name
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public int countDocuments(String collectionName) {
        return (int) database.getCollection(collectionName).countDocuments();
    }

    /**
     * For Debugging Purposes - Prints all Collections and their sizes
     *
     * @author Nick Brandelski
     * @lastModified 24-02-2025
     */
    public void debugGetAllCollectionsandSizes(){
        for (String name : database.listCollectionNames()) {
            System.out.println(name + " - " + database.getCollection(name).countDocuments());
        }
    }

    /**
     * Erstellt eine Abfrage, die alle Dokumente in der speech-Collection findet, deren speaker mit der übergebenen Sprecher-ID übereinstimmt.
     * @param speakerId
     * @author Ekin Ala
     */
    public List<Speech> getSpeechesForSpeaker(String speakerId){
        List<Speech> speeches = new ArrayList<>();
        try {
            Document query = new Document("speaker", speakerId);
            FindIterable<Document> documents = database.getCollection("speech").find(query);

            for (Document doc : documents) {
                Speech speech = new Speech(doc);
                speeches.add(speech);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return speeches;
    }

    /**
     * Findet alle Dokumente in der speech-Collection, deren agenda.id mit der übergebenen Tagesordnungspunkt-ID übereinstimmt.
     * @param agendaId
     * @author Ekin Ala
     */
    public List<Speech> getSpeechesForAgendaItem(String agendaId) {
        List<Speech> speeches = new ArrayList<>();

        try {
            Document query = new Document("agenda.id", agendaId);
            FindIterable<Document> documents = database.getCollection("speech").find(query);

            for (Document doc : documents) {
                try {
                    Speech speech = new Speech(doc);
                    speeches.add(speech);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

        return speeches;
    }

    /**
     * Verwendet eine MongoDB-Aggregation-Pipeline, um Tagesordnungspunkte aus der speech-Collection zu extrahieren.
     * Gruppiert nach agenda.id und erhält zusätzliche Felder index und title. Die Ergebnisse werden nach index sortiert.
     * Fügt jedem Dokument eine URL-kodierte Version der ID hinzu, um Probleme bei der URL-Darstellung zu vermeiden.
     * @author Ekin Ala.
     */
    public List<Document> getAllAgendaItems() {
        List<Document> agendaItems = new ArrayList<>();

        try {
            List<Document> pipeline = new ArrayList<>();

            Document groupStage = new Document("$group",
                    new Document("_id", "$agenda.id")
                            .append("index", new Document("$first", "$agenda.index"))
                            .append("title", new Document("$first", "$agenda.title"))
                            .append("id", new Document("$first", "$agenda.id"))
            );
            pipeline.add(groupStage);

            Document sortStage = new Document("$sort",
                    new Document("index", 1)
            );
            pipeline.add(sortStage);

            List<Document> results = new ArrayList<>();
            database.getCollection("speech").aggregate(pipeline).into(results);

            // Füge encodedId hinzu damit es angezeigt werden kann, weil Probleme mit URL
            for (Document doc : results) {
                String originalId = doc.getString("id");
                // URL-kodieren mit Java URLEncoder
                String encodedId = java.net.URLEncoder.encode(originalId, StandardCharsets.UTF_8);
                doc.append("encodedId", encodedId);
                agendaItems.add(doc);
            }


        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

        return agendaItems;
    }

//    /**
//     * Gibt die MongoDB-Datenbank-Instanz zurück
//     * @return Die MongoDatabase-Instanz
//     * @author Ekin Ala
//     */
//    public MongoDatabase getDatabase() {
//        return database;
//    }

    /**
     * Führt eine MongoDB-Aggregationspipeline aus und gibt das Ergebnis zurück
     * @param collectionName Name der Collection
     * @param pipeline Die Aggregationspipeline
     * @return Liste von Dokumenten als Ergebnis der Aggregation
     * @author Ekin Ala
     */
    public List<Document> aggregate(String collectionName, List<Document> pipeline) {
        List<Document> results = new ArrayList<>();
        try {
            MongoCollection<Document> collection = database.getCollection(collectionName);
            collection.aggregate(pipeline).into(results);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return results;
    }

    /**
     * Führt eine MongoDB-Aggregationspipeline aus und gibt das erste Ergebnis zurück
     * @param collectionName Name der Collection
     * @param pipeline Die Aggregationspipeline
     * @return Das erste Dokument als Ergebnis der Aggregation oder null
     * @author Ekin Ala
     */
    public Document aggregateFirst(String collectionName, List<Document> pipeline) {
        try {
            MongoCollection<Document> collection = database.getCollection(collectionName);
            return collection.aggregate(pipeline).first();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * For Debugging Purposes - Clears Target MongoDB and copies selected Collections from Source MongoDB
     *
     * WARNING: This will clear the Target Database, so data will be lost!
     *
     * @author Nick Brandelski
     * @lastModified 25-02-2025
     */
    public void debugClearAllTargetCollectionsAndCopySource(String[] CollectionsToCopy, Properties SourceConnection){
        if (SourceConnection != null) {
            String host = SourceConnection.getProperty("remote_host");
            int port = Integer.parseInt(SourceConnection.getProperty("remote_port"));
            String user = SourceConnection.getProperty("remote_user");
            String password = SourceConnection.getProperty("remote_password");
            String databaseName = SourceConnection.getProperty("remote_database");

            ServerAddress serverAddress = new ServerAddress(host, port);
            MongoCredential credential = MongoCredential.createCredential(user, databaseName, password.toCharArray());

            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyToClusterSettings(builder -> builder.hosts(Collections.singletonList(serverAddress)))
                    .credential(credential)
                    .build();

            MongoClient sourceMongoClient = MongoClients.create(settings);
            MongoDatabase sourceDatabase = sourceMongoClient.getDatabase(databaseName);

            for (String collection : database.listCollectionNames()) {
                System.out.println("Dropping Target Collection: " + collection);
                dropCollection(collection);
            }

            for (String collectionName : CollectionsToCopy) {
                System.out.println("Copying Collection to Target: " + collectionName);
                createCollection(collectionName);
                database.getCollection(collectionName)
                        .insertMany(sourceDatabase.getCollection(collectionName).find().into(new ArrayList<>()));
            }

            sourceMongoClient.close();
        }
    }

    public MongoCollection<Document> getCollection(String textAnalysis) {
        return database.getCollection(textAnalysis);
    }

    public Map<String, Map<String, Integer>> getTextAnalysis(ArrayList<String> IDs){
        Map<String, Map<String, Integer>> result = new HashMap<>();
        HashMap<String, Integer> pos = new HashMap<>();
        HashMap<String, Integer> topics = new HashMap<>();
        HashMap<String, Integer> sentiment = new HashMap<>();
        HashMap<String, Integer> namedEntities = new HashMap<>();
        MongoCursor cursor = null;
        if (IDs == null){
            cursor = database.getCollection("textAnalysis").find().iterator();
        } else {
            cursor = database.getCollection("textAnalysis").find(eq("_id", new Document("$in", IDs))).iterator();
        }
        while (cursor.hasNext()) {
            org.bson.Document doc = (org.bson.Document) cursor.next();
            ArrayList<Document> posCursor = (ArrayList<Document>) doc.get("poses");
            ArrayList<Document> topicsCursor = (ArrayList<Document>) doc.get("topics");
            ArrayList<Document> sentimentCursor = (ArrayList<Document>) doc.get("vaderSentiment");
            ArrayList<Document> namedEntitiesCursor = (ArrayList<Document>) doc.get("namedEntities");

            for (Document posDoc : posCursor) {
                String posTag = posDoc.get("posValue").toString();
                if (pos.containsKey(posTag)) {
                    pos.put(posTag, pos.get(posTag) + 1);
                } else {
                    pos.put(posTag, 1);
                }
            }
            for (Document topicDoc : topicsCursor) {
                String topic = topicDoc.get("value").toString();
                if (topics.containsKey(topic)) {
                    topics.put(topic, topics.get(topic) + 1);
                } else {
                    topics.put(topic, 1);
                }
            }
            for (Document sentimentDoc : sentimentCursor) {
                String sentimentValue = sentimentDoc.get("sentiment").toString();
                if (sentiment.containsKey(sentimentValue)) {
                    sentiment.put(sentimentValue, sentiment.get(sentimentValue) + 1);
                } else {
                    sentiment.put(sentimentValue, 1);
                }
            }
            for (Document namedEntityDoc : namedEntitiesCursor) {
                String namedEntity = namedEntityDoc.get("namedEntityValue").toString();
                if (namedEntities.containsKey(namedEntity)) {
                    namedEntities.put(namedEntity, namedEntities.get(namedEntity) + 1);
                } else {
                    namedEntities.put(namedEntity, 1);
                }
            }
        }
        result.put("pos", pos);
        result.put("topics", topics);
        result.put("sentiment", sentiment);
        result.put("namedEntities", namedEntities);
        System.out.println(result.toString());
        return result;
    }
}

