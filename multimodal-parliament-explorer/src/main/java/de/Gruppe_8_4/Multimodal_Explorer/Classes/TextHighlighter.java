package de.Gruppe_8_4.Multimodal_Explorer.Classes;

import java.util.*;
import org.bson.Document; // Using MongoDB Documents for sentiment/annotation data

/**
 * The TextHighlighter class is responsible for annotating and highlighting text.
 * It provides methods for adding sentiment icons to sentences and for colorizing
 * text segments based on Part-Of-Speech (POS) tags and Named Entity Recognition (NER).
 *
 * @author Chingis Shamuratov
 */
public class TextHighlighter {

    /**
     * HighlightResult is a helper class to hold the results of text highlighting.
     * It stores both the colored text and the legends for POS tags and Named Entities.
     */
    public static class HighlightResult {
        public String posesText;
        public String namedEntitiesText;
        public List<Map<String, String>> posesLegend;
        public List<Map<String, String>> namedEntitiesLegend;

        public HighlightResult() {
            // Initialize the legends as empty lists
            posesLegend = new ArrayList<>();
            namedEntitiesLegend = new ArrayList<>();
        }
    }

    /**
     * Adds an info icon after each sentence that has associated sentiment data.
     * Each sentiment document must have the fields: "begin", "end", "sentiment",
     * "subjectivity", "pos", "neu", and "neg".
     *
     * @param text The text to annotate.
     * @param sentimentDocuments A list of sentiment documents with position and sentiment info.
     * @return The annotated text with sentiment info icons.
     */

    public static String annotateSentiment(String text, List<Document> sentimentDocuments) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        // Split the text into sentences using regex to handle ellipsis and other punctuation.
        String[] sentences = text.split("(?<=\\.\\.\\.|[.!?])\\s+");
        StringBuilder annotatedText = new StringBuilder();

        // Keep track of the starting index of each sentence in the original text.
        int sentenceStartIndex = 0;
        for (String sentence : sentences) {
            // Calculate the end index of the current sentence
            int sentenceEndIndex = sentenceStartIndex + sentence.length();

            // Try to find a matching sentiment document for this sentence based on character positions.
            Document matchingDoc = null;
            for (Document doc : sentimentDocuments) {
                // Retrieve begin and end indexes from the document.
                int docBegin = doc.getInteger("begin");
                int docEnd = doc.getInteger("end");
                // Basic check: if the sentiment document completely falls within this sentence.
                if (docBegin >= sentenceStartIndex && docEnd <= sentenceEndIndex) {
                    matchingDoc = doc;
                    break;
                }
            }

            // If a matching sentiment document is found, create an info icon with sentiment data.
            if (matchingDoc != null) {
                String iconHtml = String.format(
                        " <span class=\"sentiment-info-icon\" " +
                                "data-sentiment=\"%f\" data-subjectivity=\"%f\" data-pos=\"%f\" data-neu=\"%f\" data-neg=\"%f\">" +
                                "&#8505;</span>",
                        matchingDoc.getDouble("sentiment"),
                        matchingDoc.getDouble("subjectivity"),
                        matchingDoc.getDouble("pos"),
                        matchingDoc.getDouble("neu"),
                        matchingDoc.getDouble("neg")
                );
                annotatedText.append(sentence).append(iconHtml).append(" ");
            } else {
                annotatedText.append(sentence).append(" ");
            }

            // Update the starting index for the next sentence.
            sentenceStartIndex = sentenceEndIndex + 1; // Assumes a single space between sentences.
        }

