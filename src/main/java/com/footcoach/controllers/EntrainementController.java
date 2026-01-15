package com.footcoach.controllers;

import com.footcoach.models.Entrainement;
import com.footcoach.models.Joueur;
import com.footcoach.services.EntrainementService;
import com.footcoach.services.AuthService;
import com.footcoach.dao.PersonneDAO;
import com.footcoach.models.Coach;

import com.footcoach.utils.Constants;
import com.footcoach.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Contrôleur pour la gestion des Entraînements
 */
public class EntrainementController {

    @FXML
    private TableView<Entrainement> entrainementsTable;

    @FXML
    private TableColumn<Entrainement, String> dateColumn;

    @FXML
    private TableColumn<Entrainement, String> typeColumn;

    @FXML
    private TableColumn<Entrainement, Integer> dureeColumn;

    @FXML
    private TableColumn<Entrainement, String> statutColumn;
    @FXML
    private TableColumn<Entrainement, Void> voirAssignCol;

    @FXML
    private TextField typeField;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Spinner<Integer> dureeSpinner;

    @FXML
    private Spinner<Integer> heureSpinner;

    @FXML
    private Spinner<Integer> minuteSpinner;

    @FXML
    private TextField lieuField;
    @FXML
    private ComboBox<String> statutCombo;

    @FXML
    private ListView<Joueur> participantsListView;

    @FXML
    private Button creerButton;
    @FXML
    private Button rafraichirButton;

    @FXML
    private Button modifierButton;
    @FXML
    private Button assignerButton;

    @FXML
    private Button supprimerButton;

    @FXML
    private Button retourButton;

    private EntrainementService entrainementService;
    private SceneManager sceneManager;
    private Entrainement entrainementSelectionne;
    private AuthService authService;
    private PersonneDAO personneDAO;
    private boolean editingMode = false;

    @FXML
    private Label statusLabel;

    @FXML
    public void initialize() {
        this.entrainementService = new EntrainementService();
        this.authService = new AuthService();
        this.personneDAO = new PersonneDAO();
        this.sceneManager = SceneManager.getInstance();

        // Mettre à jour automatiquement les statuts des entraînements
        entrainementService.mettreAJourStatutsEntrainements();

        configurerTableau();

        // typeField is a free-text field in FXML; we keep duree spinner configuration
        dureeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(30, 180, 90, 15));

