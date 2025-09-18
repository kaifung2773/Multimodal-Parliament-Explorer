package de.Gruppe_8_4.Multimodal_Explorer.Classes.Parser;

import de.Gruppe_8_4.Multimodal_Explorer.Classes.SpeechContent;
import de.Gruppe_8_4.Multimodal_Explorer.Handlers.MongoDatabaseHandler;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class SpeechParser {
    private MongoDatabaseHandler mongoDatabaseHandler;

    public SpeechParser(MongoDatabaseHandler mongoDatabaseHandler) {
        this.mongoDatabaseHandler = mongoDatabaseHandler;
    }

    /**
     * Parse Speech from XML File
     *
     * @param file File
     * @return Node - Node
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 09-03-2025
     */
    public void parseSpeech(File file) {
        try {
            SimpleDateFormat sdfDate = new SimpleDateFormat("dd.MM.yyyy");
            SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm");

            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(file);

            int amntProtocols = 0;

            //<dbtplenarprotokoll vertrieb="Bundesanzeiger Verlagsgesellschaft mbH, Postfach 1 0 05 34, 50445 Köln, Telefon (02 21) 97 66 83 40, Fax (02 21) 97 66 83 44, www.betrifft-gesetze.de"
            // herstellung="H. Heenemann GmbH  Co. KG, Buch- und Offsetdruckerei, Bessemerstraße 83–91, 12103 Berlin, www.heenemann-druck.de"
            // sitzung-ort="Berlin" herausgeber="Deutscher Bundestag" issn="0722-7980" wahlperiode="20" sitzung-nr="24"
            // sitzung-datum="23.03.2022" sitzung-start-uhrzeit="9:00" sitzung-ende-uhrzeit="18:21" sitzung-naechste-datum="24.23.2022"
            // start-seitennr="1921">

            Node protocol = getNodeFromDocumentList(doc, "dbtplenarprotokoll");
            int wp = Integer.parseInt(protocol.getAttributes()
                    .getNamedItem("wahlperiode").getNodeValue());
            int index = Integer.parseInt(protocol.getAttributes()
                    .getNamedItem("sitzung-nr").getNodeValue());
            Date date = new Date(sdfDate.parse(protocol.getAttributes()
                    .getNamedItem("sitzung-datum").getNodeValue()).getTime());
            Time startTime = new Time(sdfTime.parse(protocol.getAttributes()
                    .getNamedItem("sitzung-start-uhrzeit").getNodeValue()).getTime());
            Time endTime = new Time(sdfTime.parse(protocol.getAttributes()
                    .getNamedItem("sitzung-ende-uhrzeit").getNodeValue()).getTime());

            //<plenarprotokoll-nummer>Plenarprotokoll <wahlperiode>20</wahlperiode>/<sitzungsnr>24</sitzungsnr>
            //			</plenarprotokoll-nummer>

            Node titleNode = getNodeFromDocumentList(doc, "plenarprotokoll-nummer");
            String title = titleNode.getTextContent();

            //<veranstaltungsdaten>
            //				<ort>Berlin</ort>, <datum date="23.03.2022">Mittwoch, den 23. März 2022</datum>
            //			</veranstaltungsdaten>

            Node placeNode = getNodeFromDocumentList(doc, "ort");
            String place = placeNode.getTextContent();

            // Agenda from Inhaltsverzeichnis, reconstruction of Uebung2!!!
            NodeList ivzBlocks = getNodesFromDocumentList(doc, "ivz-block");
            for (int i = 0; i < ivzBlocks.getLength(); i++) {
                Node ivzBlock = ivzBlocks.item(i);
                ArrayList<Node> list = getNodesFromNode(ivzBlock, "ivz-block-titel");
                if (list.size() == 1) {
                    // Get Agenda Information
                    Node ivzBlockTitel = list.get(0);
                    String agendaIndex = ivzBlockTitel.getTextContent().replace(":", "");
                    if (agendaIndex.contains("Anlage")) {
                        continue;
                    }
                    String agendaTitle = "";
                    ArrayList<Node> ivzEintrage = getNodesFromNode(ivzBlock, "ivz-eintrag");
                    for (Node ivzEintrag : ivzEintrage) {
                        Node ivzEintragInhalt = getNodesFromNode(ivzEintrag, "ivz-eintrag-inhalt").get(0);
                        if (ivzEintragInhalt.getChildNodes().getLength() == 1) {
                            agendaTitle = ivzEintragInhalt.getTextContent();
                            break;
                        }
                    }
                    if (agendaTitle.equals("")) {
                        continue;
                    }
                    HashMap<String, ArrayList<Node>> agendaRedenHash = new HashMap<>();
                    agendaRedenHash.put(ivzBlockTitel.getTextContent(), new ArrayList<>());
                    // Query Tagesordnungspunkte
                    NodeList tagesordnungspunkte = getNodesFromDocumentList(doc, "tagesordnungspunkt");
                    for (int j = 0; j < tagesordnungspunkte.getLength(); j++) {
                        Node tagesordnungspunkt = tagesordnungspunkte.item(j);
                        String topID = tagesordnungspunkt.getAttributes().getNamedItem("top-id").getTextContent();
                        for (String key : agendaRedenHash.keySet()) {
                            if (key.contains(topID) || topID.contains(key)) {
                                ArrayList<Node> redeNodes = getNodesFromNode(tagesordnungspunkt, "rede");
                                if (redeNodes.size() != 0){
                                    agendaRedenHash.get(key).addAll(redeNodes);
                                }
                            }
                        }
                    }
                    ArrayList<String> keystoRemove = new ArrayList<>();
                    for (String key : agendaRedenHash.keySet()) {
                        if (agendaRedenHash.get(key).size() == 0) {
                            keystoRemove.add(key);
                        }
                    }
                    for (String key : keystoRemove) {
                        agendaRedenHash.remove(key);
                    }
                    if (agendaRedenHash.keySet().size() == 0){
                        continue;
                    }
                    for (int j = 0; j < agendaRedenHash.keySet().size(); j++) {
                        String agendaID = (agendaIndex + agendaTitle).replace(" ", "_").replace(".", "");
                        for (Node speech : agendaRedenHash.get(agendaRedenHash.keySet().toArray()[j])) {
                            String speechID = speech.getAttributes().getNamedItem("id").getTextContent();
                            String speakerID = "";
                            Boolean stopwithSpeaker = false;

                            ArrayList<SpeechContent> content = new ArrayList<>();

                            NodeList speechNodes = speech.getChildNodes();
                            for (int k = 0; k < speechNodes.getLength(); k++) {
                                Node speechNode = speechNodes.item(k);
                                switch (speechNode.getNodeName()) {
                                    case "p":
                                        String className = "";
                                        if (speechNode.hasAttributes()) {
                                            className = speechNode.getAttributes().getNamedItem("klasse").getTextContent();
                                        }
                                        switch (className) {
                                            case "redner":
                                                speakerID = getNodesFromNode(speechNode, "redner").get(0).getAttributes().getNamedItem("id").getTextContent();
                                                if (stopwithSpeaker) {
                                                    stopwithSpeaker = false;
                                                }
                                                break;
                                            default:
                                                if (stopwithSpeaker) {
                                                    break;
                                                }
                                                org.bson.Document document = new org.bson.Document();
                                                document.append("id", speechID + "-" + k);
                                                document.append("speaker", speakerID);
                                                document.append("text", speechNode.getTextContent());
                                                document.append("type", "text");
                                                content.add(new SpeechContent(document));
                                        }
                                        break;
                                    case "name":
                                        stopwithSpeaker = true;
                                        break;
                                    case "kommentar":
                                        if (stopwithSpeaker) {
                                            continue;
                                        }
                                        org.bson.Document document = new org.bson.Document();
                                        document.append("id", speechID + "-" + k);
                                        document.append("speaker", speakerID);
                                        document.append("text", speechNode.getTextContent());
                                        document.append("type", "comment");
                                        content.add(new SpeechContent(document));
                                        break;
                                }
                            }
                            StringBuilder txt = new StringBuilder();
                            for (SpeechContent speechContent : content) {
                                if (speechContent.getType().equals("comment")) {
                                    continue;
                                }
                                txt.append(speechContent.getText()).append(" ");
                            }
                            org.bson.Document agendaDoc = new org.bson.Document();
                            agendaDoc.append("index", agendaIndex);
                            agendaDoc.append("id", agendaID);
                            agendaDoc.append("title", agendaTitle);

                            org.bson.Document protocolDoc = new org.bson.Document();
                            protocolDoc.append("date", date.getTime());
                            protocolDoc.append("starttime", startTime.getTime());
                            protocolDoc.append("endtime", endTime.getTime());
                            protocolDoc.append("index", index);
                            protocolDoc.append("title", title);
                            protocolDoc.append("place", place);
                            protocolDoc.append("wp", wp);

                            amntProtocols++;

                            parseSpeechData(protocolDoc, agendaDoc, content, speechID, speakerID);
                        }
                    }
                }
            }
            if (amntProtocols > 0) {
                System.out.println("Loaded protocol " + index);
            } else {
                org.bson.Document protocolDoc = new org.bson.Document();
                ArrayList<Integer> skipprotocols = new ArrayList<>();
                if (!this.mongoDatabaseHandler.existsCollection("metadata")) {
                    this.mongoDatabaseHandler.createCollection("metadata");
                    protocolDoc.append("_id", "0");
                    this.mongoDatabaseHandler.insertDocument("metadata", protocolDoc);
                } else {
                    protocolDoc = this.mongoDatabaseHandler.getDocument("metadata", "0");
                    skipprotocols = (ArrayList<Integer>) protocolDoc.get("skipping");
                }
                if (!skipprotocols.contains(index)) {
                    skipprotocols.add(index);
                    protocolDoc.put("skipping", skipprotocols);
                    this.mongoDatabaseHandler.updateKey("metadata", "0", "skipping", skipprotocols);
                }

                System.out.println("No protocols loaded");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Parse Speech Data into MongoDB
     *
     * @param protocol Document
     * @param agenda Document
     * @param textContent ArrayList<SpeechContent>
     * @param speechID String
     * @param speakerID String
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 14-03-2025
     */
    private void parseSpeechData(org.bson.Document protocol, org.bson.Document agenda, ArrayList<SpeechContent> textContent, String speechID, String speakerID){
        org.bson.Document speechDoc = new org.bson.Document();
        speechDoc.append("_id", speechID);
        StringBuilder text = new StringBuilder();
        for (SpeechContent speechContent : textContent) {
            if (speechContent.getType().equals("comment")) {
                continue;
            }
            text.append(speechContent.getText()).append(" ");
        }
        speechDoc.append("text", text.toString());
        speechDoc.append("speaker", speakerID);
        speechDoc.append("protocol", protocol);

        ArrayList<org.bson.Document> textContentArray = new ArrayList<>();
        for (SpeechContent speechContent : textContent) {
            org.bson.Document speechPart = new org.bson.Document();
            speechPart.append("_id", speechContent.getID());
            speechPart.append("speaker", speakerID);
            speechPart.append("text", speechContent.getText());
            speechPart.append("type", speechContent.getType());
            textContentArray.add(speechPart);
        }
        speechDoc.append("textContent", textContentArray);
        speechDoc.append("agenda", agenda);

        //System.out.println(speechDoc.toString());

        this.mongoDatabaseHandler.insertDocument("speech", speechDoc);
    }

    /**
     * Read Tag from Document and get a List of Nodes
     *
     * @param node Node
     * @param tag String
     * @return ArrayList
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 09-03-2025
     */
    private ArrayList<Node> getNodesFromNode(Node node, String tag){
        ArrayList<Node> nodes = new ArrayList<>();
        NodeList nodeList = node.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node child = nodeList.item(i);
            if (child.getNodeName().equals(tag)) {
                nodes.add(child);
            }
        }
        return nodes;
    }

    /**
     * Read Tag from Document and get a List of Nodes
     *
     * @param doc Document
     * @param tag String
     * @return NodeList - NodeList
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 09-03-2025
     */
    private NodeList getNodesFromDocumentList(Document doc, String tag){
        return doc.getElementsByTagName(tag);
    }

    /**
     * Read Tag from Document and get first Node
     *
     * @param doc Document
     * @param tag String
     * @return Node - Node
     *
     * @author Nick Brandelski
     * @modifyingAuthors: Nick Brandelski
     * @lastModified 09-03-2025
     */
    private Node getNodeFromDocumentList(Document doc, String tag){
        return doc.getElementsByTagName(tag).item(0);
    }
}
