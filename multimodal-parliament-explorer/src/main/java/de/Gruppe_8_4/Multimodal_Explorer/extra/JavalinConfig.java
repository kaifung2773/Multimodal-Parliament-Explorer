package de.Gruppe_8_4.Multimodal_Explorer.extra;

import java.io.InputStream;
import java.util.Properties;

/**
 * Extra Klasse die von Properties erbt, um später im RESTHandler für Javalin Initialisierung genutzt zu werden.
 * Der Port wird aus der Datei config.properties aus dem Ressourcenordner geladen.
 * @author Ekin Ala
 */
public class JavalinConfig extends Properties {

    public JavalinConfig(){
        loadConfig();
    }

    private void loadConfig(){
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                load(input);
            } else {
                setProperty("server.port", "7070");
            }
        } catch (Exception e) {
            e.printStackTrace();
            setProperty("server.port", "7070");
        }
    }
}
