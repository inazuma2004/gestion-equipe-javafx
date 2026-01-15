package com.footcoach.controllers;

import com.footcoach.services.AuthService;
import com.footcoach.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Contrôleur pour la scène de login
 * Gère l'authentification des utilisateurs
 */
public class LoginController {
    
    @FXML
    private TextField emailField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Button loginButton;
    
    @FXML
    private Label errorLabel;
    
    @FXML
    private Label titleLabel;
    
    private AuthService authService;
    private SceneManager sceneManager;
    
    // ========== INITIALISATION ==========
    
    @FXML
    public void initialize() {
        this.authService = new AuthService();
        this.sceneManager = SceneManager.getInstance();
        
        // Ajouter un écouteur sur le bouton Login
        loginButton.setOnAction(event -> handleLogin());
        
        // Ajouter un écouteur pour le clavier (Enter)
        passwordField.setOnKeyPressed(event -> {
            if (event.getCode().toString().equals("ENTER")) {
                handleLogin();
            }
        });
        
        // Effacer le message d'erreur quand l'utilisateur tape
        emailField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.isEmpty()) {
                errorLabel.setText("");
            }
        });
    }
    
    // ========== GESTIONNAIRES D'ÉVÉNEMENTS ==========
    
    /**
     * Gère la tentative de connexion
     */
    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        
        if (email.isEmpty() || password.isEmpty()) {
            afficherErreur("Veuillez entrer votre email et mot de passe");
            return;
        }
        
        try {
            // DEBUG: afficher email et longueur du mot de passe (pas le mot de passe en clair)
            System.out.println("[DEBUG] Tentative de connexion - email='" + email + "', passwordLength=" + (password==null?0:password.length()));

            // Essayer l'authentification
            if (authService.login(email, password)) {
                // Connexion réussie
                afficherSucces();
                // Rediriger selon le rôle
                new Thread(() -> {
                    try {
                        Thread.sleep(500);
                        javafx.application.Platform.runLater(() -> {
                            if (authService.isAdmin()) {
                                sceneManager.showAdminDashboard();
                            } else {
                                sceneManager.showDashboard();
                            }
                        });
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
            } else {
                // Connexion échouée
                afficherErreur("Email ou mot de passe incorrect");
                passwordField.clear();
            }
        } catch (Exception e) {
            System.err.println("✗ Erreur lors de la connexion: " + e.getMessage());
            e.printStackTrace();
            afficherErreur("Erreur de connexion: " + e.getMessage());
            passwordField.clear();
        }
    }
    
    // ========== MÉTHODES UTILITAIRES ==========
    
    /**
     * Affiche un message d'erreur
     */
    private void afficherErreur(String message) {
        errorLabel.setText("✗ " + message);
        errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
    }
    
    /**
     * Affiche un message de succès
     */
    private void afficherSucces() {
        errorLabel.setText("✓ Connexion réussie...");
        errorLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
    }
}