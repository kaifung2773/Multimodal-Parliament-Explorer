package de.Gruppe_8_4.Multimodal_Explorer.extra;

import freemarker.template.Configuration;
import freemarker.template.TemplateExceptionHandler;
import java.io.File;
import java.io.IOException;

/**
 * Diese Klasse legt die Konfigurationseinstellungen betreffend des FreeMarker Templates fest.
 * Die Templates sollen aus dem Verzeichnis templates geladen werden und UTF-8 als Zeichencodierung benutzen.
 * Fehler bei der Verarbeitung der Templates sollen als Ausnahme behandelt werden.
 * @author Ekin Ala
 */
public class FreemarkerConfig {
    private static Configuration cfg;

    public static Configuration getConfiguration() throws IOException{
        if (cfg == null){
            cfg = new Configuration(Configuration.VERSION_2_3_32);
            // Den ClassLoader verwenden, um Templates zu finden
            cfg.setClassLoaderForTemplateLoading(
                    FreemarkerConfig.class.getClassLoader(), "templates"
            );
            cfg.setDefaultEncoding("UTF-8");
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        }
        return cfg;
    }
}
