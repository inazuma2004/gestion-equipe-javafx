package com.footcoach;

import com.footcoach.utils.SceneManager;
import com.footcoach.dao.DatabaseConnection;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Classe principale de l'application FootCoach Manager
 * Point d'entrée de l'application JavaFX
 */
public class Main extends Application {
    
    /**
     * Méthode start - Appelée au démarrage de l'application
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            System.out.println("╔════════════════════════════════════╗");
            System.out.println("║  FootCoach Manager v1.0.0         ║");
            System.out.println("║  Démarrage de l'application...    ║");
            System.out.println("╚════════════════════════════════════╝");
            
            // Initialiser le gestionnaire de scènes d'abord
            SceneManager sceneManager = SceneManager.getInstance();
            sceneManager.setPrimaryStage(primaryStage);
            
            // Configurer la fenêtre principale
            primaryStage.setTitle("FootCoach Manager");
            primaryStage.setWidth(1200);
            primaryStage.setHeight(800);
            primaryStage.setResizable(true);
            primaryStage.setOnCloseRequest(e -> onApplicationClose());
            
            // Afficher la scène de login IMMÉDIATEMENT (ne pas attendre la BDD)
            sceneManager.showLoginScene();
            System.out.println("✓ Interface utilisateur affichée\n");
            
            // Initialiser la connexion à la base de données EN ARRIÈRE-PLAN
            initializeDatabaseAsync();
            
            System.out.println("✓ Application démarrée avec succès\n");
            
        } catch (Exception e) {
            System.err.println("✗ Erreur lors du démarrage de l'application");
            e.printStackTrace();
        }
    }
    
    /**
     * Initialise la connexion à la base de données EN ARRIÈRE-PLAN
     * N'empêche pas l'affichage de l'interface
     */
    private void initializeDatabaseAsync() {
        Thread dbThread = new Thread(() -> {
            try {
                System.out.println("⏳ Connexion à la base de données en arrière-plan...");
                DatabaseConnection dbConn = DatabaseConnection.getInstance();
                
                if (dbConn.testConnection()) {
                    System.out.println("✓ Connexion à la base de données établie\n");
                } else {
                    System.out.println("⚠ Avertissement: La connexion à la base de données n'a pas pu être vérifiée");
                    System.out.println("⚠ Continuez avec prudence. L'enregistrement des données peut échouer.\n");
                }
            } catch (Exception e) {
                System.err.println("✗ Erreur lors de l'initialisation de la base de données");
                e.printStackTrace();
            }
        });
        
        // Laisser le thread s'exécuter en arrière-plan
        dbThread.setDaemon(true);
        dbThread.setName("DatabaseInitializer");
        dbThread.start();
    }
    
    /**
     * Appelée lors de la fermeture de l'application
     */
    private void onApplicationClose() {
        try {
            System.out.println("\n╔════════════════════════════════════╗");
            System.out.println("║  Fermeture de l'application...    ║");
            System.out.println("╚════════════════════════════════════╝");
            
            // Fermer la connexion à la base de données
            DatabaseConnection dbConn = DatabaseConnection.getInstance();
            dbConn.closeConnection();
            
            System.out.println("✓ Application fermée avec succès");
        } catch (Exception e) {
            System.err.println("✗ Erreur lors de la fermeture");
            e.printStackTrace();
        }
    }
    
    /**
     * Point d'entrée principal
     */
    public static void main(String[] args) {
        System.out.println("Lancement de FootCoach Manager...\n");
        launch(args);
    }
}