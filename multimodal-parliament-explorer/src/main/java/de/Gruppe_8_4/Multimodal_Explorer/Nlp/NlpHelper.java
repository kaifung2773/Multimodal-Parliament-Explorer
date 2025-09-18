package de.Gruppe_8_4.Multimodal_Explorer.Nlp;

import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speech;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.SpeechContent;
import de.Gruppe_8_4.Multimodal_Explorer.org.texttechnologylab.annotation.type.Agenda;
import de.Gruppe_8_4.Multimodal_Explorer.org.texttechnologylab.annotation.type.PlenarySpeech;
import de.Gruppe_8_4.Multimodal_Explorer.org.texttechnologylab.annotation.type.Protocol;
import de.Gruppe_8_4.Multimodal_Explorer.org.texttechnologylab.annotation.type.TextContent;
import de.tudarmstadt.ukp.dkpro.core.api.lexmorph.type.pos.POS;
import de.tudarmstadt.ukp.dkpro.core.api.metadata.type.DocumentMetaData;
import de.tudarmstadt.ukp.dkpro.core.api.ner.type.NamedEntity;
import de.tudarmstadt.ukp.dkpro.core.api.segmentation.type.Lemma;
import de.tudarmstadt.ukp.dkpro.core.api.segmentation.type.Sentence;
import de.tudarmstadt.ukp.dkpro.core.api.segmentation.type.Token;
import de.tudarmstadt.ukp.dkpro.core.api.syntax.type.constituent.S;
import de.tudarmstadt.ukp.dkpro.core.api.syntax.type.dependency.Dependency;
import org.apache.commons.io.FileUtils;
import org.apache.uima.cas.CASException;
import org.apache.uima.cas.impl.XmiCasDeserializer;
import org.apache.uima.cas.impl.XmiCasSerializer;
import org.apache.uima.fit.factory.JCasFactory;
import org.apache.uima.fit.util.JCasUtil;
import org.apache.uima.jcas.JCas;
import org.apache.uima.jcas.cas.FSArray;
import org.bson.Document;
import org.hucompute.textimager.uima.type.VaderSentiment;
import org.hucompute.textimager.uima.type.category.CategoryCoveredTagged;
import org.texttechnologylab.annotation.type.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;

/**
 * Helper class to convert video and speech files into UIMA CAS objects and create MongoDB documents.
 *
 * @author Chingis Shamuratov
 * @author Leo Steiner
 */
public class NlpHelper {

    /**
     * Converts a video file to a JCas.
     * Reads the file, encodes it in Base64, and stores it in the "videoView".
     *
     * @param fFile the video file to convert
     * @return a JCas containing the video data
     * @throws Exception if there is a problem reading or processing the file
     * @author Chingis Shamuratovw
     * @author Leo Steiner
     */
    public static JCas videoToJCas(File fFile) throws Exception {
        byte[] bFile = FileUtils.readFileToByteArray(fFile);
        String encodedString = Base64.getEncoder().encodeToString(bFile);
        String pMimeType = Files.probeContentType(fFile.toPath());


        // Create a CAS and add a view for the video.
        JCas jCas = JCasFactory.createText("");
        JCas videoCas = jCas.createView("videoView");
        jCas.createView("transcriptView");
        videoCas.setSofaDataString(encodedString, pMimeType);
        videoCas.setDocumentLanguage("de");

        // Add metadata using a speaker ID extracted from the file name.
        DocumentMetaData metaData = new DocumentMetaData(jCas);
        metaData.setDocumentId(SpeakerIdExtractor.getSpeakerId(fFile.getName()));
        metaData.addToIndexes();

        return jCas;
    }

    /**
     * Converts a Speech object to a JCas.
     * Sets the speech text, metadata, and adds annotations (protocol, agenda, plenary speech,
     * and text contents).
     *
     * @param speech the Speech object
     * @return a JCas containing the speech data and its annotations
     * @author Chingis Shamuratov
     */
    public static JCas toCAS(Speech speech) {
        try {
            JCas jCas = JCasFactory.createJCas();
            jCas.setSofaDataString(speech.getFullText(), "text/plain");
            jCas.setDocumentLanguage("de");

            // Add basic metadata.
            DocumentMetaData metadata = new DocumentMetaData(jCas);
            metadata.setDocumentId(speech.getID());
            metadata.setDocumentTitle("Rede: " + speech.getID());
            metadata.addToIndexes();

            // Create and add a PlenarySpeech annotation.
            PlenarySpeech plenarySpeech = getPlenarySpeech(speech, jCas);
            plenarySpeech.addToIndexes();

            return jCas;
        } catch (Exception e) {
            throw new RuntimeException("Error during the CAS conversion: " + e.getMessage());
        }
    }

