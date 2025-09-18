package de.Gruppe_8_4.Multimodal_Explorer.Classes;

import de.Gruppe_8_4.Multimodal_Explorer.Interfaces.Tex;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.ArrayList;
import org.bson.Document;

/**
 * IMPORTED AND REWRITTEN FROM Übung 4 - Nick Brandelski
 */
public class Speech implements Tex {
    private String _id;
    private String fullText;
    private String speaker;

    // protocol object
    private Date date;
    private Date startTime;
    private Date endTime;
    private Integer protocolIndex;
    private Integer wp;
    private String title;
    private String place;

    // Speech splitted
    private ArrayList<SpeechContent> content;

    // Agenda
    private String agendaIndex;
    private String agendaID;
    private String agendaTitle;

    /**
     * Constructor for Speech
     *
     * @param data Document
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public Speech(Document data) {
        this._id = data.getString("_id");
        this.fullText = data.getString("text");
        this.speaker = data.getString("speaker");

        // Protokolldaten
        this.date = new Date(data.get("protocol", Document.class).getLong("date"));
        this.startTime = new Date(data.get("protocol", Document.class).getLong("starttime"));
        this.endTime = new Date(data.get("protocol", Document.class).getLong("endtime"));
        this.protocolIndex = data.get("protocol", Document.class).getInteger("index");
        this.wp = data.get("protocol", Document.class).getInteger("wp");
        this.title = data.get("protocol", Document.class).getString("title");
        this.place = data.get("protocol", Document.class).getString("place");

        // Agendadaten
        this.agendaIndex = data.get("agenda", Document.class).getString("index");
        this.agendaID = data.get("agenda", Document.class).getString("id");
        this.agendaTitle = data.get("agenda", Document.class).getString("title");

        // **Hier wird die problematische Verarbeitung von `textContent` ersetzt**
        Object contentObject = data.get("textContent");
        this.content = new ArrayList<>();

        if (contentObject instanceof List) {
            List<?> rawList = (List<?>) contentObject;
            for (Object item : rawList) {
                if (item instanceof Document) {
                    this.content.add(new SpeechContent((Document) item));
                } else if (item instanceof String) {
                    Document tempDoc = new Document("text", item);
                    this.content.add(new SpeechContent(tempDoc));
                }
            }
        }
    }

    /**
     * Get ID
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public String getID() {
        return this._id;
    }

    /**
     * Get Full Text
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public String getFullText() {
        return this.fullText;
    }

    /**
     * Get Speaker
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public String getSpeaker() {
        return this.speaker;
    }

    /**
     * Get Date
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public Date getDate() {
        return this.date;
    }

    /**
     * Get Start Date
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * Get End Date
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * Get Protocol Index
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public Integer getProtocolIndex() {
        return this.protocolIndex;
    }

    /**
     * Get Wahlperiode
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public Integer getWP() {
        return this.wp;
    }

    /**
     * Get Title
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * Get Place
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public String getPlace() {
        return this.place;
    }

    /**
     * Get Content
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public ArrayList<SpeechContent> getContent() {
        return this.content;
    }

    /**
     * Get Agenda Index
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public String getAgendaIndex() {
        return this.agendaIndex;
    }

    /**
     * Get Agenda ID
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public String getAgendaID() {
        return this.agendaID;
    }

    /**
     * Get Agenda Title
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public String getAgendaTitle() {
        return this.agendaTitle;
    }

    /** Getter-Methoden für NLP-Daten, die von CASStorage genutzt werden **/

// Tokenisiert den Text in Wörter
    public List<String> getTokens() {
        return content.stream()
                .flatMap(sc -> List.of(sc.getText().split("\\s+")).stream())
                .collect(Collectors.toList());
    }

    // Gibt die einzelnen Sätze zurück
    public List<String> getSentences() {
        return content.stream().map(SpeechContent::getText).collect(Collectors.toList());
    }

    // Platzhalter für POS-Tags
    public List<String> getPosTags() {
        return getTokens().stream().map(token -> "NN").collect(Collectors.toList()); // Dummy-Tags
    }

    // Platzhalter für Abhängigkeitsrelationen
    public List<String> getDependencies() {
        return getTokens().stream().map(token -> token + " -> root").collect(Collectors.toList()); // Dummy-Daten
    }

    // Platzhalter für Named Entities
    public List<String> getNamedEntities() {
        return getSentences().stream().map(sentence -> sentence + " (ENTITY)").collect(Collectors.toList()); // Dummy-Daten
    }

    // Platzhalter für Sentiment-Daten
    public List<Document> getSentiments() {
        return getSentences().stream()
                .map(sentence -> new Document("sentence", sentence).append("sentiment", 0.0)) // Dummy-Werte
                .collect(Collectors.toList());
    }

    /**
     * Wandelt die Speech-Instanz in ein BSON-Dokument um.
     * @return Ein BSON-Dokument für MongoDB
     */
    public Document toBsonDocument() {
        Document protocolDoc = new Document()
                .append("date", this.date != null ? this.date.getTime() : null)
                .append("starttime", this.startTime != null ? this.startTime.getTime() : null)
                .append("endtime", this.endTime != null ? this.endTime.getTime() : null)
                .append("index", this.protocolIndex)
                .append("wp", this.wp)
                .append("title", this.title)
                .append("place", this.place);

        Document agendaDoc = new Document()
                .append("index", this.agendaIndex)
                .append("id", this.agendaID)
                .append("title", this.agendaTitle);

        // SpeechContent in einfache Strings umwandeln
        List<String> textContent = content.stream().map(SpeechContent::getText).collect(Collectors.toList());

        return new Document("_id", this._id)
                .append("text", this.fullText)
                .append("speaker", this.speaker)
                .append("protocol", protocolDoc)
                .append("agenda", agendaDoc)
                .append("textContent", textContent);
    }

    public Speech(String id, String text, String speaker) {
        this._id = id;
        this.fullText = text;
        this.speaker = speaker;
        this.date = new Date();
        this.startTime = new Date();
        this.endTime = new Date();
        this.protocolIndex = 0;
        this.wp = 0;
        this.title = "Unbekannt";
        this.place = "Unbekannt";
        this.agendaIndex = "0";
        this.agendaID = "0";
        this.agendaTitle = "Unbekannt";
        this.content = new ArrayList<>();
    }

    /**
     * Converts the object to a tex format
     *
     * @return tex String
     * @lastModified 22.03.2025
     * @author Nick Brandelski
     */
    @Override
    public String toTex() {
        StringBuilder sb = new StringBuilder();
        String lastType = "text";
        for (SpeechContent content : this.content) {
            if (lastType.equals("comment") && !content.getType().equals(lastType)) {
                sb.append("\n\n");
            }
            sb.append(content.toTex());
            lastType = content.getType();
        }
        return sb.toString();
    }




}
