package de.Gruppe_8_4.Multimodal_Explorer.Handlers;

import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speaker;
import de.Gruppe_8_4.Multimodal_Explorer.Classes.Speech;
import de.Gruppe_8_4.Multimodal_Explorer.Interfaces.Handler;
import org.w3c.dom.Element;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

import static java.util.Collections.sort;


public class PDFHandler {
    private MongoDatabaseHandler mongoDatabaseHandler;

    public PDFHandler(MongoDatabaseHandler mongoDatabaseHandler) {
        this.mongoDatabaseHandler = mongoDatabaseHandler;
    }

    /**
     * Export to PDF
     *
     * @param speeches Documents and Speakers
     *                 pos HashMap
     *                 topics HashMap
     *                 sentiment HashMap
     *                 namedEntities HashMap
     * @return String - fileName
     *
     * @author Nick Brandelski
     * @lastModified 22-03-2025
     */
    public String transposetoPDF(Map<Speech, Speaker> speeches, List<Map<String, Object>> topics, List<Map<String, Object>> sentiments, List<Map<String, Object>> pos, Map<String, Object> namedEntities){
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");

        // Datum und Zeitstempel für eindeutigen Dateinamen
        SimpleDateFormat filenameDateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String timestamp = filenameDateFormat.format(new Date());
        String pdfFilename = "speeches_" + timestamp + ".pdf";
        String texFilename = "speeches_" + timestamp + ".tex";

        StringBuilder tex = new StringBuilder();
        tex.append(texHeader());
        tex.append("\\newpage\n\n");
        tex.append("\\tableofcontents\n\n");
        tex.append("\\newpage\n\n");

        tex.append("\\section{Analyse}\n");

        StringBuilder topicssb = new StringBuilder();
        ArrayList<Map<String, Object>> sortedTopics = new ArrayList<>();
        int count = 0;
        for (Map<String, Object> key : topics) {
            sortedTopics.add(key);
        }

        sortedTopics.sort((o1, o2) -> {
            return Double.compare((double) o2.get("score"), (double) o1.get("score"));
        });
        for (Map<String, Object> key : sortedTopics) {
            topicssb.append( ",\n" +  (++count * 3.5 % 12 ) + "/" + ((sortedTopics.size()-count) % 6 ) + "/" + key.get("score") + "/" + key.get("id"));
        }

        tex.append("\\begin{tikzpicture}\n" +
                "    \\foreach \\x/\\y/\\s/\\name in {" +
                topicssb.toString() +
                "    } {\n" +
                "        \\node[draw, circle, minimum size=\\s cm, fill=blue!30, align=center] at (\\x,\\y) {\\name};\n" +
                "    }\n" +
                "\\end{tikzpicture}\n\n");

        StringBuilder posSB = new StringBuilder();
        StringBuilder pos2SB = new StringBuilder();
        posSB.append("{");
        pos2SB.append("{");
        for (Map<String, Object> key : pos) {
            posSB.append(key.get("category").toString() + ",");
            pos2SB.append("(" + key.get("category").toString() + "," + key.get("value").toString() + ") ");
        }
        posSB.append("}");
        pos2SB.append("}");

        tex.append(
                "\\resizebox{\\columnwidth}{!}{" +
                "\\begin{tikzpicture}\n" +
                "\\tikzstyle{every node}=[font=\\small]" +
                "\\begin{axis}[\n" +
                "    ybar,\n" +
                "    ymin=0,\n" +
                "    bar width=10pt,\n" +
                "    enlarge x limits=0.15,\n" +
                "    symbolic x coords="+ posSB  +",\n" +
                "    xtick=data,\n" +
                "    nodes near coords,\n" +
                "    ylabel={Wert}\n" +
                "]\n" +
                "\\addplot coordinates "+ pos2SB +";\n" +
                "\\end{axis}\n" +
                "\\end{tikzpicture}}\n\n");
        tex.append("\\newpage\n\n");

        StringBuilder sentimentSB = new StringBuilder();
        sentimentSB.append("Sentiments: ");
        for (Map<String, Object> key : sentiments) {
            sentimentSB.append(key.get("category").toString() + ", Wahrscheinlichkeit:" + key.get("value").toString() + "; ");
        }
        tex.append(sentimentSB.toString() + "\n\n");

        StringBuilder namedEntitiesSB = new StringBuilder();
        namedEntitiesSB.append("Named Entities: ");
        for (Map<String, Object> key : (ArrayList<Map<String, Object>>) namedEntities.get("children")) {
            namedEntitiesSB.append(key.get("name").toString() + ", Häufigkeit:" + key.get("value").toString() + "; ");
        }
        tex.append(namedEntitiesSB.toString() + "\n\n");
        tex.append("\\newpage\n\n");

        List<Map<String, String>> titleDates = getTitlesAndDates(speeches);
        for (Map<String, String> titleDate : titleDates) {
            tex.append("\\section{").append(titleDate.get("title") + " am " + titleDate.get("date")).append("}\n");
            Set<Speech> speechSet = speeches.keySet();
            for (Speech speech : speechSet) {
                if (speech.getAgendaTitle().equals(titleDate.get("title")) && sdf.format(speech.getDate()).equals(titleDate.get("date"))) {
                    // Redner
                    tex.append("Rede von \\textbf{").append(speeches.get(speech).getFirstName() + " " +
                            speeches.get(speech).getLastname() + ", " +
                            speeches.get(speech).getParty() + ", " +
                            speeches.get(speech).getGender()).append("}\n\n");
                    if (this.mongoDatabaseHandler.getDocument("images", speeches.get(speech).getID()) != null) {
                        String url = this.mongoDatabaseHandler.getDocument("images", speeches.get(speech).getID()).get("imageURL").toString();
                        String imageName = url.substring(url.lastIndexOf('/') + 1);
                        tex.append( "\\immediate\\write18{wget " + url + "}\n" +
                                "    \\includegraphics[width=0.25\\textwidth]{" + imageName + "}\n");
                    }
                    // Rede
                    tex.append(speech.toTex());

                    tex.append("\n\n\\vspace{10mm}\n\n");
                    tex.append("\\newpage\n\n");
                }
            }
        }

        tex.append(texFooter());

        try {
            Files.write(Path.of("./multimodal-parliament-explorer/temp/" + texFilename), tex.toString().getBytes());

            Process p = new ProcessBuilder("pdflatex", "--shell-escape", "--interaction=batchmode", texFilename)
                    .directory(new java.io.File("./multimodal-parliament-explorer/temp"))
                    .inheritIO()
                    .start();
            p.waitFor();

            Process p2 = new ProcessBuilder("pdflatex", "--shell-escape", "--interaction=batchmode", texFilename)
                    .directory(new java.io.File("./multimodal-parliament-explorer/temp"))
                    .inheritIO()
                    .start();
            p2.waitFor();

            // Schauen, ob die PDF-Datei erstellt wurde
            File pdfFile = new File("./multimodal-parliament-explorer/temp/" + pdfFilename);
            if (pdfFile.exists()) {
                System.out.println("PDF erfolgreich erstellt: " + pdfFile.getAbsolutePath());
                return pdfFilename;
            } else {
                System.out.println("PDF-Erstellung fehlgeschlagen. Prüfe " + texFilename + ".log");
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    /**
     * Get Header for Tex File
     *
     * @return String
     *
     * @author Nick Brandelski
     * @lastModified 22-03-2025
     */
    private String texHeader(){
        return "\\documentclass[a4paper,12pt]{article}\n"
                + "\\usepackage[utf8]{inputenc}\n"
                + "\\usepackage[T1]{fontenc}\n"
                + "\\usepackage{graphicx}\n"
                + "\\usepackage{tikz}\n"
                + "\\usepackage{hyperref}\n"
                + "\\usepackage{lmodern}\n"
                + "\\usepackage{wrapfig}\n"
                + "\\usepackage{soul}\n"
                + "\\usepackage{selinput}\n"
                + "\\usepackage{scalefnt}\n"
                + "\\usepackage{pgfplots}\n"
                + "\\usepackage{pgf-pie}\n"
                + "\\usetikzlibrary{backgrounds}\n"
                + "\\pgfplotsset{compat=1.18}\n"
                + "\\title{Reden Export aus dem Multimodal Parliament Explorer}\n"
                + "\\author{Gruppe-8-4}\n"
                + "\\date{\\today}\n"
                + "\\begin{document}\n"
                + "\\maketitle\n";
    }

    /**
     * Get Footer for Tex File
     *
     * @return String
     *
     * @author Nick Brandelski
     * @lastModified 22-03-2025
     */
    private String texFooter(){
        return "\\end{document}";
    }

    /**
     * Group Titles and Dates
     *
     * @param speeches
     * @return List<Map<String, String>> - titles and dates
     *
     * @author Nick Brandelski
     * @lastModified 22-03-2025
     */
    private List<Map<String, String>> getTitlesAndDates(Map<Speech, Speaker> speeches){
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
        List<Map<String, String>> titlesAndDates = new ArrayList<>();
        for (Map.Entry<Speech, Speaker> entry : speeches.entrySet()) {
            Speech speech = entry.getKey();
            Map<String, String> titleDateMap = Map.of("title", speech.getAgendaTitle(), "date", sdf.format(speech.getDate()));
            if (!titlesAndDates.contains(titleDateMap)) titlesAndDates.add(titleDateMap);
        }
        return titlesAndDates;
    }
}

