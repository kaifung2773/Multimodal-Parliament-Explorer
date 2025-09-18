# Multimodal Parliament Explorer 8_4
## Einleitung
  
Der Multimodal Parliament Explorer ist ein Projekt, das im Rahmen des Programmierpraktikums WiSe 2024/2025 entwickelt wurde. Ziel des Projekts ist es, Parlamentsdebatten des Deutschen Bundestages automatisch herunterzuladen, aufzubereiten und mittels moderner NLP-Verfahren (Natural Language Processing) zu analysieren. Neben der Verarbeitung von Texten werden auch Video- und Bilddaten integriert, sodass ein mehrdimensionaler Zugang zu den Parlamentsdaten geschaffen wird. Die Ergebnisse werden in einer MongoDB-Datenbank gespeichert und über eine RESTful-Schnittstelle dem Frontend zur Visualisierung und Abfrage bereitgestellt.  
## Projektziele
  
Das Projekt verfolgt mehrere zentrale Ziele:  
**Automatisches Downloaden und Einlesen**

Parlamentsprotokolle (XML) und zugehörige Videobeiträge werden automatisch von den offiziellen Bundestagsseiten heruntergeladen.  
**Datenbankgestützte Speicherung**
  
Die abgefragten und aufbereiteten Parlamentsreden werden in einer MongoDB-Datenbank gespeichert. Große Binärdateien wie Videos werden über GridFS integriert.  
**NLP-Analyse**
  
Durch moderne NLP-Verfahren werden Texte und transkribierte Videodaten analysiert. Dabei kommen Tools wie spaCy, GerVaderSentiment und WhisperX zum Einsatz, um u. a. Tokens, Sätze, POS-Tags, Abhängigkeiten, Named Entities und Sentiments zu extrahieren.  
**RESTful Webservice**
  
Das Backend stellt über eine RESTful-Schnittstelle (implementiert mit Javalin) alle Daten und Analyseergebnisse bereit. Die REST-API wird zusätzlich mit Swagger.io dokumentiert.  
**Exportfunktionen und Visualisierung**
  
Es werden Funktionen zum Export der Reden in verschiedene Formate (z. B. PDF mittels LaTeX, XMI) sowie zur interaktiven Visualisierung (unter Einsatz von d3.js, jQuery und FreeMarker) implementiert.  
## Systemarchitektur und Module
  
Das System ist modular aufgebaut, um eine klare Trennung der Verantwortlichkeiten zu gewährleisten. Im Folgenden die Hauptmodule und die zugehörigen Klassen:  
### 1. Datenbank und Konfiguration
**MongoDB-Konfiguration und -Verwaltung:**
- `MongoDBConfig.java` – Stellt die Konfiguration der Datenbankverbindung bereit.
- `MongoDatabaseHandler.java` und `MongoDBHelper.java` – Verantwortlich für CRUD-Operationen, Aggregationen und den Zugriff auf GridFS für Videodaten.
**Datenmodellierung:**
- `Speaker.java`, `SpeakerImage.java`, `Membership.java` – Modellierung der Redner, ihrer Bilder und Mitgliedschaften.
- `Speech.java` und `SpeechContent.java` – Repräsentation der Parlamentsreden und deren Inhalte.
- `SpeechParser.java` – Verarbeitung und Extraktion der relevanten Informationen aus den Protokollen.
### 2. Download, Einlesen und Ressourcenmanagement
**Datenbeschaffung:**
- `DataCollectHandler.java` – Automatisches Herunterladen von Parlamentsprotokollen und Abgeordnetenbildern.
- `VideoDownloader.java` – Download und Verarbeitung von Videobeiträgen.
- `LocalFileHandler.java` – Verwaltung lokaler Dateien und Ressourcen.
- `SideloadHandler.java` – Zusätzliche Ladevorgänge und Vorverarbeitung von externen Ressourcen.
### 3. NLP-Verarbeitung und Konvertierung
**NLP-Pipeline und Verarbeitung:**
-  `NlpHandler.java` und `NlpHelper.java` – Steuerung der NLP-Pipeline für die Analyse von Text- und Videodaten.
- `NLP_MongoDB.java` – Verwaltung der NLP-Ergebnisse in der Datenbank, inklusive Prüfung redundanter Datenverarbeitung.
- `SpeakerIdExtractor.java` – Spezifische Extraktion der Redner-IDs aus den Protokollen.
**Konvertierung und Export:**
- `ExportHandler.java` – Allgemeine Exportfunktionen, u. a. für den PDF-Export.
- `PDFHandler.java` – Erstellung von PDF-Dokumenten mittels LaTeX und TikZ.
- `XmiParser.java` – Export von Daten im XMI-Format.
- `CreateVideoCas.java` – Erzeugung spezieller JCas-Views für Videodaten.
### 4. REST-API und Frontend-Anbindung
**RESTful Webservice:**
- `RESTHandler.java` – Implementierung der REST-Schnittstelle, die den Zugriff auf die Parlamentsdaten ermöglicht.
- `JavalinConfig.java` – Konfiguration des Javalin-Servers, auf dem die API läuft.
- Die API-Dokumentation wird über Swagger.io bereitgestellt, sodass alle Endpunkte und deren Parameter übersichtlich dargestellt werden.
### 5. Hauptprogramm und Initialisierung
**Projektstart und Workflow:**
- `Main.java` – Einstiegspunkt des Projekts, der den gesamten Workflow initiiert, von der Datenbeschaffung über die NLP-Verarbeitung bis hin zur Bereitstellung der REST-API.
## Verwendete Technologien
**Programmiersprache:** Java (Version 17)
**Datenbank:** MongoDB (inklusive GridFS für große Binärdateien)
**RESTful Webservice:** Implementierung mittels Javalin
**NLP und UIMA:** Verarbeitung und Analyse von Text- und Videodaten mit UIMA-Pipelines, spaCy, ParlBERT-v2 und GerVaderSentiment
**Video-Transkription:** WhisperX
**Frontend-Technologien:** FreeMarker, d3.js, jQuery, Font Awesome
**Hilfsbibliotheken:** Apache Commons, Jsoup
**Build-Management:** Maven
## Funktionsweise des Systems
**Automatischer Daten-Download und Import:**
  
