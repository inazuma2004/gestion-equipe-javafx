package com.footcoach.controllers;

import com.footcoach.models.Match;
import com.footcoach.services.MatchService;
import com.footcoach.utils.Constants;
import com.footcoach.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Contrôleur pour la gestion des Matchs
 */
public class MatchController {
    
    @FXML
    private TableView<Match> matchsTable;
    
    @FXML
    private TableColumn<Match, LocalDate> dateColumn;
    
    @FXML
    private TableColumn<Match, String> adversaireColumn;
    
    @FXML
    private TableColumn<Match, String> resultatColumn;
    
    @FXML
    private TableColumn<Match, String> statutColumn;
    
    @FXML
    private TextField adversaireField;
    
    @FXML
    private TextField lieuField;
    
    @FXML
    private DatePicker datePicker;
    
    @FXML
    private Spinner<Integer> scoreEquipeSpinner;
    
    @FXML
    private Spinner<Integer> scoreAdversaireSpinner;
    
    @FXML
    private ComboBox<String> statutCombo;
    
    @FXML
    private Button creerButton;
    
    @FXML
    private Button enregistrerButton;
    
    @FXML
    private Button supprimerButton;
    
    @FXML
    private Button retourButton;
    
    private MatchService matchService;
    private SceneManager sceneManager;
    private Match matchSelectionne;
    
    @FXML
    public void initialize() {
        this.matchService = new MatchService();
        this.sceneManager = SceneManager.getInstance();
        
        configurerTableau();
        configurerSpinners();
        
        statutCombo.setItems(FXCollections.observableArrayList(
            Constants.STATUT_MATCH_PREVU,
            Constants.STATUT_MATCH_EN_COURS,
            Constants.STATUT_MATCH_TERMINE
        ));
        
        creerButton.setOnAction(event -> handleCreer());
        enregistrerButton.setOnAction(event -> handleEnregistrerResultat());
        supprimerButton.setOnAction(event -> handleSupprimer());
        retourButton.setOnAction(event -> sceneManager.showDashboard());
        
        matchsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherDetailsMatch(newVal);
            }
        });
        
        chargerMatchs();
    }
    
    private void configurerTableau() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        adversaireColumn.setCellValueFactory(new PropertyValueFactory<>("adversaire"));
        resultatColumn.setCellValueFactory(new PropertyValueFactory<>("resultat"));
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }
    
    private void configurerSpinners() {
        scoreEquipeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 0));
        scoreAdversaireSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 20, 0));
    }
    
    private void chargerMatchs() {
        try {
            var matchs = matchService.obtenirTousLesMatchs();
            matchsTable.setItems(FXCollections.observableArrayList(matchs));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void afficherDetailsMatch(Match match) {
        matchSelectionne = match;
        adversaireField.setText(match.getAdversaire());
        lieuField.setText(match.getLieu());
        datePicker.setValue(match.getDate());
        scoreEquipeSpinner.getValueFactory().setValue(match.getScoreEquipe());
        scoreAdversaireSpinner.getValueFactory().setValue(match.getScoreAdversaire());
        statutCombo.setValue(match.getStatut());
    }
    
    @FXML
    private void handleCreer() {
        try {
            if (adversaireField.getText().isEmpty() || datePicker.getValue() == null) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", "Remplissez tous les champs");
                return;
            }
            
            Match match = new Match();
            match.setIdMatch("M_" + System.currentTimeMillis());
            match.setAdversaire(adversaireField.getText());
            match.setLieu(lieuField.getText());
            match.setDate(datePicker.getValue());
            match.setHeure(LocalTime.now());
            match.setStatut(Constants.STATUT_MATCH_PREVU);
            
            matchService.creerMatch(match);
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Match créé");
            effacerFormulaire();
            chargerMatchs();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleEnregistrerResultat() {
        if (matchSelectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez un match");
            return;
        }
        
        try {
            int scoreEquipe = scoreEquipeSpinner.getValue();
            int scoreAdversaire = scoreAdversaireSpinner.getValue();
            
            matchService.enregistrerResultat(matchSelectionne.getIdMatch(), scoreEquipe, scoreAdversaire);
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Résultat enregistré");
            chargerMatchs();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSupprimer() {
        if (matchSelectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez un match");
            return;
        }
        
        matchService.supprimerMatch(matchSelectionne.getIdMatch());
        effacerFormulaire();
        chargerMatchs();
    }
    
    private void effacerFormulaire() {
        adversaireField.clear();
        lieuField.clear();
        datePicker.setValue(null);
        matchSelectionne = null;
        matchsTable.getSelectionModel().clearSelection();
    }
    
    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}