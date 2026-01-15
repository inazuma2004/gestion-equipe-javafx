package com.footcoach.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.logging.Logger;

/**
 * Pool de connexions thread-safe implémentant le pattern Singleton
 * 
 * Responsabilités:
 * - Gérer un pool de 20 connexions prêtes à l'emploi
 * - Fournir les connexions aux DAOs
 * - Recycler les connexions utilisées
 * - Fermer les connexions inutilisées après un certain délai
 * 
 * Pattern utilisé : Singleton + Object Pool Pattern
 */
public class ConnectionPoolManager {
    
    private static final Logger LOGGER = Logger.getLogger(ConnectionPoolManager.class.getName());
    private static ConnectionPoolManager instance;
    
    private final LinkedBlockingQueue<Connection> availableConnections;
    private final LinkedBlockingQueue<Connection> usedConnections;
    private final int poolSize;
    private volatile boolean isInitialized = false;
    
    // ========== CONSTRUCTEUR PRIVÉ ==========
    
    private ConnectionPoolManager() {
        this.poolSize = ConfigLoader.getPoolSize();
        this.availableConnections = new LinkedBlockingQueue<>(poolSize);
        this.usedConnections = new LinkedBlockingQueue<>(poolSize);
        initializePool();
    }
    
    // ========== SINGLETON PATTERN ==========
    
    /**
     * Récupère l'instance unique du gestionnaire de pool de connexions
     * Thread-safe grâce au synchronized
     */
    public static synchronized ConnectionPoolManager getInstance() {
        if (instance == null) {
            instance = new ConnectionPoolManager();
        }
        return instance;
    }
    
    // ========== INITIALISATION DU POOL ==========
    
    /**
     * Initialise le pool en créant les connexions disponibles
     */
    private synchronized void initializePool() {
        if (isInitialized) {
            return;
        }
        
        try {
            // Charger le driver JDBC
            Class.forName(ConfigLoader.getDatabaseDriver());
            LOGGER.info("✓ Driver JDBC chargé: " + ConfigLoader.getDatabaseDriver());
            
            // Créer les connexions du pool
            LOGGER.info("⏳ Initialisation du pool de " + poolSize + " connexions...");
            
            for (int i = 0; i < poolSize; i++) {
                Connection connection = createNewConnection();
                if (connection != null) {
                    availableConnections.offer(connection);
                }
            }
            
            isInitialized = true;
            LOGGER.info("✓ Pool de connexions initialisé avec succès (" + 
                       availableConnections.size() + " connexions disponibles)");
            
        } catch (ClassNotFoundException e) {
            LOGGER.severe("✗ Erreur: Driver JDBC non trouvé - " + e.getMessage());
            throw new RuntimeException("Driver JDBC non trouvé", e);
        }
    }
    
    /**
     * Crée une nouvelle connexion à la base de données
     */
    private Connection createNewConnection() {
        try {
            String url = ConfigLoader.getDatabaseUrl();
            String user = ConfigLoader.getDatabaseUser();
            String password = ConfigLoader.getDatabasePassword();
            
            // Ajouter les paramètres à l'URL si nécessaire
            String fullUrl = url;
            if (!url.contains("?")) {
                // Always include safe params and force Unicode handling
                fullUrl = url + "?useSSL=false&serverTimezone=" + ConfigLoader.getDatabaseTimezone() +
                         "&allowPublicKeyRetrieval=true&autoReconnect=true";

                // Force Unicode support and UTF-8 encoding to avoid charset truncation issues
                // Use explicit UTF-8 encoding; MySQL Connector/J handles utf8/utf8mb4 transparently
                fullUrl += "&useUnicode=true&characterEncoding=UTF-8";
            }
            
            Connection conn = DriverManager.getConnection(fullUrl, user, password);
            return conn;
            
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lors de la création d'une connexion: " + e.getMessage());
            return null;
        }
    }
    
    // ========== GESTION DU POOL ==========
    