Beim Systemstart lädt der `DataCollectHandler` Parlamentsprotokolle und Abgeordnetenbilder herunter. Dabei wird mittels Timer- oder Thread-Mechanismen regelmäßig geprüft, ob neue Daten verfügbar sind. Die heruntergeladenen XML-Daten werden geparst (z. B. durch `SpeechParser.java`), und nur neue Protokolle werden in die MongoDB importiert.  

**Videobearbeitung und Transkription:**
  
Videodateien werden vom `VideoDownloader` heruntergeladen und in Base64-kodierte Strings umgewandelt. Mithilfe von `CreateVideoCas.java` und `NLP.java` werden diese Videoinhalte transkribiert (via WhisperX) und weiter mit spaCy annotiert. **Hinweis:** Die Videoanalyse wurde speziell für Videos aus der Sitzung 196, Tagesordnungspunkt 5 (Antrag der Abgeordneten Dr. Malte Kaufmann, Leif-Erik Holm, Enrico Komning, weiterer Abgeordneter und der Fraktion der AfD: Den Rohstoffmangel in Deutschland beheben und die Versorgung der Industrie mit kritischen Rohstoffen sicherstellen), durchgeführt.

**NLP-Analyse:**
  
Über die NLP-Pipeline werden sowohl Text- als auch Videodaten analysiert. Die Ergebnisse (Token, Sätze, POS-Tags, Named Entities, Sentiments etc.) werden durch Klassen wie `Converter.java` in BSON-Dokumente umgewandelt und in der Datenbank gespeichert. Mit `NLP_MongoDB.java` wird sichergestellt, dass keine redundante Analyse erfolgt.  
**RESTful API und Frontend:**
  
Der `RESTHandler` stellt alle Daten über HTTP-Endpunkte bereit. Mithilfe von Javalin (`JavalinConfig.java`) läuft der Server, und die API-Dokumentation wird über Swagger.io gepflegt. Im Frontend werden die Daten dann mithilfe von d3.js, FreeMarker und weiteren JavaScript-Bibliotheken interaktiv visualisiert.  

**Export-Funktionalitäten:**
  
Mit den Export-Klassen (`ExportHandler.java`, `PDFHandler.java`, `XmiParser.java`) können die Parlamentsdebatten in verschiedene Formate exportiert werden – u. a. als PDF-Dokumente, die zusätzliche Visualisierungen und statistische Informationen enthalten.  
## Build- und Ausführungsanweisungen