        // Configure hour/minute spinners for datetime input - must set ValueFactory for
        // spinners to work
        heureSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 9));
        minuteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));

        // Setup statut choices (DB-canonical values)
        if (statutCombo != null) {
            statutCombo.getItems().addAll(
                    Constants.STATUT_ENT_PLANIFIE_DB,
                    Constants.STATUT_ENT_EN_COURS_DB,
                    Constants.STATUT_ENT_COMPLETE_DB);
            statutCombo.getItems().addAll(
                    Constants.STATUT_ENT_PLANIFIE_DB,
                    Constants.STATUT_ENT_EN_COURS_DB,
                    Constants.STATUT_ENT_COMPLETE_DB);
            // Default to planifié for new creation
            statutCombo.setValue(Constants.STATUT_ENT_PLANIFIE_DB);
            // Disable status modification by user - handled automatically via Service
            statutCombo.setDisable(true);
        }

        creerButton.setOnAction(event -> handleCreer());
        // Map modifier button to edit/save toggle
        modifierButton.setOnAction(event -> handleModifierToggle());
        if (assignerButton != null)
            assignerButton.setOnAction(e -> handleAssigner());
        supprimerButton.setOnAction(event -> handleSupprimer());
        retourButton.setOnAction(event -> sceneManager.showDashboard());
        if (rafraichirButton != null)
            rafraichirButton.setOnAction(e -> {
                entrainementService.mettreAJourStatutsEntrainements();
                chargerEntrainements();
                updateStatusLabel();
            });

        entrainementsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherDetailsEntrainement(newVal);
            }
        });

        chargerEntrainements();
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        var stats = entrainementService.getStatistiquesEntrainements();
        if (statusLabel != null) {
            statusLabel.setText(stats.getOrDefault("total", 0) + " séance(s)");
        }
    }

    private void configurerTableau() {
        // Format LocalDateTime for display in table
        dateColumn.setCellValueFactory(cellData -> {
            LocalDateTime dt = cellData.getValue().getDate();
            if (dt != null) {
                return new SimpleStringProperty(dt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            }
            return new SimpleStringProperty("");
        });
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        dureeColumn.setCellValueFactory(new PropertyValueFactory<>("duree"));
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));
        // add per-row button to view assigned players
        if (voirAssignCol != null) {
            voirAssignCol.setCellFactory(col -> new TableCell<Entrainement, Void>() {
                private final Button btn = new Button("Voir joueurs");
                {
                    btn.setOnAction(e -> {
                        Entrainement ent = getTableView().getItems().get(getIndex());
                        if (ent == null)
                            return;
                        try {
                            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                                    getClass().getResource("/views/assign_players.fxml"));
                            javafx.scene.Parent root = loader.load();
                            com.footcoach.controllers.AssignPlayersController controller = loader.getController();
                            controller.setEntrainementId(ent.getIdEnt());
                            javafx.stage.Stage stage = new javafx.stage.Stage();
                            stage.setTitle("Assignés - Entraînement " + ent.getIdEnt());
                            stage.setScene(new javafx.scene.Scene(root));
                            stage.initOwner(sceneManager.getPrimaryStage());
                            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                            stage.showAndWait();
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            afficherAlerte(Alert.AlertType.ERROR, "Erreur",
                                    "Impossible d'ouvrir la fenêtre d'assignation: " + ex.getMessage());
                        }
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty)
                        setGraphic(null);
                    else
                        setGraphic(btn);
                }
            });
        }
        // no description column - keep mapping strictly to DB schema
    }

    private void chargerEntrainements() {
        try {
            var entrainements = entrainementService.obtenirTousLesEntrainements();
            entrainementsTable.setItems(FXCollections.observableArrayList(entrainements));
            // Configure table placeholder for empty tables
            entrainementsTable.setPlaceholder(new Label("Aucun entraînement enregistré"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void afficherDetailsEntrainement(Entrainement entrainement) {
        entrainementSelectionne = entrainement;
        if (typeField != null)
            typeField.setText(entrainement.getType());
        // Split LocalDateTime into date and time components
        if (entrainement.getDate() != null) {
            datePicker.setValue(entrainement.getDate().toLocalDate());
            if (heureSpinner != null) {
                heureSpinner.getValueFactory().setValue(entrainement.getDate().getHour());
            }
            if (minuteSpinner != null) {
                minuteSpinner.getValueFactory().setValue(entrainement.getDate().getMinute());
            }
        } else {
            datePicker.setValue(null);
        }
        dureeSpinner.getValueFactory().setValue(entrainement.getDuree());
        // `Entrainement` model doesn't contain lieu/heure in the new schema — guard
        // optional fields
        if (lieuField != null) {
            lieuField.setText("");
        }
        // no description field
        if (statutCombo != null)
            statutCombo.setValue(entrainement.getStatut());
        // Afficher les participants if ListView is available
        if (participantsListView != null && entrainement.getParticipants() != null) {
            participantsListView.setItems(FXCollections.observableArrayList(entrainement.getParticipants()));
        }
    }

    @FXML
    private void handleCreer() {
        if (authService.isStaff()) {
            afficherAlerte(Alert.AlertType.WARNING, "Accès Refusé",
                    "Le staff ne peut que consulter les entraînements.");
            return;
        }

        try {
            if ((typeField == null || typeField.getText().isEmpty()) || datePicker.getValue() == null) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", "Remplissez tous les champs");
                return;
            }

            // Validation: la date ne peut pas être dans le passé
            if (datePicker.getValue().isBefore(LocalDate.now())) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", Constants.MSG_DATE_PAST_ERROR);
                return;
            }

            Entrainement entrainement = new Entrainement();
            // id auto-généré par la base
            // Combine DatePicker + hour/minute spinners into LocalDateTime
            int heure = heureSpinner != null ? heureSpinner.getValue() : 9;
            int minute = minuteSpinner != null ? minuteSpinner.getValue() : 0;
            LocalDateTime dateTime = datePicker.getValue().atTime(heure, minute);
            entrainement.setDate(dateTime);
            entrainement.setType(typeField != null ? typeField.getText() : "");
            entrainement.setDuree(dureeSpinner.getValue());
            // no description in DB/schema
            // Use DB-canonical statut value - always planifié for new trainings
            entrainement.setStatut(Constants.STATUT_ENT_PLANIFIE_DB);

            // Determine id_coach: prefer authenticated user, otherwise fallback to first
            // coach in DB
            int coachId = 0;
            try {
                var utilisateur = authService.getUtilisateurConnecte();
                if (utilisateur != null && "COACH".equals(utilisateur.getRole())) {
                    coachId = utilisateur.getIdPersonne();
                } else {
                    List<Coach> coachs = personneDAO.getAllCoachs();
                    if (coachs != null && !coachs.isEmpty()) {
                        coachId = coachs.get(0).getIdCoach();
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            if (coachId <= 0) {
                // As last resort, set to 1 to avoid FK failure when DB contains a default coach
                coachId = 1;
            }
            entrainement.setIdCoach(coachId);
            try {
                boolean ok = entrainementService.creerEntrainement(entrainement);
                if (ok) {
                    afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Entraînement créé");
                    effacerFormulaire();
                    chargerEntrainements();
                } else {
                    afficherAlerte(Alert.AlertType.ERROR, "Erreur",
                            "Erreur inconnue lors de la création de l'entraînement");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la création: " + ex.getMessage());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleValider() {
        if (authService.isStaff()) {
            afficherAlerte(Alert.AlertType.WARNING, "Accès Refusé",
                    "Le staff ne peut que consulter les entraînements.");
            return;
        }

        if (entrainementSelectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez un entraînement");
            return;
        }

        try {
            entrainementService.validerEntrainement(entrainementSelectionne.getIdEnt());
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Entraînement validé");
            chargerEntrainements();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleModifierToggle() {
        if (!editingMode) {
            if (entrainementSelectionne == null) {
                afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez un entraînement à modifier");
                return;
            }
            // Enter editing mode: allow form modification
            editingMode = true;
            modifierButton.setText("Sauvegarder");
            if (supprimerButton != null)
                supprimerButton.setDisable(true);
            if (creerButton != null)
                creerButton.setDisable(true);
            // fields are already populated by selection listener
        } else {
            // Save changes
            if (authService.isStaff()) {
                afficherAlerte(Alert.AlertType.WARNING, "Accès Refusé",
                        "Le staff ne peut que consulter les entraînements.");
                editingMode = false;
                modifierButton.setText("Modifier");
                if (supprimerButton != null)
                    supprimerButton.setDisable(false);
                if (creerButton != null)
                    creerButton.setDisable(false);
                return;
            }

            try {
                if (entrainementSelectionne == null) {
                    afficherAlerte(Alert.AlertType.WARNING, "Erreur", "Aucun entraînement sélectionné");
                    return;
                }

                // Validate inputs
                if ((typeField == null || typeField.getText().isEmpty()) || datePicker.getValue() == null) {
                    afficherAlerte(Alert.AlertType.WARNING, "Validation", "Remplissez tous les champs");
                    return;
                }

                // Validation: la date ne peut pas être dans le passé pour un entraînement
                // planifié
                if (Constants.STATUT_ENT_PLANIFIE_DB.equals(entrainementSelectionne.getStatut())
                        && datePicker.getValue().isBefore(LocalDate.now())) {
                    afficherAlerte(Alert.AlertType.WARNING, "Validation", Constants.MSG_DATE_PAST_ERROR);
                    return;
                }

                // Combine DatePicker + hour/minute spinners into LocalDateTime
                int heure = heureSpinner != null ? heureSpinner.getValue() : 9;
                int minute = minuteSpinner != null ? minuteSpinner.getValue() : 0;
                LocalDateTime dateTime = datePicker.getValue().atTime(heure, minute);
                entrainementSelectionne.setDate(dateTime);
                entrainementSelectionne.setType(typeField != null ? typeField.getText() : "");
                entrainementSelectionne.setDuree(dureeSpinner.getValue());
                entrainementSelectionne.setDuree(dureeSpinner.getValue());

                // Status is managed automatically based on date/time/duration
                // Removed manual status update from combo box

                entrainementService.modifierEntrainement(entrainementSelectionne);
                afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Entraînement mis à jour");
                // Exit editing mode
                editingMode = false;
                modifierButton.setText("Modifier");
                if (supprimerButton != null)
                    supprimerButton.setDisable(false);
                if (creerButton != null)
                    creerButton.setDisable(false);
                chargerEntrainements();
                effacerFormulaire();
            } catch (Exception e) {
                e.printStackTrace();
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de sauvegarder: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleSupprimer() {
        if (authService.isStaff()) {
            afficherAlerte(Alert.AlertType.WARNING, "Accès Refusé",
                    "Le staff ne peut que consulter les entraînements.");
            return;
        }

        if (entrainementSelectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez un entraînement");
            return;
        }

        entrainementService.supprimerEntrainement(entrainementSelectionne.getIdEnt());
        effacerFormulaire();
        chargerEntrainements();
    }

    private void effacerFormulaire() {
        if (typeField != null)
            typeField.clear();
        datePicker.setValue(null);
        if (lieuField != null)
            lieuField.clear();
        if (participantsListView != null)
            participantsListView.setItems(FXCollections.observableArrayList());
        entrainementSelectionne = null;
    }

    private void handleAssigner() {
        if (authService.isStaff()) {
            afficherAlerte(Alert.AlertType.WARNING, "Accès Refusé",
                    "Le staff ne peut que consulter les entraînements.");
            return;
        }

        if (entrainementSelectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez un entraînement");
            return;
        }
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/views/assign_players.fxml"));
            javafx.scene.Parent root = loader.load();
            AssignPlayersController controller = loader.getController();
            controller.setEntrainementId(entrainementSelectionne.getIdEnt());

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Assigner joueurs - Entraînement " + entrainementSelectionne.getIdEnt());
            stage.setScene(new javafx.scene.Scene(root));
            stage.initOwner(sceneManager.getPrimaryStage());
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (Exception ex) {
            ex.printStackTrace();
            afficherAlerte(Alert.AlertType.ERROR, "Erreur",
                    "Impossible d'ouvrir la fenêtre d'assignation: " + ex.getMessage());
        }
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}