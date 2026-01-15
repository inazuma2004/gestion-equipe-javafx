package com.footcoach.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Gestionnaire centralisé des scènes
 * Permet la navigation entre les différentes vues de l'application
 */
public class SceneManager {
    
    private static SceneManager instance;
    private Stage primaryStage;
    private static final String FXML_PATH = "/views/";
    private static final double WINDOW_WIDTH = 1200;
    private static final double WINDOW_HEIGHT = 800;
    
    // ========== SINGLETON ==========
    
    private SceneManager() {}
    
    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }
    
    // ========== INITIALISATION ==========
    
    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }
    
    // ========== NAVIGATION ==========
    
    /**
     * Charge une scène à partir d'un fichier FXML
     */
    private Scene loadScene(String fxmlFileName) {
        try {
            java.net.URL fxmlUrl = getClass().getResource(FXML_PATH + fxmlFileName);
            if (fxmlUrl == null) {
                System.err.println("✗ FXML non trouvé: " + FXML_PATH + fxmlFileName + " - Vérifiez le chemin et que le fichier est dans /resources/views/");
                return null;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            AnchorPane root = loader.load();

            // Ajouter les feuilles CSS si présentes
            Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
            java.net.URL cssUrl1 = getClass().getResource("/css/styles.css");
            java.net.URL cssUrl2 = getClass().getResource("/css/animations.css");
            if (cssUrl1 != null) scene.getStylesheets().add(cssUrl1.toExternalForm());
            else System.err.println("! CSS manquant: /css/styles.css");
            if (cssUrl2 != null) scene.getStylesheets().add(cssUrl2.toExternalForm());
            else System.err.println("! CSS manquant: /css/animations.css");

            return scene;
        } catch (IOException e) {
            System.err.println("✗ Erreur lors du chargement de la scène: " + fxmlFileName);
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Change la scène actuelle
     */
    public void switchScene(String fxmlFileName, String title) {
        Scene scene = loadScene(fxmlFileName);
        if (scene != null && primaryStage != null) {
            primaryStage.setScene(scene);
            primaryStage.setTitle(title);
            primaryStage.show();
            System.out.println("✓ Scène changée: " + title);
        }
    }
    
    /**
     * Affiche la scène de login
     */
    public void showLoginScene() {
        switchScene("login.fxml", "FootCoach Manager - Login");
    }
    
    /**
     * Affiche le Dashboard
     */
    public void showDashboard() {
        switchScene("dashboard.fxml", "FootCoach Manager - Dashboard");
    }

    /**
     * Affiche le Dashboard Admin
     */
    public void showAdminDashboard() {
        switchScene("adminDashboard.fxml", "FootCoach Manager - Administration");
    }
    
    /**
     * Affiche la vue Joueurs
     */
    public void showJoueurView() {
        switchScene("joueur.fxml", "FootCoach Manager - Gestion Joueurs");
    }
    
    /**
     * Affiche la vue Matchs
     */
    public void showMatchView() {
        switchScene("match.fxml", "FootCoach Manager - Gestion Matchs");
    }
    
    /**
     * Affiche la vue Entraînements
     */
    public void showEntrainementView() {
        switchScene("entrainement.fxml", "FootCoach Manager - Gestion Entraînements");
    }
    
    /**
     * Affiche la vue Blessures
     */
    public void showBlessureView() {
        switchScene("blessure.fxml", "FootCoach Manager - Gestion Blessures");
    }
    
    /**
     * Affiche la vue Analyses
     */
    public void showAnalyseView() {
        switchScene("analyse.fxml", "FootCoach Manager - Analyse et Recommandations");
    }
    
    // ========== ACCESSEURS ==========
    
    public Stage getPrimaryStage() {
        return primaryStage;
    }
}