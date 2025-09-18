package de.Gruppe_8_4.Multimodal_Explorer.extra;

import java.util.Properties;

public class MongoDBConfig {
    private String remote_host;
    private String remote_user;
    private String remote_password;
    private int remote_port;
    private String remote_database;

    /**
     * Constructor MongoDBConfig
     *
     * @param props Properties
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public MongoDBConfig(Properties props) {
        this.remote_host = props.getProperty("remote_host");
        this.remote_user = props.getProperty("remote_user");
        this.remote_password = props.getProperty("remote_password");
        this.remote_port = Integer.parseInt(props.getProperty("remote_port"));
        this.remote_database = props.getProperty("remote_database");
    }
    /**
     * Get Remote Host
     *
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public String getRemoteHost() {
        return this.remote_host;
    }
    /**
     * Get Remote User
     *
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public String getRemoteUser() {
        return this.remote_user;
    }
    /**
     * Get Remote Password
     *
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public String getRemotePassword() {
        return this.remote_password;
    }
    /**
     * Get Remote Port
     *
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public int getRemotePort() {
        return this.remote_port;
    }
    /**
     * Get Remote Database
     *
     * @author Nick Brandelski
     * @lastModified 28-02-2025
     */
    public String getRemoteDatabase() {
        return this.remote_database;
    }
}
