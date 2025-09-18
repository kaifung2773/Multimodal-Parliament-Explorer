package de.Gruppe_8_4.Multimodal_Explorer.Handlers;

import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speaker;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.SpeakerImage;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speech;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.SpeechContent;
import de.Gruppe_8_4.Multimodal_Explorer.extra.MongoDBHelper;
import org.bson.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.util.*;

public class ExportHandler {
    private MongoDatabaseHandler mongoDatabaseHandler;

    private HashMap<String, Speaker> speakers;
    private HashMap<String, Speech> speeches;
    private HashMap<String, SpeakerImage> images;


    public ExportHandler(MongoDatabaseHandler mongoDatabaseHandler, HashMap<String, Speaker> speakers, HashMap<String, Speech> speeches, HashMap<String, SpeakerImage> images) {
        this.mongoDatabaseHandler = mongoDatabaseHandler;
        this.speakers = speakers;
        this.speeches = speeches;
        this.images = images;
    }

    /**
     * Export Selected Speeches to XMI and PDF
     *
     * @param speechIDs IDs to process
     * @return String - fileName
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 20-03-2025
     */
    public String exportReden(ArrayList<String> speechIDs) {
        System.out.println("exporting Analysis");
        MongoDBHelper mongoDBHelper = new MongoDBHelper(this.mongoDatabaseHandler);
        if (speechIDs != null) {
            List<Map<String, Object>> topics = mongoDBHelper.getTopicsForBubbleChartFiltered(speechIDs);
            List<Map<String, Object>> sentiments = mongoDBHelper.getSentimentDataForRadarChartFiltered(speechIDs);
            List<Map<String, Object>> pos = mongoDBHelper.getPosDataForBarChartFiltered(speechIDs);
            Map<String, Object> namedEntities = mongoDBHelper.getNamedEntitiesForSunburstChartFiltered(speechIDs);
            Map<Speech, Speaker> speeches = new HashMap<>();
            for (String speechID : speechIDs) {
                if (this.speeches.containsKey(speechID)) {
                    if (this.speakers.containsKey(this.speeches.get(speechID).getSpeaker())) {
                        speeches.put(this.speeches.get(speechID), this.speakers.get(this.speeches.get(speechID).getSpeaker()));
                    } else {
                        speeches.put(this.speeches.get(speechID), null);
                    }
                }
            }
            String filePath = writeXMI(speeches, topics, sentiments, pos, namedEntities);
            PDFHandler pdfHandler = new PDFHandler(this.mongoDatabaseHandler);
            pdfHandler.transposetoPDF(speeches, topics, sentiments, pos, namedEntities);
            System.out.println(filePath);
        } else {
            List<Map<String, Object>> topics = mongoDBHelper.getTopicsForBubbleChart();
            List<Map<String, Object>> sentiments = mongoDBHelper.getSentimentDataForRadarChart();
            List<Map<String, Object>> pos = mongoDBHelper.getPosDataForBarChart();
            Map<String, Object> namedEntities = mongoDBHelper.getNamedEntitiesForSunburstChart();
            String filePath = writeXMI(null, topics, sentiments, pos, namedEntities);
            PDFHandler pdfHandler = new PDFHandler(this.mongoDatabaseHandler);
            pdfHandler.transposetoPDF(null, topics, sentiments, pos, namedEntities);
            System.out.println(filePath);
        }
        return "";
    }

    /**
     * Export to XML
     *
     * @param speeches Documents and Speakers
     *                 pos HashMap
     *                 topics HashMap
     *                 sentiment HashMap
     *                 namedEntities HashMap
     * @return String - fileName
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 20-03-2025
     */
    private String writeXMI(Map<Speech, Speaker> speeches, List<Map<String, Object>> topics, List<Map<String, Object>> sentiments, List<Map<String, Object>> pos, Map<String, Object> namedEntities) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            org.w3c.dom.Document doc = db.newDocument();

            Element root = doc.createElement("xmi-export");
            doc.appendChild(root);

            Element analysis = doc.createElement("analysis");
            root.appendChild(analysis);
            Element posAnalysis = doc.createElement("pos");
            analysis.appendChild(posAnalysis);

