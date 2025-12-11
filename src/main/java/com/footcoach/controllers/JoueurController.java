package com.footcoach.controllers;

import com.footcoach.models.Joueur;
import com.footcoach.services.JoueurService;
import com.footcoach.utils.Constants;
import com.footcoach.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.stream.Collectors;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

/**
 * Contrôleur pour la gestion des Joueurs
 * CRUD complet + recherche et filtrage
 */
public class JoueurController {
    
    @FXML
    private TableView<Joueur> joueursTable;
    
    @FXML
    private TableColumn<Joueur, String> nomColumn;
    
    @FXML
    private TableColumn<Joueur, Integer> numeroColumn;
    
    @FXML
    private TableColumn<Joueur, String> posteColumn;
    
    @FXML
    private TableColumn<Joueur, String> statutColumn;
    
    @FXML
    private TableColumn<Joueur, Double> formeColumn;
    
    @FXML
    private TextField nomField;
    
    @FXML
    private TextField prenomField;
    
    @FXML
    private Spinner<Integer> ageSpinner;
    
    @FXML
    private ComboBox<String> posteCombo;
    
    @FXML
    private Spinner<Integer> numeroSpinner;
    
    @FXML
    private ComboBox<String> statutCombo;
    
    @FXML
    private TextArea descriptionArea;
    
    @FXML
    private Button creerButton;
    
    @FXML
    private Button modifierButton;
    
    @FXML
    private Button supprimerButton;
    
    @FXML
    private Button rafraichirButton;
    
    @FXML
    private Button retourButton;
    
    @FXML
    private TextField searchField;
    
    private JoueurService joueurService;
    private SceneManager sceneManager;
    private Joueur joueurSelectiohné;
    
    // ========== INITIALISATION ==========
    
