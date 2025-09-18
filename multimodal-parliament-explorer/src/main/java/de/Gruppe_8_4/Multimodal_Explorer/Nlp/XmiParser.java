package de.Gruppe_8_4.Multimodal_Explorer.Nlp;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.zip.GZIPInputStream;

import de.Gruppe_8_4.Multimodal_Explorer.Handlers.MongoDatabaseHandler;
import de.tudarmstadt.ukp.dkpro.core.api.metadata.type.DocumentMetaData;
import org.apache.uima.cas.CAS;
import org.apache.uima.cas.CASException;
import org.apache.uima.cas.impl.XmiCasDeserializer;
import org.apache.uima.fit.factory.JCasFactory;
import org.apache.uima.fit.util.JCasUtil;
import org.apache.uima.jcas.JCas;
import org.apache.uima.resource.ResourceInitializationException;
import org.bson.Document;
import org.xml.sax.SAXException;

import static de.Gruppe_8_4.Multimodal_Explorer.Nlp.NlpHelper.analysisToDocument;

/**
 * A simple class to read XMI files, convert them to CAS objects, and save the results in MongoDB.
 * <p>
 * It looks in the "/speechesCAS/20" resource folder for files ending with ".xmi.gz",
 * processes them in parallel, and uploads each file's annotations.
 * </p>
 *
 * @author Chingis Shamuratov
 */
public class XmiParser {

    /**
     * Reads all .xmi.gz files from the resource folder and saves their content to MongoDB.
     *
     * @param mongoDatabaseHandler the MongoDB handler used to save documents
     * @throws URISyntaxException              if the resource folder URI is invalid
     * @throws ResourceInitializationException if the CAS cannot be created
     * @throws CASException                    if an error occurs during CAS processing
     * @author Chingis Shamuratov
     */
    public static void parseXmiFilesAndSave(MongoDatabaseHandler mongoDatabaseHandler)
            throws URISyntaxException, ResourceInitializationException, CASException {

        // Find the folder with XMI files in the resources.
        URL folderURL = XmiParser.class.getResource("/speechesCAS/20");
        if (folderURL == null) {
            throw new RuntimeException("Resource folder '/speechesCAS/20' not found in classpath.");
        }

        // Convert URL to a File and list all .xmi.gz files.
        File folder = new File(folderURL.toURI());
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".xmi.gz"));
        if (files == null || files.length == 0) {
            System.out.println("No .xmi.gz files found in /speechesCAS.");
            return;
        }

        // Use an AtomicInteger to count files processed.
        AtomicInteger counter = new AtomicInteger(0);

        // Process each file in parallel.
        Arrays.stream(files).parallel().forEach(file -> {
            Document document = new Document();

            // Print the counter value for each file.
            System.out.println(counter.getAndIncrement());

            // Skip empty files.
            if (file.length() == 0) {
                System.err.println("Skipping empty file: " + file.getName());
                return;
            }
            try (InputStream fis = new FileInputStream(file);
                 InputStream gzis = new GZIPInputStream(fis)) {

                // Create a new CAS for this file.
                JCas jCas = JCasFactory.createJCas();
                CAS cas = jCas.getCas();

                // Deserialize the XMI content into the CAS.
                XmiCasDeserializer.deserialize(gzis, cas, true);

                // Get the document metadata from the CAS.
                DocumentMetaData metaData = JCasUtil.selectSingle(jCas, DocumentMetaData.class);
                String speechId = metaData.getDocumentId();
                document.append("_id", speechId);

                // Convert the CAS annotations to a MongoDB document.
                analysisToDocument(document, jCas);

                // Save the document to MongoDB.
                mongoDatabaseHandler.insertDocument("textAnalysis", document);

            } catch (IOException e) {
                System.err.println("I/O error processing file: " + file.getName());
                e.printStackTrace();
            } catch (SAXException e) {
                System.err.println("SAX error while deserializing file: " + file.getName());
                e.printStackTrace();
            } catch (Exception e) {
                System.err.println("Unexpected error processing file: " + file.getName());
                e.printStackTrace();
            }
        });

        System.out.println("XMI files uploaded to database");
    }
}
