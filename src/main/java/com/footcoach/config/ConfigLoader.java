package com.footcoach.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Classe responsable de charger les paramètres de configuration
 * depuis le fichier application.properties
 * 
 * Pattern utilisé : Simple Utility Class
 * Responsabilité unique : Lire les propriétés depuis le fichier de
 * configuration
 */
public class ConfigLoader {

    private static final Logger LOGGER = Logger.getLogger(ConfigLoader.class.getName());
    private static Properties properties;
    private static final String CONFIG_FILE = "config.properties";

    static {
        loadProperties();
    }

    /**
     * Charge les propriétés depuis le fichier application.properties
     */
    private static void loadProperties() {
        properties = new Properties();
        try (InputStream input = ConfigLoader.class.getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                LOGGER.warning("Fichier de configuration '" + CONFIG_FILE + "' non trouvé. " +
                        "Utilisation des valeurs par défaut.");
                loadDefaultProperties();
                return;
            }

            properties.load(input);
            LOGGER.info("✓ Configuration chargée depuis " + CONFIG_FILE);

        } catch (IOException e) {
            LOGGER.severe("Erreur lors du chargement de la configuration: " + e.getMessage());
            loadDefaultProperties();
        }
    }

    /**
     * Charge les propriétés par défaut (XAMPP MySQL)
     */
    private static void loadDefaultProperties() {
        properties = new Properties();

        // Configuration MySQL XAMPP par défaut
        properties.setProperty("db.url", "jdbc:mysql://localhost:3306/foot");
        properties.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");
        properties.setProperty("db.user", "root");
        properties.setProperty("db.password", "");
        properties.setProperty("db.charset", "utf8mb4");
        properties.setProperty("db.timezone", "UTC");

        // Configuration du pool de connexions
        properties.setProperty("db.pool.size", "20");
        properties.setProperty("db.pool.max.idle.time", "300000"); // 5 minutes
        properties.setProperty("db.pool.connection.timeout", "30000"); // 30 secondes

        LOGGER.info("✓ Propriétés par défaut (XAMPP MySQL) chargées");
    }

    // ========== MÉTHODES D'ACCÈS ==========

    /**
     * Récupère la valeur d'une propriété
     */
    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * Récupère la valeur d'une propriété avec une valeur par défaut
     */
    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Récupère une propriété entière
     */
    public static int getIntProperty(String key, int defaultValue) {
        try {
            return Integer.parseInt(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            LOGGER.warning("Propriété invalide: " + key);
            return defaultValue;
        }
    }

    /**
     * Récupère une propriété booléenne
     */
    public static boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = properties.getProperty(key, String.valueOf(defaultValue));
        return Boolean.parseBoolean(value);
    }

    // ========== DATABASE CONFIGURATION ==========

    public static String getDatabaseUrl() {
        return getProperty("db.url", "jdbc:mysql://localhost:3306/foot");
    }

    public static String getDatabaseDriver() {
        return getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
    }

    public static String getDatabaseUser() {
        return getProperty("db.user", "root");
    }

    public static String getDatabasePassword() {
        return getProperty("db.password", "");
    }

    public static String getDatabaseCharset() {
        return getProperty("db.charset", "utf8mb4");
    }

    public static String getDatabaseTimezone() {
        return getProperty("db.timezone", "UTC");
    }

    // ========== CONNECTION POOL CONFIGURATION ==========

    public static int getPoolSize() {
        return getIntProperty("db.pool.size", 20);
    }

    public static long getMaxIdleTime() {
        return getIntProperty("db.pool.max.idle.time", 300000);
    }

    public static long getConnectionTimeout() {
        return getIntProperty("db.pool.connection.timeout", 30000);
    }
}