**Build:**
  
Das Projekt wird mittels Maven gebaut. Stellen Sie sicher, dass alle Abhängigkeiten (wie MongoDB-Treiber, Javalin, UIMA, Jsoup, FreeMarker usw.) in der `pom.xml` korrekt definiert sind.  

**Konfiguration:**
	- Die Zugangsdaten für die MongoDB-Datenbank werden über Properties in der Datei `MongoDBConfig.java` geladen.
	- Externe Tools wie WhisperX müssen entsprechend installiert und konfiguriert sein.
	- Die API-Dokumentation via Swagger ist im lokalen Javalin-Server integriert und über den definierten Endpunkt abrufbar.

**Ausführung:**
  
Nach erfolgreichem Build kann das Projekt über den Einstiegspunkt `Main.java` gestartet werden. Der Start initiiert den automatisierten Download, die NLP-Verarbeitung und den RESTful Webservice.  
## REST-API und Swagger-Dokumentation
  
Die REST-Schnittstelle ist das Rückgrat der Anwendung und ermöglicht den Zugriff auf alle verarbeiteten Parlamentsdaten. Folgende Aspekte sind hierbei besonders zu beachten:  

**API-Endpunkte:**
  
Alle relevanten Endpunkte (z. B. zum Abrufen von Parlamentsreden, Abgeordneteninformationen oder NLP-Ergebnissen) werden über den `RESTHandler` bereitgestellt.  

**Dokumentation:**
  
Die API-Dokumentation erfolgt mithilfe von Swagger.io. Nach dem Start des Servers ist die Swagger-Oberfläche unter einem definierten lokalen Endpunkt (z. B. `/swagger`) erreichbar, sodass Entwickler und externe Clients die Endpunkte und Parameter einsehen und testen können.  
## Test- und Laufumgebung
Das System wurde in einer lokalen Entwicklungsumgebung getestet.
Für den produktiven Einsatz sollten zusätzliche Testfälle und Integrationstests implementiert werden.
Die Nutzung von Docker-Containern für die NLP-Pipeline oder den MongoDB-Server ist denkbar und kann bei Bedarf als zukünftige Erweiterung integriert werden.
## Zusammenfassung und Ausblick
  
  Der Multimodal Parliament Explorer vereint den automatisierten Download, die datenbankgestützte Verwaltung und die umfassende NLP-Analyse von Parlamentsdebatten mit einer benutzerfreundlichen RESTful-Schnittstelle. Die modulare Architektur ermöglicht nicht nur eine klare Trennung der einzelnen Verantwortungsbereiche, sondern bildet auch die Grundlage für zukünftige Erweiterungen, wie beispielsweise:  
- Optimierung und Erweiterung der NLP-Pipelines
- Integration zusätzlicher Visualisierungskomponenten im Frontend
- Implementierung weiterer Exportformate und interaktiver Analysewerkzeuge
- Nutzung von Docker für den produktiven Betrieb und zur Skalierung

## Anmerkungen:

- Um XMI-Dateien mit CAS-Analysen zu parsen und in die Datenbank hochzuladen, müssen diese Dateien zuerst heruntergeladen und in den Ordner „resources/speechesCAS/20“ verschoben werden.
- Die Anzahl der Reden in der 'speech'-Collection und die Anzahl der Analysen in der 'textAnalysis'-Collection stimmen nicht überein, weil nicht alle Reden aus der 20. Wahlperiode des Bundestags gezogen wurden. Der Grund dafür sind unvollständige Informationen in den XML-Dateien.
## Literatur
- Abrami, Giuseppe und Alexander Mehler (Aug. 2024). „Efficient, uniform and scalable parallel NLP pre-processing with DUUI: Perspectives and Best Practice for the Digital Humanities“. In: Digital Humanities Conference 2024 – Book of Abstracts. Zenodo, doi: [10.5281/zenodo.13761079](https://doi.org/10.5281/zenodo.13761079).
- Leonhardt, Alexander u.a. (2023). „Unlocking the Heterogeneous Landscape of Big Data NLP with DUUI“. In: Findings of the Association for Computational Linguistics: EMNLP 2023. Association for Computational Linguistics, [aclanthology.org/2023.findings-emnlp.29](https://aclanthology.org/2023.findings-emnlp.29).