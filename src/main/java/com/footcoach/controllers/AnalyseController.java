package com.footcoach.controllers;

import com.footcoach.services.AnalyseService;
import com.footcoach.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.Map;

/**
 * Contrôleur pour les Analyses et Recommandations
 * Affiche les statistiques, classements et compositions optimales
 */
public class AnalyseController {
    
    @FXML
    private Label etatGlobalLabel;
    
    @FXML
    private Label formeLabel;
    
    @FXML
    private Label victoriresLabel;
    
    @FXML
    private Label blessuresLabel;
    
    @FXML
    private TabPane tabPane;
    
    @FXML
    private TableView<?> meilleur11Table;
    
    @FXML
    private TableView<?> classementTable;
    
    @FXML
    private TextArea analysisTextArea;
    
    @FXML
    private TextArea recommendationsTextArea;
    
    @FXML
    private Button rafraichirButton;
    
    @FXML
    private Button exportButton;
    
    @FXML
    private Button retourButton;
    
    private AnalyseService analyseService;
    private SceneManager sceneManager;
    
    @FXML
    public void initialize() {
        this.analyseService = new AnalyseService();
        this.sceneManager = SceneManager.getInstance();
        
        rafraichirButton.setOnAction(event -> chargerAnalyses());
        retourButton.setOnAction(event -> sceneManager.showDashboard());
        exportButton.setOnAction(event -> exporterAnalyses());
        
        chargerAnalyses();
    }
    
    /**
     * Charge et affiche les analyses
     */
    private void chargerAnalyses() {
        try {
            // Rapport global
            Map<String, Object> rapport = analyseService.genererRapportAnalyseGlobale();
            
            afficherRapportGlobal(rapport);
            afficherMeilleure11();
            afficherClassement();
            afficherRecommandations();
            
            System.out.println("✓ Analyses chargées");
        } catch (Exception e) {
            System.err.println("✗ Erreur lors du chargement des analyses");
            e.printStackTrace();
        }
    }
    
    /**
     * Affiche le rapport global
     */
    private void afficherRapportGlobal(Map<String, Object> rapport) {
        String etatGlobal = (String) rapport.get("etatGlobal");
        Double formeMoyenne = (Double) rapport.get("formeMoyenne");
        
        Map<String, Object> statsMatchs = (Map<String, Object>) rapport.get("statsMatchs");
        int victoires = ((Number) statsMatchs.get("victoires")).intValue();
        
        Map<String, Object> statsBlessures = (Map<String, Object>) rapport.get("statsBlessures");
        int blessuresActuelles = ((Number) statsBlessures.get("blessuresActuelles")).intValue();
        
        etatGlobalLabel.setText("État Global: " + etatGlobal);
        formeLabel.setText(String.format("Forme Moyenne: %.2f/10", formeMoyenne));
        victoriresLabel.setText("Victoires: " + victoires);
        blessuresLabel.setText("Blessures Actuelles: " + blessuresActuelles);
        
        // Colorer l'état global
        switch (etatGlobal) {
            case "Excellent":
                etatGlobalLabel.setStyle("-fx-text-fill: #27ae60;");
                break;
            case "Bon":
                etatGlobalLabel.setStyle("-fx-text-fill: #3498db;");
                break;
            case "Moyen":
                etatGlobalLabel.setStyle("-fx-text-fill: #f39c12;");
                break;
            case "Faible":
                etatGlobalLabel.setStyle("-fx-text-fill: #e74c3c;");
                break;
        }
    }
    
    /**
     * Affiche la meilleure composition 11
     */
    private void afficherMeilleure11() {
        try {
            var meilleure11 = analyseService.genererMeilleure11();
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== MEILLEURE COMPOSITION 11 ===\n\n");
            meilleure11.forEach(j -> {
                sb.append(String.format("%s (%s) - Forme: %.1f\n", 
                    j.getNomComplet(), j.getPoste(), j.getForme()));
            });
            
            analysisTextArea.setText(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Affiche le classement des joueurs
     */
    private void afficherClassement() {
        try {
            var classement = analyseService.genererClassementMeilleursJoueurs();
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== CLASSEMENT DES MEILLEURS JOUEURS ===\n\n");
            int rang = 1;
            for (var joueur : classement) {
                sb.append(String.format("%d. %s - %s (Forme: %.1f)\n",
                    rang, joueur.getNomComplet(), joueur.getPoste(), joueur.getForme()));
                rang++;
                if (rang > 15) break;
            }
            
            analysisTextArea.appendText("\n\n" + sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Affiche les recommandations
     */
    private void afficherRecommandations() {
        try {
            var joueursAuRisque = analyseService.obtenirJoueursAuRisque();
            
            StringBuilder sb = new StringBuilder();
            sb.append("=== RECOMMANDATIONS ===\n\n");
            
            sb.append("⚠ JOUEURS À SURVEILLER (" + joueursAuRisque.size() + "):\n");
            joueursAuRisque.forEach(j -> {
                sb.append(String.format("• %s - Statut: %s, Forme: %.1f\n", 
                    j.getNomComplet(), j.getStatut(), j.getForme()));
            });
            
            sb.append("\n💡 AVIS:\n");
            String etatGlobal = analyseService.determinerEtatGlobal();
            
            switch (etatGlobal) {
                case "Excellent":
                    sb.append("✓ L'équipe est en excellente forme. Maintenir le rythme!\n");
                    break;
                case "Bon":
                    sb.append("✓ L'équipe performe bien. Continuer les entraînements.\n");
                    break;
                case "Moyen":
                    sb.append("⚠ L'équipe nécessite plus de préparation physique.\n");
                    break;
                case "Faible":
                    sb.append("✗ L'équipe est en mauvaise forme. Augmenter l'intensité des entraînements.\n");
                    break;
            }
            
            recommendationsTextArea.setText(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Exporte les analyses en fichier
     */
    @FXML
    private void exporterAnalyses() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export");
        alert.setContentText("Fonctionnalité d'export en développement");
        alert.showAndWait();
    }
}