package com.footcoach.controllers;

import com.footcoach.models.Blessure;
import com.footcoach.models.Joueur;
import com.footcoach.services.BlessureService;
import com.footcoach.services.JoueurService;
import com.footcoach.utils.Constants;
import com.footcoach.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;

/**
 * Contrôleur pour la gestion des Blessures
 */
public class BlessureController {
    
    @FXML
    private TableView<Blessure> blessuresTable;
    
    @FXML
    private TableColumn<Blessure, String> joueurColumn;
    
    @FXML
    private TableColumn<Blessure, String> typeColumn;
    
    @FXML
    private TableColumn<Blessure, String> zoneColumn;
    
    @FXML
    private TableColumn<Blessure, LocalDate> dateRetourColumn;
    
    @FXML
    private TableColumn<Blessure, String> statutColumn;
    
    @FXML
    private ComboBox<Joueur> joueurCombo;
    
    @FXML
    private ComboBox<String> typeCombo;
    
    @FXML
    private ComboBox<String> zoneCombo;
    
    @FXML
    private DatePicker dateRetourPicker;
    
    @FXML
    private Spinner<Integer> graviteSpinner;
    
    @FXML
    private TextArea descriptionArea;
    
    @FXML
    private Button enregistrerButton;
    
    @FXML
    private Button enregistrerRetourButton;
    
    @FXML
    private Button supprimerButton;
    
    @FXML
    private Button retourButton;
    
    private BlessureService blessureService;
    private JoueurService joueurService;
    private SceneManager sceneManager;
    private Blessure blessureSelectionnee;
    
    @FXML
    public void initialize() {
        this.blessureService = new BlessureService();
        this.joueurService = new JoueurService();
        this.sceneManager = SceneManager.getInstance();
        
        configurerTableau();
        configurerComboBoxes();
        
        graviteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 2));
        
        enregistrerButton.setOnAction(event -> handleEnregistrer());
        enregistrerRetourButton.setOnAction(event -> handleEnregistrerRetour());
        supprimerButton.setOnAction(event -> handleSupprimer());
        retourButton.setOnAction(event -> sceneManager.showDashboard());
        
        blessuresTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherDetailsBlessure(newVal);
            }
        });
        
        chargerBlessures();
    }
    
    private void configurerTableau() {
        joueurColumn.setCellValueFactory(cellData -> {
            Joueur j = cellData.getValue().getJoueur();
            return new javafx.beans.property.SimpleStringProperty(j != null ? j.getNomComplet() : "");
        });
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        zoneColumn.setCellValueFactory(new PropertyValueFactory<>("zone"));
        dateRetourColumn.setCellValueFactory(new PropertyValueFactory<>("dateRetourEstimee"));
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }
    
    private void configurerComboBoxes() {
        var joueurs = joueurService.obtenirTousLesJoueurs();
        joueurCombo.setItems(FXCollections.observableArrayList(joueurs));
        joueurCombo.setConverter(new javafx.util.StringConverter<Joueur>() {
            @Override
            public String toString(Joueur j) {
                return j != null ? j.getNomComplet() : "";
            }
            @Override
            public Joueur fromString(String s) {
                return null;
            }
        });
        
        typeCombo.setItems(FXCollections.observableArrayList(Constants.TYPES_BLESSURE));
        zoneCombo.setItems(FXCollections.observableArrayList(Constants.ZONES_BLESSURE));
    }
    
    private void chargerBlessures() {
        try {
            var blessures = blessureService.obtenirBlessuresActuelles();
            blessuresTable.setItems(FXCollections.observableArrayList(blessures));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void afficherDetailsBlessure(Blessure blessure) {
        blessureSelectionnee = blessure;
        if (blessure.getJoueur() != null) {
            joueurCombo.setValue(blessure.getJoueur());
        }
        typeCombo.setValue(blessure.getType());
        zoneCombo.setValue(blessure.getZone());
        dateRetourPicker.setValue(blessure.getDateRetourEstimee());
        graviteSpinner.getValueFactory().setValue(blessure.getGravite());
        descriptionArea.setText(blessure.getDescription());
    }
    
    @FXML
    private void handleEnregistrer() {
        try {
            if (joueurCombo.getValue() == null || typeCombo.getValue() == null || zoneCombo.getValue() == null) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", "Remplissez tous les champs");
                return;
            }
            
            Blessure blessure = new Blessure();
            blessure.setIdBlessure("B_" + System.currentTimeMillis());
            blessure.setJoueur(joueurCombo.getValue());
            blessure.setType(typeCombo.getValue());
            blessure.setZone(zoneCombo.getValue());
            blessure.setDateDebut(LocalDate.now());
            blessure.setDateRetourEstimee(dateRetourPicker.getValue());
            blessure.setDescription(descriptionArea.getText());
            blessure.setGravite(graviteSpinner.getValue());
            blessure.setStatut(Constants.STATUT_BLE_ACTUELLE);
            
            blessureService.enregistrerBlessure(blessure);
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Blessure enregistrée");
            effacerFormulaire();
            chargerBlessures();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleEnregistrerRetour() {
        if (blessureSelectionnee == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez une blessure");
            return;
        }
        
        try {
            blessureService.enregistrerRetour(blessureSelectionnee.getIdBlessure(), LocalDate.now());
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Retour enregistré");
            chargerBlessures();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSupprimer() {
        if (blessureSelectionnee == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez une blessure");
            return;
        }
        
        blessureService.supprimerBlessure(blessureSelectionnee.getIdBlessure());
        effacerFormulaire();
        chargerBlessures();
    }
    
    private void effacerFormulaire() {
        joueurCombo.setValue(null);
        typeCombo.setValue(null);
        zoneCombo.setValue(null);
        dateRetourPicker.setValue(null);
        descriptionArea.clear();
        blessureSelectionnee = null;
    }
    
    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}