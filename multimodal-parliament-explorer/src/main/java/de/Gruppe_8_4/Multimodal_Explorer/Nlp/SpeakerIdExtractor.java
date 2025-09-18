package de.Gruppe_8_4.Multimodal_Explorer.Nlp;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.Arrays;

/**
 * A simple utility class that extracts a speaker's ID from a JSON file.
 * <p>
 * The JSON file ("sitzung_196_top_5.json") is stored in the resources folder.
 * Each entry has a name, a URL, and a speaker ID (redner_id). This class provides
 * a method to return the redner_id of the first entry whose URL contains a given string.
 * </p>
 *
 * @author Chingis Shamuratov
 */
public class SpeakerIdExtractor {

    /**
     * A simple POJO that represents one JSON entry.
     */
    public static class Entry {
        public String name;
        public String url;
        public String redner_id;
        public String speech_id;

        /**
         * Default constructor needed by Jackson.
         */
        public Entry() { }

        public String getName() {
            return name;
        }
        public void setName(String name) {
            this.name = name;
        }
        public String getUrl() {
            return url;
        }
        public void setUrl(String url) {
            this.url = url;
        }
        public String getRedner_id() {
            return redner_id;
        }
        public void setRedner_id(String redner_id) {
            this.redner_id = redner_id;
        }
        public String speech_id() {
            return speech_id;
        }
        public void setSpeech_id(String speech_id) {
            this.speech_id = speech_id;
        }
    }

    /**
     * Reads the JSON file from the resources folder and returns the speaker ID of the
     * first entry whose URL contains the given substring.
     *
     * @param fileName the substring to search for in the "url" field.
     * @return the redner_id of the first matching entry, or null if none is found.
     * @throws Exception if there is an error reading or parsing the JSON file.
     *
     * @author Chingis Shamuratov
     */
    public static String getSpeakerId(String fileName) throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        // Open the JSON file from the resources folder.
        try (InputStream in = SpeakerIdExtractor.class.getResourceAsStream("/sitzung_196_top_5.json")) {
            if (in == null) {
                throw new IllegalArgumentException("File 'sitzung_196_top_5.json' not found in resources folder.");
            }

            // Convert the JSON array into an array of Entry objects.
            Entry[] entries = mapper.readValue(in, Entry[].class);


            String fileNameNoExt = fileName.replace(".mp4", "");
            // Return the redner_id of the first entry whose URL contains the given substring.
            return Arrays.stream(entries)
                    .filter(e -> e.getName() != null && e.getName().contains(fileNameNoExt))
                    .map(Entry::getRedner_id)
                    .findFirst()
                    .orElse(null);
        }
    }
}