            for (Map<String, Object> key : pos) {
                Element posElement = doc.createElement("posElement");
                posElement.setAttribute("category", key.get("category").toString());
                posElement.setAttribute("value", key.get("value").toString());
                posAnalysis.appendChild(posElement);
            }
            Element topicsAnalysis = doc.createElement("topics");
            analysis.appendChild(topicsAnalysis);
            for (Map<String, Object> key : topics) {
                Element topicsElement = doc.createElement("topicsElement");
                topicsElement.setAttribute("id", key.get("id").toString());
                topicsElement.setAttribute("value", key.get("value").toString());
                topicsElement.setAttribute("score", key.get("score").toString());
                topicsAnalysis.appendChild(topicsElement);
            }
            Element sentimentAnalysis = doc.createElement("sentiment");
            analysis.appendChild(sentimentAnalysis);
            for (Map<String, Object> key : sentiments) {
                Element sentimentElement = doc.createElement("sentimentElement");
                sentimentElement.setAttribute("category", key.get("category").toString());
                sentimentElement.setAttribute("value", key.get("value").toString());
                sentimentAnalysis.appendChild(sentimentElement);
            }
            Element namedEntitiesAnalysis = doc.createElement("namedEntities");
            analysis.appendChild(namedEntitiesAnalysis);
            for (Map<String, Object> key : (ArrayList<Map<String, Object>>) namedEntities.get("children")) {
                Element namedEntitiesElement = doc.createElement("namedEntitiesElement");
                namedEntitiesElement.setAttribute("name", key.get("name").toString());
                namedEntitiesElement.setAttribute("value", key.get("value").toString());
                namedEntitiesAnalysis.appendChild(namedEntitiesElement);
            }

            Element reden = doc.createElement("reden");
            root.appendChild(reden);
            if (speeches != null) {
                for (Speech speech : speeches.keySet()) {
                    Element rede = doc.createElement("rede");
                    rede.setAttribute("id", speech.getID());
                    rede.setAttribute("title", speech.getAgendaTitle());
                    reden.appendChild(rede);

                    Element textContent = doc.createElement("textContent");
                    rede.appendChild(textContent);
                    ArrayList<SpeechContent> speechContents = speech.getContent();
                    for (SpeechContent speechContent : speechContents) {
                        Element textElement = doc.createElement("textElement");
                        textElement.setAttribute("type", speechContent.getType());
                        textElement.setTextContent(speechContent.getText());
                        textContent.appendChild(textElement);
                    }
                    Element speaker = doc.createElement("speaker");
                    rede.appendChild(speaker);
                    if (speeches.get(speech) != null) {
                        Speaker speakerObj = speeches.get(speech);
                        speaker.setAttribute("id", speakerObj.getID());
                        speaker.setAttribute("firstname", speakerObj.getFirstName());
                        speaker.setAttribute("lastname", speakerObj.getLastname());
                        speaker.setAttribute("title", speakerObj.getTitle());
                        speaker.setAttribute("party", speakerObj.getParty());
                        if (this.images.containsKey(speakerObj.getID())) {
                            speaker.setAttribute("image", this.images.get(speakerObj.getID()).getImageURL());
                        }
                    }
                }
            } else {
                for (Speech speech : this.speeches.values()) {
                    Element rede = doc.createElement("rede");
                    rede.setAttribute("id", speech.getID());
                    rede.setAttribute("title", speech.getAgendaTitle());
                    reden.appendChild(rede);

                    Element textContent = doc.createElement("textContent");
                    rede.appendChild(textContent);
                    ArrayList<SpeechContent> speechContents = speech.getContent();
                    for (SpeechContent speechContent : speechContents) {
                        Element textElement = doc.createElement("textElement");
                        textElement.setAttribute("type", speechContent.getType());
                        textElement.setTextContent(speechContent.getText());
                        textContent.appendChild(textElement);
                    }
                    Element speaker = doc.createElement("speaker");
                    rede.appendChild(speaker);
                    if (this.speakers.containsKey(speech.getSpeaker())) {
                        Speaker speakerObj = this.speakers.get(speech.getSpeaker());
                        speaker.setAttribute("id", speakerObj.getID());
                        speaker.setAttribute("firstname", speakerObj.getFirstName());
                        speaker.setAttribute("lastname", speakerObj.getLastname());
                        speaker.setAttribute("title", speakerObj.getTitle());
                        speaker.setAttribute("party", speakerObj.getParty());

                        if (this.images.containsKey(speakerObj.getID())) {
                            speaker.setAttribute("image", this.images.get(speakerObj.getID()).getImageURL());
                        }
                    }
                }
            }

            String fileName = "./temp/export_" + new Date().getTime() + ".xml";
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);

            StreamResult result = new StreamResult(fileName);
            transformer.transform(source, result);
            return fileName;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
}