    /**
     * Creates a PlenarySpeech annotation from a Speech object.
     * Builds Protocol and Agenda annotations and sets the text content.
     *
     * @param speech the Speech object
     * @param jCas the CAS to add annotations to
     * @return the PlenarySpeech annotation
     * @author Chingis Shamuratov
     */
    private static PlenarySpeech getPlenarySpeech(Speech speech, JCas jCas) {
        // Create and fill in the Protocol annotation.
        Protocol protocol = new Protocol(jCas);
        protocol.setDate(speech.getDate().getTime());
        protocol.setStartTime(speech.getStartTime().getTime());
        protocol.setEndTime(speech.getEndTime().getTime());
        protocol.setIndex(speech.getProtocolIndex());
        protocol.setTitel(speech.getTitle());
        protocol.setPlace(speech.getPlace());
        protocol.setWp(speech.getWP());

        // Create and fill in the Agenda annotation.
        Agenda agenda = new Agenda(jCas);
        agenda.setIndex(speech.getAgendaIndex());
        agenda.setId(speech.getAgendaID());
        agenda.setTitle(speech.getAgendaTitle());

        // Create the PlenarySpeech annotation and link protocol and agenda.
        PlenarySpeech plenarySpeech = new PlenarySpeech(jCas);
        plenarySpeech.setDocumentId(speech.getID());
        plenarySpeech.setText(speech.getFullText());
        plenarySpeech.setSpeakerId(speech.getSpeaker());
        plenarySpeech.setProtocol(protocol);
        plenarySpeech.setAgenda(agenda);

        // Create and set the array of text content annotations.
        FSArray textContentArray = getFsArray(speech, jCas);
        plenarySpeech.setTextContents(textContentArray);

        return plenarySpeech;
    }

    /**
     * Converts SpeechContent entries to TextContent annotations stored in an FSArray.
     *
     * @param speech the Speech object with content
     * @param jCas the CAS to add annotations to
     * @return an FSArray of TextContent annotations
     * @author Chingis Shamuratov
     */
    private static FSArray getFsArray(Speech speech, JCas jCas) {
        ArrayList<SpeechContent> textContentSpeech = speech.getContent();
        FSArray textContentArray = new FSArray(jCas, textContentSpeech.size());

        for (int i = 0; i < textContentSpeech.size(); i++) {
            SpeechContent currentElement = textContentSpeech.get(i);
            TextContent textContent = new TextContent(jCas);
            textContent.setTextContentId(currentElement.getID());
            textContent.setTextContentSpeakerId(currentElement.getSpeaker());
            textContent.setTextContentText(currentElement.getText());
            textContent.setTextContentType(currentElement.getType());
            textContent.addToIndexes();
            textContentArray.set(i, textContent);
        }
        return textContentArray;
    }

