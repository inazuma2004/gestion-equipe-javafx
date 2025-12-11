package com.footcoach.controllers;

import com.footcoach.models.Entrainement;
import com.footcoach.models.Joueur;
import com.footcoach.services.EntrainementService;
import com.footcoach.services.JoueurService;
import com.footcoach.utils.Constants;
import com.footcoach.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Contrôleur pour la gestion des Entraînements
 */
public class EntrainementController {
    
    @FXML
    private TableView<Entrainement> trainingsTable;
    
    @FXML
    private TableColumn<Entrainement, LocalDate> dateColumn;
    
    @FXML
    private TableColumn<Entrainement, String> typeColumn;
    
    @FXML
    private TableColumn<Entrainement, Integer> dureeColumn;
    
    @FXML
    private TableColumn<Entrainement, String> statutColumn;
    
    @FXML
    private ComboBox<String> typeCombo;
    
    @FXML
    private DatePicker datePicker;
    
    @FXML
    private Spinner<Integer> dureeSpinner;
    
    @FXML
    private TextField lieuField;
    
    @FXML
    private ListView<Joueur> participantsListView;
    
    @FXML
    private Button creerButton;
    
    @FXML
    private Button validerButton;
    
    @FXML
    private Button supprimerButton;
    
    @FXML
    private Button retourButton;
    
    private EntrainementService entrainementService;
    private JoueurService joueurService;
    private SceneManager sceneManager;
    private Entrainement entrainementSelectionne;
    
    @FXML
    public void initialize() {
        this.entrainementService = new EntrainementService();
        this.joueurService = new JoueurService();
        this.sceneManager = SceneManager.getInstance();
        
        configurerTableau();
        
        typeCombo.setItems(FXCollections.observableArrayList(Constants.TYPES_ENTRAINEMENT));
        dureeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(30, 180, 90, 15));
        
        creerButton.setOnAction(event -> handleCreer());
        validerButton.setOnAction(event -> handleValider());
        supprimerButton.setOnAction(event -> handleSupprimer());
        retourButton.setOnAction(event -> sceneManager.showDashboard());
        
        trainingsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherDetailsEntrainement(newVal);
            }
        });
        
        chargerEntrainements();
    }
    
    private void configurerTableau() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        dureeColumn.setCellValueFactory(new PropertyValueFactory<>("duree"));
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }
    
    private void chargerEntrainements() {
        try {
            var entrainements = entrainementService.obtenirTousLesEntrainements();
            trainingsTable.setItems(FXCollections.observableArrayList(entrainements));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void afficherDetailsEntrainement(Entrainement entrainement) {
        entrainementSelectionne = entrainement;
        typeCombo.setValue(entrainement.getType());
        datePicker.setValue(entrainement.getDate());
        dureeSpinner.getValueFactory().setValue(entrainement.getDuree());
        lieuField.setText(entrainement.getLieu());
        
        // Afficher les participants
        participantsListView.setItems(FXCollections.observableArrayList(entrainement.getParticipants()));
    }
    
    @FXML
    private void handleCreer() {
        try {
            if (typeCombo.getValue() == null || datePicker.getValue() == null) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", "Remplissez tous les champs");
                return;
            }
            
            Entrainement entrainement = new Entrainement();
            entrainement.setIdEntrainement("E_" + System.currentTimeMillis());
            entrainement.setDate(datePicker.getValue());
            entrainement.setHeure(LocalTime.now());
            entrainement.setType(typeCombo.getValue());
            entrainement.setDuree(dureeSpinner.getValue());
            entrainement.setLieu(lieuField.getText());
            entrainement.setStatut(Constants.STATUT_ENT_PLANIFIE);
            
            entrainementService.creerEntrainement(entrainement);
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Entraînement créé");
            effacerFormulaire();
            chargerEntrainements();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleValider() {
        if (entrainementSelectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez un entraînement");
            return;
        }
        
        try {
            entrainementService.validerEntrainement(entrainementSelectionne.getIdEntrainement());
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Entraînement validé");
            chargerEntrainements();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSupprimer() {
        if (entrainementSelectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez un entraînement");
            return;
        }
        
        entrainementService.supprimerEntrainement(entrainementSelectionne.getIdEntrainement());
        effacerFormulaire();
        chargerEntrainements();
    }
    
    private void effacerFormulaire() {
        typeCombo.setValue(null);
        datePicker.setValue(null);
        lieuField.clear();
        participantsListView.setItems(FXCollections.observableArrayList());
        entrainementSelectionne = null;
    }
    
    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}