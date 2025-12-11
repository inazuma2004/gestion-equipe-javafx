package com.footcoach.dao;

import java.sql.*;

/**
 * Classe singleton pour gérer la connexion à la base de données MySQL
 * Utilise le pattern Singleton pour assurer une seule instance de connexion
 * Configuration pour XAMPP - MySQL (Port 3306)
 */
public class DatabaseConnection {
    
    private static DatabaseConnection instance;
    private Connection connection;
    
    // ========== PARAMÈTRES DE CONNEXION MYSQL ==========
    // Configuration pour XAMPP (MySQL)
    // Server: localhost
    // Port: 3306
    // Database: foot
    // User: root
    // Password: (vide par défaut dans XAMPP)
    
    private static final String CONNECTION_STRING = 
        "jdbc:mysql://localhost:3306/foot?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&autoReconnect=true";
    
    // Configuration MySQL XAMPP par défaut
    private static final String USER = "root";
    private static final String PASSWORD = "";  // Vide par défaut dans XAMPP
    
    // ========== CONSTRUCTEUR PRIVÉ ==========
    
    private DatabaseConnection() {
        try {
            // Charger le driver JDBC MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✓ Driver MySQL chargé");
            
            // Connexion à MySQL
            System.out.println("⏳ Tentative de connexion à MySQL...");
            System.out.println("   Serveur: localhost:3306");
            System.out.println("   Base: foot");
            System.out.println("   Utilisateur: root");
            
            this.connection = DriverManager.getConnection(CONNECTION_STRING, USER, PASSWORD);
            
            System.out.println("✓ Connexion à la base de données 'foot' établie avec succès");
            System.out.println("✓ MySQL XAMPP connecté\n");
            
        } catch (ClassNotFoundException e) {
            System.err.println("✗ Driver MySQL non trouvé");
            System.err.println("Solution: Vérifiez que mysql-connector-j.jar est dans le classpath");
            System.err.println("Ou installez via Maven: mvn dependency:resolve");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("⚠ ERREUR DE CONNEXION MYSQL:");
            System.err.println("   Message: " + e.getMessage());
            System.err.println("\nVérifications à effectuer:");
            System.err.println("  1. XAMPP est-il démarré?");
            System.err.println("     - Ouvrez le Panneau de Contrôle XAMPP");
            System.err.println("     - Cliquez sur 'Start' pour Apache et MySQL");
            System.err.println("  2. MySQL fonctionne-t-il?");
            System.err.println("     - Vérifiez que le port 3306 est accessible");
            System.err.println("     - Depuis PowerShell: Test-NetConnection -ComputerName localhost -Port 3306");
            System.err.println("  3. La base de données 'foot' existe-t-elle?");
            System.err.println("     - Créez-la via phpMyAdmin (http://localhost/phpmyadmin)");
            System.err.println("     - Ou importez le fichier SQL: create_mysql_database.sql");
            System.err.println("  4. L'utilisateur 'root' est correctement configuré");
            System.err.println("");
            e.printStackTrace();
        }
    }
    
    // ========== PATTERN SINGLETON ==========
    
    /**
     * Récupère l'instance unique de la connexion
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    // ========== MÉTHODES ==========
    
    /**
     * Retourne la connexion active
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                System.out.println("⏳ Établissement d'une nouvelle connexion...");
                connection = DriverManager.getConnection(CONNECTION_STRING, USER, PASSWORD);
                System.out.println("✓ Connexion MySQL rétablie");
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la connexion à MySQL");
            System.err.println("   Message: " + e.getMessage());
            System.err.println("\nVérifications à effectuer:");
            System.err.println("  1. XAMPP MySQL est-il en cours d'exécution?");
            System.err.println("     - Panneau de Contrôle XAMPP → MySQL: Start");
            System.err.println("  2. Tester la connexion: Test-NetConnection -ComputerName localhost -Port 3306");
            System.err.println("  3. La base 'foot' existe-t-elle?");
            System.err.println("     - Vérifiez via phpMyAdmin: http://localhost/phpmyadmin");
            e.printStackTrace();
        }
        return connection;
    }
    
    /**
     * Ferme la connexion
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Connexion fermée");
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la fermeture de la connexion");
            e.printStackTrace();
        }
    }
    
    /**
     * Teste la connexion
     */
    public boolean testConnection() {
        try {
            // Vérifier la connexion existante
            if (connection != null && !connection.isClosed()) {
                DatabaseMetaData metaData = connection.getMetaData();
                System.out.println("✓ Connexion MySQL active");
                System.out.println("  Database: " + metaData.getDatabaseProductName());
                System.out.println("  Version: " + metaData.getDatabaseProductVersion());
                System.out.println("  URL: " + metaData.getURL());
                return true;
            } else {
                // Essayer de rétablir la connexion
                System.out.println("⚠ Connexion fermée, tentative de rétablissement...");
                Connection testConn = DriverManager.getConnection(CONNECTION_STRING, USER, PASSWORD);
                if (testConn != null) {
                    this.connection = testConn;
                    System.out.println("✓ Connexion MySQL rétablie");
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("✗ Impossible de se connecter à MySQL");
            System.err.println("Vérifiez:");
            System.err.println("  1. XAMPP MySQL est en cours d'exécution");
            System.err.println("  2. Port 3306 est accessible (Test-NetConnection -ComputerName localhost -Port 3306)");
            System.err.println("  3. La base 'foot' existe (consultez phpMyAdmin)");
            System.err.println("  4. L'utilisateur 'root' est accessible");
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Exécute une requête SQL
     */
    public ResultSet executeQuery(String query) {
        try {
            Statement statement = connection.createStatement();
            return statement.executeQuery(query);
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de l'exécution de la requête");
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Exécute une mise à jour SQL
     */
    public int executeUpdate(String query) {
        try {
            Statement statement = connection.createStatement();
            return statement.executeUpdate(query);
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la mise à jour");
            e.printStackTrace();
        }
        return 0;
    }
}