        // Return the complete annotated text (trimmed to remove any trailing spaces).
        return annotatedText.toString().trim();
    }

    /**
     * Highlights the text by wrapping segments with HTML span tags to apply color styles
     * based on POS tags and Named Entities. Also builds legends mapping types to colors.
     *
     * @param text The original text to be highlighted.
     * @param poses A list of Documents containing POS tag data with "begin", "end", and "coarseValue" fields.
     * @param namedEntities A list of Documents containing Named Entity data with "begin", "end", and "namedEntityValue" fields.
     * @return An instance of HighlightResult containing the highlighted texts and legends.
     */
    public HighlightResult highlightText(String text, List<Document> poses, List<Document> namedEntities) {
        HighlightResult result = new HighlightResult();

        // --- Process POS Highlights ---
        // Sort the POS documents by their beginning index.
        poses.sort(Comparator.comparingInt(doc -> doc.getInteger("begin")));
        StringBuilder posBuilder = new StringBuilder();
        int currentPosIndex = 0;
        for (Document posDoc : poses) {
            int begin = posDoc.getInteger("begin");
            int end = posDoc.getInteger("end");
            String coarseValue = posDoc.getString("coarseValue");
            // Determine the color for the current POS tag.
            String color = getColorForPOS(coarseValue);

            // Append the text before the highlighted segment.
            if (begin > currentPosIndex) {
                posBuilder.append(escapeHtml(text.substring(currentPosIndex, begin)));
            }

            // Wrap the highlighted segment in a span with the corresponding color.
            String segment = escapeHtml(text.substring(begin, end));
            posBuilder.append("<span style=\"color:" + color + "\">" + segment + "</span>");
            currentPosIndex = end;

            // Add an entry to the POS legend if this tag type is not already added.
            addLegendItem(result.posesLegend, coarseValue, color);
        }
        // Append any remaining text after the last highlight.
        if (currentPosIndex < text.length()) {
            posBuilder.append(escapeHtml(text.substring(currentPosIndex)));
        }
        result.posesText = posBuilder.toString();

        // --- Process Named Entity Highlights ---
        // Sort the Named Entity documents by their beginning index.
        namedEntities.sort(Comparator.comparingInt(doc -> doc.getInteger("begin")));
        StringBuilder entityBuilder = new StringBuilder();
        int currentEntIndex = 0;
        for (Document entDoc : namedEntities) {
            int begin = entDoc.getInteger("begin");
            int end = entDoc.getInteger("end");
            String entityType = entDoc.getString("namedEntityValue");
            String color = getColorForEntity(entityType);

            // Append text before the entity highlight.
            if (begin > currentEntIndex) {
                entityBuilder.append(escapeHtml(text.substring(currentEntIndex, begin)));
            }
            // Wrap the entity segment in a span with the corresponding color.
            String segment = escapeHtml(text.substring(begin, end));
            entityBuilder.append("<span style=\"color:" + color + "\">" + segment + "</span>");
            currentEntIndex = end;

            // Add an entry to the Named Entity legend if not already present.
            addLegendItem(result.namedEntitiesLegend, entityType, color);
        }
        // Append any remaining text after the last entity highlight.
        if (currentEntIndex < text.length()) {
            entityBuilder.append(escapeHtml(text.substring(currentEntIndex)));
        }
        result.namedEntitiesText = entityBuilder.toString();

        return result;
    }

    /**
     * Returns a color code (as a hex string) for a given POS tag (coarse value).
     *
     * @param coarseValue The POS tag value.
     * @return A hex color string.
     */
    private String getColorForPOS(String coarseValue) {
        if (coarseValue == null) {
            return "#000000"; // Default to black if the POS tag is not available.
        }
        switch (coarseValue.toUpperCase()) {
            case "NOUN":
                return "#e6194b"; // Vivid red
            case "PUNCT":
                return "#9a6324"; // Deep brown
            case "DET":
                return "#46f0f0"; // Bright cyan
            case "ADV":
                return "#4363d8"; // Vivid blue
            case "ADJ":
                return "#ffe119"; // Vivid yellow
            case "CCONJ":
                return "#911eb4"; // Deep purple
            case "PRON":
                return "#f032e6"; // Vivid magenta
            case "AUX":
                return "#bcf60c"; // Bright lime
            case "ADP":
                return "#008080"; // Teal
            case "VERB":
                return "#3cb44b"; // Vivid green
            case "PROPN":
                return "#fabebe"; // Soft pink
            case "PART":
                return "#e6beff"; // Light lavender
            case "SCONJ":
                return "#ff7f50"; // Coral
            case "NUM":
                return "#800000"; // Maroon
            case "X":
                return "#800150"; // Custom fallback color
            default:
                return "#000000"; // Fallback to black
        }
    }

    /**
     * Returns a color code (as a hex string) for a given Named Entity type.
     *
     * @param entityType The Named Entity type.
     * @return A hex color string.
     */
    private String getColorForEntity(String entityType) {
        if (entityType == null) {
            return "#000000"; // Default to black if entity type is missing.
        }
        switch (entityType.toUpperCase()) {
            case "ORG":
                return "#FF5733"; // Bright red-orange
            case "MISC":
                return "#33FF57"; // Bright green
            case "LOC":
                return "#3357FF"; // Bright blue
            case "PER":
                return "#FF33A1"; // Bright pink
            default:
                return "#000000"; // Fallback to black
        }
    }

    /**
     * Adds an item to the legend list if an item with the same type is not already present.
     *
     * @param legend The list of legend items.
     * @param type The type of POS or Named Entity.
     * @param color The associated color for the type.
     */
    private void addLegendItem(List<Map<String, String>> legend, String type, String color) {
        for (Map<String, String> item : legend) {
            if (item.get("type").equals(type)) {
                return; // Already exists; do not add duplicate
            }
        }
        Map<String, String> newItem = new HashMap<>();
        newItem.put("type", type);
        newItem.put("color", color);
        legend.add(newItem);
    }

    /**
     * Escapes special HTML characters in the provided string to prevent HTML injection.
     * This is a simple escape function; for production code consider using a robust library.
     *
     * @param s The string to escape.
     * @return The escaped string.
     */
    private String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
