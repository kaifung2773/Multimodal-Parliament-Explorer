package de.Gruppe_8_4.Multimodal_Explorer.Classes;

import de.Gruppe_8_4.Multimodal_Explorer.Interfaces.Tex;

public class SpeakerImage implements Tex {
    private String _id; // ID of Speaker
    private String imageURL;
    private int fileSize;
    private String fileType;

    /**
     * Constructor for SpeakerImage
     * @param data Document
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public SpeakerImage(org.bson.Document data) {
        this._id = data.getString("_id");
        this.imageURL = data.getString("imageURL");
        this.fileSize = data.getInteger("fileSize");
        this.fileType = data.getString("fileType");
    }

    /**
     * Constructor for SpeakerImage
     *
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public String getID() {
        return this._id;
    }

    /**
     * Get URL of Image
     *
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public String getImageURL() {
        return this.imageURL;
    }

    /**
     * Get File Size
     *
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public int getFileSize() {
        return this.fileSize;
    }

    /**
     * Get File Type
     *
     * @lastModified 01.03.2025
     * @author Nick Brandelski
     */
    public String getFileType() {
        return this.fileType;
    }

    /**
     * Converts the object to a text representation.
     *
     * @return The text representation of the object.
     * @lastModified 22.03.2025
     * @author Nick Brandelski
     */
    @Override
    public String toTex() {
        return "SpeakerImage{" +
                "_id='" + _id + '\'' +
                ", imageURL='" + imageURL + '\'' +
                ", fileSize=" + fileSize +
                ", fileType='" + fileType + '\'' +
                '}';
    }
}
