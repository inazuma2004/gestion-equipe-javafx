package com.footcoach.controllers;

import com.footcoach.services.*;
import com.footcoach.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;

/**
 * Contrôleur pour le Dashboard
 * Affiche les statistiques globales et les raccourcis vers les modules
 */
public class DashboardController {
    
    @FXML
    private Label welcomeLabel;
    
    @FXML
    private Label formLabel;
    
    @FXML
    private Label joueursLabel;
    
    @FXML
    private Label blessuresLabel;
    
    @FXML
    private Label matchsLabel;
    
    @FXML
    private Label etatGlobalLabel;
    
    @FXML
    private Button joueurButton;
    
    @FXML
    private Button matchButton;
    
    @FXML
    private Button entrainementButton;
    
    @FXML
    private Button blessureButton;
    
    @FXML
    private Button analyseButton;
    
    @FXML
    private Button logoutButton;
    
    private AuthService authService;
    private JoueurService joueurService;
    private MatchService matchService;
    private BlessureService blessureService;
    private AnalyseService analyseService;
    private SceneManager sceneManager;
    
    // ========== INITIALISATION ==========
    
    @FXML
    public void initialize() {
        this.authService = new AuthService();
        this.joueurService = new JoueurService();
        this.matchService = new MatchService();
        this.blessureService = new BlessureService();
        this.analyseService = new AnalyseService();
        this.sceneManager = SceneManager.getInstance();
        
        // Configurer les boutons de navigation
        joueurButton.setOnAction(event -> sceneManager.showJoueurView());
        matchButton.setOnAction(event -> sceneManager.showMatchView());
        entrainementButton.setOnAction(event -> sceneManager.showEntrainementView());
        blessureButton.setOnAction(event -> sceneManager.showBlessureView());
        analyseButton.setOnAction(event -> sceneManager.showAnalyseView());
        logoutButton.setOnAction(event -> handleLogout());
        
        // Charger les données
        chargerDonnees();
    }
    
    /**
     * Charge et affiche les données du dashboard
     */
    private void chargerDonnees() {
        try {
            // Message de bienvenue
            String nomUtilisateur = authService.getUtilisateurConnecte() != null 
                ? authService.getUtilisateurConnecte().getNomComplet()
                : "Utilisateur";
            welcomeLabel.setText("Bienvenue, " + nomUtilisateur + "!");
            
            // Statistiques joueurs
            var statsJoueurs = joueurService.getStatistiquesEquipe();
            joueursLabel.setText("Joueurs: " + statsJoueurs.get("totalJoueurs") + 
                                " (Dispo: " + statsJoueurs.get("joueursDisponibles") + ")");
            
            // Forme moyenne
            double formeMoyenne = analyseService.calculerFormeMoyenne();
            formLabel.setText(String.format("Forme Moyenne: %.2f/10", formeMoyenne));
            
            // Statistiques blessures
            var statsBlessures = blessureService.getStatistiqueBlessures();
            blessuresLabel.setText("Blessures Actuelles: " + statsBlessures.get("blessuresActuelles"));
            
            // Statistiques matchs
            var statsMatchs = matchService.calculerStatistiques();
            matchsLabel.setText("Matchs Joués: " + statsMatchs.get("matchsJoues") + 
                              " | Victoires: " + statsMatchs.get("victoires"));
            
            // État global
            String etatGlobal = analyseService.determinerEtatGlobal();
            etatGlobalLabel.setText("État Global: " + etatGlobal);
            
            // Colorer l'état global
            switch (etatGlobal) {
                case "Excellent":
                    etatGlobalLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    break;
                case "Bon":
                    etatGlobalLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                    break;
                case "Moyen":
                    etatGlobalLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                    break;
                case "Faible":
                    etatGlobalLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    break;
            }
            
            System.out.println("✓ Dashboard chargé");
        } catch (Exception e) {
            System.err.println("✗ Erreur lors du chargement du dashboard");
            e.printStackTrace();
        }
    }
    
    /**
     * Gère la déconnexion
     */
    @FXML
    private void handleLogout() {
        authService.logout();
        sceneManager.showLoginScene();
    }
}