    /**
     * Serializes all annotations in the CAS into an XMI string.
     *
     * @param jCas the CAS to serialize
     * @return the XMI string in UTF-8 encoding
     * @author Chingis Shamuratov
     */
    public static String serializeAnnotations(JCas jCas) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            XmiCasSerializer.serialize(jCas.getCas(), baos);
            return baos.toString(StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            throw new RuntimeException("Error during the CAS serialization: " + e.getMessage());
        }
    }

    /**
     * Deserializes an XMI string (Base64 encoded) into a CAS.
     *
     * @param base64Cas the Base64-encoded XMI string
     * @return a JCas with the deserialized annotations
     * @author Chingis Shamuratov
     */
    public static JCas deserializeAnnotations(String base64Cas) {
        try {
            JCas jCas = JCasFactory.createJCas();
            ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64.getDecoder().decode(base64Cas));
            XmiCasDeserializer.deserialize(inputStream, jCas.getCas());
            return jCas;
        } catch (Exception e) {
            throw new RuntimeException("Error during CAS deserialization: " + e.getMessage());
        }
    }

    /**
     * Converts selected NLP annotations from the CAS into a MongoDB Document.
     *
     * @param transkriptViewDocument the Document to fill with annotations
     * @param jCas the CAS with the annotations
     * @return the updated Document
     * @throws CASException if extraction fails
     * @author Chingis Shamuratov
     */
    public static Document analysisToDocument(Document transkriptViewDocument, JCas jCas) throws CASException {
        // Build a document for the CAS's sofa (subject of analysis).
        Document sofa = new Document();
        sofa.put("sofaID", jCas.getSofa().getSofaID());
        sofa.put("mimeType", jCas.getSofa().getMimeType());
        sofa.put("sofaString", jCas.getSofa().getSofaString());

        // Get tokens, sentences, POS tags, dependencies, named entities, lemmas, topics, and sentiments.
        List<Document> tokens = new ArrayList<>();
        for (Token token : JCasUtil.select(jCas, Token.class)) {
            Document tokenDoc = new Document()
                    .append("begin", token.getBegin())
                    .append("end", token.getEnd())
                    .append("value", token.getCoveredText());
            tokens.add(tokenDoc);
        }

        List<Document> sentences = new ArrayList<>();
        for (Sentence sentence : JCasUtil.select(jCas, Sentence.class)) {
            Document sentenceDoc = new Document()
                    .append("begin", sentence.getBegin())
                    .append("end", sentence.getEnd());
            sentences.add(sentenceDoc);
        }

        List<Document> poses = new ArrayList<>();
        for (POS pos : JCasUtil.select(jCas, POS.class)) {
            Document posDoc = new Document()
                    .append("begin", pos.getBegin())
                    .append("end", pos.getEnd())
                    .append("posValue", pos.getPosValue())
                    .append("coarseValue", pos.getCoarseValue());
            poses.add(posDoc);
        }

        List<Document> dependencies = new ArrayList<>();
        for (Dependency dependency : JCasUtil.select(jCas, Dependency.class)) {
            Document dependencyDoc = new Document()
                    .append("begin", dependency.getBegin())
                    .append("end", dependency.getEnd())
                    .append("dependencyType", dependency.getDependencyType());
            dependencies.add(dependencyDoc);
        }

        List<Document> namedEntities = new ArrayList<>();
        for (NamedEntity namedEntity : JCasUtil.select(jCas, NamedEntity.class)) {
            Document namedEntityDoc = new Document()
                    .append("begin", namedEntity.getBegin())
                    .append("end", namedEntity.getEnd())
                    .append("namedEntityValue", namedEntity.getValue());
            namedEntities.add(namedEntityDoc);
        }

        List<Document> lemmas = new ArrayList<>();
        for (Lemma lemma : JCasUtil.select(jCas, Lemma.class)) {
            Document lemmaDoc = new Document()
                    .append("begin", lemma.getBegin())
                    .append("end", lemma.getEnd())
                    .append("value", lemma.getCoveredText());
            lemmas.add(lemmaDoc);
        }

        List<Document> topics = new ArrayList<>();
        for (CategoryCoveredTagged categoryCoveredTagged : JCasUtil.select(jCas, CategoryCoveredTagged.class)) {
            Document topicDoc = new Document()
                    .append("begin", categoryCoveredTagged.getBegin())
                    .append("end", categoryCoveredTagged.getEnd())
                    .append("value", categoryCoveredTagged.getValue())
                    .append("score", categoryCoveredTagged.getScore());
            topics.add(topicDoc);
        }

        List<Document> sentiments = new ArrayList<>();
        for (VaderSentiment sentiment : JCasUtil.select(jCas, VaderSentiment.class)) {
            Document sentimentDoc = new Document()
                    .append("begin", sentiment.getBegin())
                    .append("end", sentiment.getEnd())
                    .append("sentiment", sentiment.getSentiment())
                    .append("subjectivity", sentiment.getSubjectivity())
                    .append("pos", sentiment.getPos())
                    .append("neu", sentiment.getNeu())
                    .append("neg", sentiment.getNeg());
            sentiments.add(sentimentDoc);
        }

        // Add all extracted annotations to the document.
        transkriptViewDocument.append("sentences", sentences);
        transkriptViewDocument.append("tokens", tokens);
        transkriptViewDocument.append("lemmas", lemmas);
        transkriptViewDocument.append("poses", poses);
        transkriptViewDocument.append("dependencies", dependencies);
        transkriptViewDocument.append("namedEntities", namedEntities);
        transkriptViewDocument.append("vaderSentiment", sentiments);
        transkriptViewDocument.append("topics", topics);
        transkriptViewDocument.append("sofa", sofa);

        return transkriptViewDocument;
    }

    /**
     * Extracts AudioToken annotations from the transcript view and adds them to the MongoDB Document.
     *
     * @param transkriptViewDocument the document to update
     * @param jCas the CAS with AudioToken annotations
     * @throws CASException if extraction fails
     * @author Chingis Shamuratov
     */
    public static void transcriptToDocument(Document transkriptViewDocument, JCas jCas) throws CASException {
        List<Document> audioTokens = new ArrayList<>();
        for (AudioToken audioToken : JCasUtil.select(jCas, AudioToken.class)) {
            Document audioTokenDoc = new Document()
                    .append("begin", audioToken.getBegin())
                    .append("end", audioToken.getEnd())
                    .append("startTime", audioToken.getStart())
                    .append("endTime", audioToken.getEnd())
                    .append("value", audioToken.getValue());
            audioTokens.add(audioTokenDoc);
        }
        transkriptViewDocument.append("audioTokens", audioTokens);
    }

    /**
     * Returns the speech ID from the list of Speech objects by checking hardcoded criteria.
     *
     * @param speechList the list of Speech objects
     * @param speakerID the speaker ID to match
     * @return the speech ID if a match is found; otherwise, null
     * @author Chingis Shamuratov
     */
    public static String getSpeechIdFromVideo(HashMap<String,Speech> speechList, String speakerID) {
        String tagesordnungspunkt = "Tagesordnungspunkt 5";
        Integer sitzung = 196;
        for (String key : speechList.keySet()) {
            Speech speech = speechList.get(key);
            if (tagesordnungspunkt.equals(speech.getAgendaIndex())
                    && sitzung.equals(speech.getProtocolIndex())
                    && speakerID.equals(speech.getSpeaker())) {
                return speech.getID();
            }
        }
        return null;
    }
}
