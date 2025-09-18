package de.Gruppe_8_4.Multimodal_Explorer.Classes;

import de.Gruppe_8_4.Multimodal_Explorer.Interfaces.Tex;

import java.nio.charset.StandardCharsets;

/**
 * IMPORTED AND REWRITTEN FROM Übung 4 - Nick Brandelski
 */
public class SpeechContent implements Tex {
    private String _id;
    private String speaker;
    private String text;
    private String type;

    /**
     * Constructor for SpeechContent
     * @param data Document
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public SpeechContent(org.bson.Document data) {
        this._id = data.getString("id");
        this.speaker = data.getString("speaker");
        this.text = data.getString("text");
        this.type = data.getString("type");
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
     * Get Text
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public String getText() {
        return this.text;
    }

    /**
     * Get Text Type (content, comment...)
     *
     * @lastModified 02.03.2025
     * @author Nick Brandelski
     */
    public String getType() {
        return this.type;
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
     * Get Text for Tex Document
     *
     * @lastModified 22.03.2025
     * @author Nick Brandelski
     */
    public String toTex() {
        if (getType().equals("comment")){
            return "\n\n\\hl{" + new String(text.getBytes(), StandardCharsets.UTF_8) + "}}";
        } else {
            return new String(text.getBytes(), StandardCharsets.UTF_8) + " ";
        }
    }
}