    @FXML
    public void initialize() {
        this.joueurService = new JoueurService();
        this.sceneManager = SceneManager.getInstance();
        
        // Configurer les colonnes du tableau
        configurerTableau();
        
        // Configurer les listes déroulantes
        posteCombo.setItems(FXCollections.observableArrayList(Constants.POSTES));
        statutCombo.setItems(FXCollections.observableArrayList(
            Constants.STATUT_DISPONIBLE,
            Constants.STATUT_BLESSE,
            Constants.STATUT_SUSPENDU
        ));
        
        // Configurer les spinners
        ageSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
            Constants.AGE_MIN_JOUEUR, Constants.AGE_MAX_JOUEUR, 25
        ));
        numeroSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
            Constants.NUMERO_MIN, Constants.NUMERO_MAX, 1
        ));
        
        // Ajouter les écouteurs des boutons
        creerButton.setOnAction(event -> handleCreer());
        modifierButton.setOnAction(event -> handleModifier());
        supprimerButton.setOnAction(event -> handleSupprimer());
        rafraichirButton.setOnAction(event -> chargerJoueurs());
        retourButton.setOnAction(event -> sceneManager.showDashboard());
        
        // Ajouter l'écouteur pour la recherche
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filtrerTableau(newVal));
        
        // Ajouter un écouteur pour la sélection dans le tableau
        joueursTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherDetailsJoueur(newVal);
            }
        });
        
        // Charger les données
        chargerJoueurs();
    }
    
    /**
     * Configure les colonnes du tableau
     */
    private void configurerTableau() {
        nomColumn.setCellValueFactory(new PropertyValueFactory<>("nomComplet"));
        numeroColumn.setCellValueFactory(new PropertyValueFactory<>("numero"));
        posteColumn.setCellValueFactory(new PropertyValueFactory<>("poste"));
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));
        formeColumn.setCellValueFactory(new PropertyValueFactory<>("forme"));
    }
    
    /**
     * Charge les joueurs depuis la base de données
     */
    private void chargerJoueurs() {
        try {
            var joueurs = joueurService.obtenirTousLesJoueurs();
            joueursTable.setItems(FXCollections.observableArrayList(joueurs));
            System.out.println("✓ " + joueurs.size() + " joueurs chargés");
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de charger les joueurs");
            e.printStackTrace();
        }
    }
    
    /**
     * Filtre le tableau selon le critère de recherche
     */
    private void filtrerTableau(String critere) {
        if (critere == null || critere.isEmpty()) {
            chargerJoueurs();
            return;
        }
        
        var joueurs = joueurService.obtenirTousLesJoueurs();
        var joueursFiltres = joueurs.stream()
            .filter(j -> j.getNomComplet().toLowerCase().contains(critere.toLowerCase()) ||
                        String.valueOf(j.getNumero()).contains(critere))
            .collect(Collectors.toCollection(FXCollections::observableArrayList));
        
        joueursTable.setItems(joueursFiltres);
    }
    
    /**
     * Affiche les détails d'un joueur sélectionné
     */
    private void afficherDetailsJoueur(Joueur joueur) {
        joueurSelectiohné = joueur;
        nomField.setText(joueur.getNom());
        prenomField.setText(joueur.getPrenom());
        ageSpinner.getValueFactory().setValue(joueur.getAge());
        posteCombo.setValue(joueur.getPoste());
        numeroSpinner.getValueFactory().setValue(joueur.getNumero());
        statutCombo.setValue(joueur.getStatut());
    }
    
    /**
     * Crée un nouveau joueur
     */
    @FXML
    private void handleCreer() {
        if (!validerFormulaire()) {
            afficherAlerte(Alert.AlertType.WARNING, "Validation", "Veuillez remplir tous les champs");
            return;
        }
        
        try {
            Joueur joueur = new Joueur();
            joueur.setIdJoueur("J_" + System.currentTimeMillis());
            joueur.setNom(nomField.getText());
            joueur.setPrenom(prenomField.getText());
            joueur.setAge(ageSpinner.getValue());
            joueur.setPoste(posteCombo.getValue());
            joueur.setNumero(numeroSpinner.getValue());
            joueur.setStatut(Constants.STATUT_DISPONIBLE);
            
            joueurService.creerJoueur(joueur);
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Joueur créé avec succès");
            effacerFormulaire();
            chargerJoueurs();
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de créer le joueur");
            e.printStackTrace();
        }
    }
    
    /**
     * Modifie le joueur sélectionné
     */
    @FXML
    private void handleModifier() {
        if (joueurSelectiohné == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner un joueur");
            return;
        }
        
        try {
            joueurSelectiohné.setNom(nomField.getText());
            joueurSelectiohné.setPrenom(prenomField.getText());
            joueurSelectiohné.setAge(ageSpinner.getValue());
            joueurSelectiohné.setPoste(posteCombo.getValue());
            joueurSelectiohné.setNumero(numeroSpinner.getValue());
            joueurSelectiohné.setStatut(statutCombo.getValue());
            
            joueurService.modifierJoueur(joueurSelectiohné);
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Joueur modifié avec succès");
            effacerFormulaire();
            chargerJoueurs();
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de modifier le joueur");
            e.printStackTrace();
        }
    }
    
    /**
     * Supprime le joueur sélectionné
     */
    @FXML
    private void handleSupprimer() {
        if (joueurSelectiohné == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner un joueur");
            return;
        }
        
        Optional<ButtonType> resultat = afficherConfirmation("Confirmation", 
            "Êtes-vous sûr de vouloir supprimer ce joueur?");
        
        if (resultat.isPresent() && resultat.get() == ButtonType.OK) {
            try {
                joueurService.supprimerJoueur(joueurSelectiohné.getIdJoueur());
                afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Joueur supprimé avec succès");
                effacerFormulaire();
                chargerJoueurs();
            } catch (Exception e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de supprimer le joueur");
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Valide les champs du formulaire
     */
    private boolean validerFormulaire() {
        return !nomField.getText().isEmpty() &&
               !prenomField.getText().isEmpty() &&
               posteCombo.getValue() != null;
    }
    
    /**
     * Efface les champs du formulaire
     */
    private void effacerFormulaire() {
        nomField.clear();
        prenomField.clear();
        ageSpinner.getValueFactory().setValue(25);
        posteCombo.setValue(null);
        numeroSpinner.getValueFactory().setValue(1);
        statutCombo.setValue(Constants.STATUT_DISPONIBLE);
        descriptionArea.clear();
        joueurSelectiohné = null;
        joueursTable.getSelectionModel().clearSelection();
    }
    
    /**
     * Affiche une alerte à l'utilisateur
     */
    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Affiche une boîte de confirmation
     */
    private Optional<ButtonType> afficherConfirmation(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait();
    }
}