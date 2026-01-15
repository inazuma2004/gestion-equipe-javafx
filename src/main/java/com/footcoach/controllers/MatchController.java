package com.footcoach.controllers;

import com.footcoach.models.Match;
import com.footcoach.services.MatchService;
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

/**
 * Contrôleur pour la gestion des Matchs
 */
public class MatchController {

    @FXML
    private TableView<Match> matchsTable;

    @FXML
    private TableColumn<Match, String> dateColumn;

    @FXML
    private TableColumn<Match, String> adversaireColumn;

    @FXML
    private TableColumn<Match, String> resultatColumn;

    @FXML
    private TableColumn<Match, String> statutColumn;

    @FXML
    private TextField adversaireField;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Spinner<Integer> scoreEquipeSpinner;

    @FXML
    private Spinner<Integer> scoreAdversaireSpinner;

    @FXML
    private Spinner<Integer> heureSpinner;

    @FXML
    private Spinner<Integer> minuteSpinner;

    @FXML
    private ComboBox<String> statutCombo;

    @FXML
    private Button creerButton;

    @FXML
    private Button enregistrerButton;

    @FXML
    private Button rafraichirButton;

    @FXML
    private Button supprimerButton;

    @FXML
    private Button modifierButton;

    @FXML
    private Button retourButton;

    private MatchService matchService;
    private SceneManager sceneManager;
    private Match matchSelectionne;

    @FXML
    private Label victoriesLabel;

    @FXML
    private Label defeatsLabel;

    @FXML
    private Label drawsLabel;

    @FXML
    private Label matchsJouesLabel;

