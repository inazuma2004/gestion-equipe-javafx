package com.footcoach.controllers;

import com.footcoach.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Contrôleur principal de l'application - Page d'accueil
 * Navigation vers tous les modules
 */
public class MainController {
    
    @FXML
    private Label usernameLabel;
    
    @FXML
    private Button joueurAccessButton;
    
    @FXML
    private Button matchAccessButton;
    
    @FXML
    private Button entrainementAccessButton;
    
    @FXML
    private Button blessureAccessButton;
    
    @FXML
    private Button analyseAccessButton;
    
    @FXML
    private Button dashboardAccessButton;
    
    @FXML
    private Button logoutButton;
    
    @FXML
    private Label totalJoueursLabel;
    
    @FXML
    private Label joueursDisponiblesLabel;
    
    @FXML
    private Label joueursBlessesLabel;
    
    @FXML
    private Label matchsJouesLabel;
    
    private SceneManager sceneManager;
    
    @FXML
    public void initialize() {
        this.sceneManager = SceneManager.getInstance();
        
        // Set username
        usernameLabel.setText("Jean Dupont");
        
        // Initialize statistics
        updateStatistics();
        
        // Setup button actions
        joueurAccessButton.setOnAction(event -> sceneManager.showJoueurView());
        matchAccessButton.setOnAction(event -> sceneManager.showMatchView());
        entrainementAccessButton.setOnAction(event -> sceneManager.showEntrainementView());
        blessureAccessButton.setOnAction(event -> sceneManager.showBlessureView());
        analyseAccessButton.setOnAction(event -> sceneManager.showAnalyseView());
        dashboardAccessButton.setOnAction(event -> sceneManager.showDashboard());
        logoutButton.setOnAction(event -> logout());
        
        System.out.println("✓ MainController initialisé");
    }
    
    /**
     * Met à jour les statistiques affichées
     */
    private void updateStatistics() {
        totalJoueursLabel.setText("24");
        joueursDisponiblesLabel.setText("22");
        joueursBlessesLabel.setText("2");
        matchsJouesLabel.setText("12");
    }
    
    /**
     * Déconnexion de l'utilisateur
     */
    @FXML
    private void logout() {
        try {
            sceneManager.showLoginScene();
            System.out.println("✓ Déconnexion réussie");
        } catch (Exception e) {
            System.err.println("✗ Erreur lors de la déconnexion");
            e.printStackTrace();
        }
    }
}