    /**
     * Récupère une connexion du pool
     * Si aucune connexion n'est disponible, attend
     */
    public Connection getConnection() throws InterruptedException {
        if (!isInitialized) {
            throw new IllegalStateException("Le pool de connexions n'est pas initialisé");
        }
        
        // Essayer de récupérer une connexion disponible
        Connection connection = availableConnections.poll();
        
        if (connection == null) {
            // Si aucune connexion disponible, créer une nouvelle
            LOGGER.warning("⚠ Aucune connexion disponible, création d'une nouvelle...");
            connection = createNewConnection();
            
            if (connection == null) {
                // Si création échouée, attendre qu'une se libère
                LOGGER.warning("⚠ Attente d'une connexion libérée...");
                connection = availableConnections.take(); // Bloquant
            }
        }
        
        // Ajouter à la liste des connexions utilisées
        if (connection != null) {
            usedConnections.offer(connection);
        }
        
        return connection;
    }
    
    /**
     * Retourne une connexion au pool (pour réutilisation)
     */
    public void returnConnection(Connection connection) {
        if (connection != null) {
            // Retirer de la liste des connexions utilisées
            usedConnections.remove(connection);
            
            try {
                // Vérifier que la connexion est toujours valide
                if (!connection.isClosed()) {
                    // Réinitialiser l'autocommit si nécessaire
                    if (!connection.getAutoCommit()) {
                        connection.setAutoCommit(true);
                    }
                    // Ajouter back au pool disponible
                    availableConnections.offer(connection);
                } else {
                    LOGGER.warning("⚠ Connexion fermée, création d'une nouvelle");
                    Connection newConnection = createNewConnection();
                    if (newConnection != null) {
                        availableConnections.offer(newConnection);
                    }
                }
            } catch (SQLException e) {
                LOGGER.severe("✗ Erreur lors du retour de la connexion: " + e.getMessage());
                try {
                    connection.close();
                } catch (SQLException ex) {
                    LOGGER.severe("✗ Erreur lors de la fermeture: " + ex.getMessage());
                }
            }
        }
    }
    
    /**
     * Ferme toutes les connexions du pool
     */
    public void closeAllConnections() {
        LOGGER.info("⏳ Fermeture de toutes les connexions du pool...");
        
        // Fermer les connexions disponibles
        while (!availableConnections.isEmpty()) {
            Connection conn = availableConnections.poll();
            if (conn != null) {
                try {
                    conn.close();
                    LOGGER.fine("✓ Connexion fermée");
                } catch (SQLException e) {
                    LOGGER.warning("⚠ Erreur lors de la fermeture: " + e.getMessage());
                }
            }
        }
        
        // Fermer les connexions utilisées
        while (!usedConnections.isEmpty()) {
            Connection conn = usedConnections.poll();
            if (conn != null) {
                try {
                    conn.close();
                    LOGGER.fine("✓ Connexion fermée");
                } catch (SQLException e) {
                    LOGGER.warning("⚠ Erreur lors de la fermeture: " + e.getMessage());
                }
            }
        }
        
        isInitialized = false;
        LOGGER.info("✓ Toutes les connexions fermées");
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Retourne le nombre de connexions disponibles
     */
    public int getAvailableCount() {
        return availableConnections.size();
    }
    
    /**
     * Retourne le nombre de connexions en utilisation
     */
    public int getUsedCount() {
        return usedConnections.size();
    }
    
    /**
     * Retourne le nombre total de connexions
     */
    public int getTotalCount() {
        return getAvailableCount() + getUsedCount();
    }
    
    /**
     * Affiche les statistiques du pool
     */
    public void printStatistics() {
        System.out.println("\n========== STATISTIQUES DU POOL ==========");
        System.out.println("Connexions disponibles: " + getAvailableCount());
        System.out.println("Connexions en utilisation: " + getUsedCount());
        System.out.println("Total: " + getTotalCount() + "/" + poolSize);
        System.out.println("=========================================\n");
    }
}