    @FXML
    public void initialize() {
        this.matchService = new MatchService();
        this.sceneManager = SceneManager.getInstance();

        // Mettre à jour automatiquement les statuts des matchs basé sur la date
        matchService.mettreAJourStatutsMatchs();

        configurerTableau();
        configurerSpinners();

        // Configure hour/minute spinners for datetime input - must set ValueFactory for
        // spinners to work
        heureSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 15));
        minuteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));

        // use DB-canonical values so inserted values match MySQL enum
        statutCombo.setItems(FXCollections.observableArrayList(
                Constants.STATUT_MATCH_PREVU_DB,
                Constants.STATUT_MATCH_EN_COURS_DB,
                Constants.STATUT_MATCH_TERMINE_DB));

        // Disable status modification by user - handled automatically
        statutCombo.setDisable(true);

        creerButton.setOnAction(event -> handleCreer());
        modifierButton.setOnAction(event -> handleModifier());
        enregistrerButton.setOnAction(event -> handleEnregistrerResultat());
        supprimerButton.setOnAction(event -> handleSupprimer());
        creerButton.setOnAction(event -> handleCreer());
        modifierButton.setOnAction(event -> handleModifier());
        enregistrerButton.setOnAction(event -> handleEnregistrerResultat());
        supprimerButton.setOnAction(event -> handleSupprimer());
        retourButton.setOnAction(event -> sceneManager.showDashboard());
        if (rafraichirButton != null) {
            rafraichirButton.setOnAction(event -> {
                matchService.mettreAJourStatutsMatchs();
                chargerMatchs();
                updateStatsLabels();
            });
        }

        matchsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherDetailsMatch(newVal);
            }
        });

        chargerMatchs();
        updateStatsLabels();
    }

    /**
     * Met à jour les labels de statistiques dynamiques
     */
    private void updateStatsLabels() {
        var stats = matchService.calculerStatistiques();

        if (victoriesLabel != null) {
            victoriesLabel.setText(String.valueOf(stats.getOrDefault("victoires", 0)));
        }
        if (defeatsLabel != null) {
            defeatsLabel.setText(String.valueOf(stats.getOrDefault("defaites", 0)));
        }
        if (drawsLabel != null) {
            drawsLabel.setText(String.valueOf(stats.getOrDefault("nuls", 0)));
        }
        if (matchsJouesLabel != null) {
            matchsJouesLabel.setText(String.valueOf(stats.getOrDefault("matchsJoues", 0)));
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
        adversaireColumn.setCellValueFactory(new PropertyValueFactory<>("adversaire"));
        // Use explicit lambda to avoid reflection issues retrieving 'resultat'
        resultatColumn.setCellValueFactory(cell -> {
            var match = cell.getValue();
            String res = match != null ? match.getResultat() : "";
            return new javafx.beans.property.SimpleStringProperty(res);
        });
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
            // Configure table placeholder for empty tables
            matchsTable.setPlaceholder(new Label("Aucun match enregistré"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void afficherDetailsMatch(Match match) {
        matchSelectionne = match;
        adversaireField.setText(match.getAdversaire());
        // Split LocalDateTime into date and time components
        if (match.getDate() != null) {
            datePicker.setValue(match.getDate().toLocalDate());
            if (heureSpinner != null) {
                heureSpinner.getValueFactory().setValue(match.getDate().getHour());
            }
            if (minuteSpinner != null) {
                minuteSpinner.getValueFactory().setValue(match.getDate().getMinute());
            }
        } else {
            datePicker.setValue(null);
        }
        scoreEquipeSpinner.getValueFactory().setValue(match.getScoreEquipe());
        scoreAdversaireSpinner.getValueFactory().setValue(match.getScoreAdversaire());
        // Disable score modification if match is scheduled (planifié)
        boolean isPlanifie = Constants.STATUT_MATCH_PREVU_DB.equals(match.getStatut());
        scoreEquipeSpinner.setDisable(isPlanifie);
        scoreAdversaireSpinner.setDisable(isPlanifie);

        statutCombo.setValue(match.getStatut());
    }

    @FXML
    private void handleCreer() {
        try {
            if (adversaireField.getText().isEmpty() || datePicker.getValue() == null) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", "Remplissez tous les champs");
                return;
            }

            // Validation: la date ne peut pas être dans le passé
            if (datePicker.getValue().isBefore(LocalDate.now())) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", Constants.MSG_DATE_PAST_ERROR);
                return;
            }

            // Combine DatePicker + hour/minute spinners into LocalDateTime
            int heure = heureSpinner != null ? heureSpinner.getValue() : 15;
            int minute = minuteSpinner != null ? minuteSpinner.getValue() : 0;
            LocalDateTime dateTime = datePicker.getValue().atTime(heure, minute);

            // Validation: vérifier chevauchement de match
            if (!matchService.estCreneauDisponible(dateTime, null)) {
                afficherAlerte(Alert.AlertType.WARNING, "Conflit de planning",
                        "Un autre match est déjà programmé dans ce créneau (± 2 heures).\nVeuillez choisir une autre date ou heure.");
                return;
            }

            Match match = new Match();
            // id auto-généré par la base de données
            match.setAdversaire(adversaireField.getText());

            match.setDate(dateTime);
            // use DB-canonical statut - always planifié for new matches
            match.setStatut(Constants.STATUT_MATCH_PREVU_DB);

            // Déterminer id_coach si possible, sinon fallback à 1
            int coachId = 1;
            try {
                var utilisateur = new com.footcoach.services.AuthService().getUtilisateurConnecte();
                if (utilisateur != null && "COACH".equals(utilisateur.getRole()))
                    coachId = utilisateur.getIdPersonne();
            } catch (Exception ex) {
                // ignore and use default
            }
            match.setIdCoach(coachId);

            matchService.creerMatch(match);
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Match créé");
            effacerFormulaire();
            chargerMatchs();
            updateStatsLabels();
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

        if (Constants.STATUT_MATCH_PREVU_DB.equals(matchSelectionne.getStatut())) {
            afficherAlerte(Alert.AlertType.WARNING, "Opération impossible",
                    "Impossible d'enregistrer un résultat pour un match planifié.\n" +
                            "Attendez que le match soit en cours ou terminé.");
            return;
        }

        try {
            int scoreEquipe = scoreEquipeSpinner.getValue();
            int scoreAdversaire = scoreAdversaireSpinner.getValue();

            matchService.enregistrerResultat(matchSelectionne.getIdMatch(), scoreEquipe, scoreAdversaire);
            chargerMatchs();
            updateStatsLabels();
            var stats = matchService.calculerStatistiques();
            String summary = String.format("V: %d | N: %d | D: %d | Total: %d",
                    stats.getOrDefault("victoires", 0),
                    stats.getOrDefault("nuls", 0),
                    stats.getOrDefault("defaites", 0),
                    stats.getOrDefault("matchsJoues", 0));
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Résultat enregistré\n" + summary);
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
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmer la suppression");
        confirm.setContentText("Voulez-vous vraiment supprimer ce match ?");
        var res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            matchService.supprimerMatch(matchSelectionne.getIdMatch());
            afficherAlerte(Alert.AlertType.INFORMATION, "Suppression", "Match supprimé");
            effacerFormulaire();
            chargerMatchs();
            updateStatsLabels();
        }
    }

    private void effacerFormulaire() {
        adversaireField.clear();
        datePicker.setValue(null);
        matchSelectionne = null;
        matchsTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleModifier() {
        if (matchSelectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez un match à modifier");
            return;
        }

        try {
            if (adversaireField.getText().isEmpty() || datePicker.getValue() == null) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", "Remplissez tous les champs");
                return;
            }

            // Validation: la date ne peut pas être dans le passé pour un match planifié
            if (Constants.STATUT_MATCH_PREVU_DB.equals(matchSelectionne.getStatut())
                    && datePicker.getValue().isBefore(LocalDate.now())) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", Constants.MSG_DATE_PAST_ERROR);
                return;
            }

            // Combine DatePicker + hour/minute spinners into LocalDateTime
            int heure = heureSpinner != null ? heureSpinner.getValue() : 15;
            int minute = minuteSpinner != null ? minuteSpinner.getValue() : 0;
            LocalDateTime dateTime = datePicker.getValue().atTime(heure, minute);

            // Validation: vérifier chevauchement de match (en excluant le match courant)
            if (!matchService.estCreneauDisponible(dateTime, matchSelectionne.getIdMatch())) {
                afficherAlerte(Alert.AlertType.WARNING, "Conflit de planning",
                        "Un autre match est déjà programmé dans ce créneau (± 2 heures).\nVeuillez choisir une autre date ou heure.");
                return;
            }

            matchSelectionne.setAdversaire(adversaireField.getText());
            matchSelectionne.setDate(dateTime);

            // Only update score if not planifié
            if (!Constants.STATUT_MATCH_PREVU_DB.equals(matchSelectionne.getStatut())) {
                matchSelectionne.setScoreEquipe(scoreEquipeSpinner.getValue());
                matchSelectionne.setScoreAdversaire(scoreAdversaireSpinner.getValue());
            } else {
                // Determine if we should reset score or keep it - usually planifié means 0-0
                // We'll keep existing values implicitly if we don't set them,
                // but if the UI Spinner was disabled/reset, we might want to enforce 0-0 ?
                // For now, adhering to instruction: score must be 0-0 for planifié.
                matchSelectionne.setScoreEquipe(0);
                matchSelectionne.setScoreAdversaire(0);
            }

            // Status is managed automatically or via finishing the match with results
            // Removed manual status update from combo box

            // Determine coach id if possible (keep existing otherwise)
            try {
                var utilisateur = new com.footcoach.services.AuthService().getUtilisateurConnecte();
                if (utilisateur != null && "COACH".equals(utilisateur.getRole())) {
                    matchSelectionne.setIdCoach(utilisateur.getIdPersonne());
                }
            } catch (Exception ex) {
                // ignore
            }

            matchService.modifierMatch(matchSelectionne);
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Match modifié");
            chargerMatchs();
            updateStatsLabels();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}