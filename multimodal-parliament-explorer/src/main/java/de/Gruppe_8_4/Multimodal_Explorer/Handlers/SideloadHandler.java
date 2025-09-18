package de.Gruppe_8_4.Multimodal_Explorer.Handlers;

import org.bson.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.List;

/**
 * Extra Handler to fix Data with Custom Sideloads
 */
public class SideloadHandler {
    private MongoDatabaseHandler mongoDatabaseHandler;

    public SideloadHandler(MongoDatabaseHandler mongoDatabaseHandler) {
        this.mongoDatabaseHandler = mongoDatabaseHandler;
    }

    /**
     * Check if the party field is missing in some speakers and if it is, load parties from local Data and fill DB
     *
     * @author Nick Brandelski
     * @lastModified 12-03-2025
     */
    public void checkandinsertParty(){
        List<Document> speakers =  this.mongoDatabaseHandler.getDocuments("speaker");
        LocalFileHandler localFileHandler = new LocalFileHandler();
        try {
            File xml = localFileHandler.readTemporaryFile("MDB_STAMMDATEN.XML");
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            org.w3c.dom.Document doc = db.parse(xml);

            NodeList MDBs = doc.getElementsByTagName("MDB");

            for (Document speaker : speakers) {
                if (speaker.containsKey("party")) {
                    continue;
                }
                System.out.println(speaker.getString("_id"));
                System.out.println("finding:::");
                Node speakerMDB = null;
                for (int i = 0; i < MDBs.getLength(); i++) {
                    Node MDB = MDBs.item(i);
                    NodeList children = MDB.getChildNodes();
                    for (int j = 0; j < children.getLength(); j++) {
                        Node child = children.item(j);
                        if (child.getNodeName().equals("ID")){
                            if (child.getTextContent().equals(speaker.getString("_id"))){
                                speakerMDB = MDB;
                            }
                        }
                    }
                }
                if (speakerMDB == null) {
                    this.mongoDatabaseHandler.updateKey("speaker", speaker.getString("_id"), "party", "");
                } else {
                    NodeList children = speakerMDB.getChildNodes();
                    for (int j = 0; j < children.getLength(); j++) {
                        Node child = children.item(j);
                        if (child.getNodeName().equals("BIOGRAFISCHE_ANGABEN")){
                            NodeList bioAngaben = child.getChildNodes();
                            for (int k = 0; k < bioAngaben.getLength(); k++) {
                                Node bioAngabe = bioAngaben.item(k);
                                if (bioAngabe.getNodeName().equals("PARTEI_KURZ")){
                                    System.out.println("found Partei " + bioAngabe.getTextContent());
                                    this.mongoDatabaseHandler.updateKey("speaker", speaker.getString("_id"), "party", bioAngabe.getTextContent());
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
