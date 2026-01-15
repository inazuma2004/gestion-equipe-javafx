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
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
// import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Contrôleur pour la gestion des Blessures
 */
public class BlessureController {

    @FXML
    private TableView<Blessure> blessuresTable;

    @FXML
    private TableColumn<Blessure, Integer> joueurIdColumn;

    @FXML
    private TableColumn<Blessure, String> typeColumn;

    @FXML
    private TableColumn<Blessure, String> dateRetourColumn;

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
    private Spinner<Integer> heureRetourSpinner;

    @FXML
    private Spinner<Integer> minuteRetourSpinner;

    @FXML
    private Spinner<Integer> graviteSpinner;

    @FXML
    private Button enregistrerButton;

    @FXML
    private Button enregistrerRetourButton;

    @FXML
    private Button supprimerButton;

    @FXML
    private Button retourButton;

    @FXML
    private Button historiqueButton;

    @FXML
    private Button rafraichirButton;

    private BlessureService blessureService;
    private JoueurService joueurService;
    private com.footcoach.services.AuthService authService;
    private SceneManager sceneManager;
    private Blessure blessureSelectionnee;
    private boolean affichageHistorique = false;

    @FXML
    private Label blessuresActuellesLabel;

    @FXML
    private Label joueursIndisponiblesLabel;

    @FXML
    private Label gueriesLabel;

    @FXML
    public void initialize() {
        this.blessureService = new BlessureService();
        this.joueurService = new JoueurService();
        this.authService = new com.footcoach.services.AuthService();
        this.sceneManager = SceneManager.getInstance();

        // Auto-guérir les blessures dont la date de retour est passée
        blessureService.mettreAJourStatutsBlessures();

        configurerTableau();
        configurerComboBoxes();

        graviteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5, 2));

        // Configure hour/minute spinners for datetime input - must set ValueFactory for
        // spinners to work
        heureRetourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 12));
        minuteRetourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));

        enregistrerButton.setOnAction(event -> handleEnregistrer());
        enregistrerRetourButton.setOnAction(event -> handleEnregistrerRetour());
        if (historiqueButton != null) {
            historiqueButton.setOnAction(event -> handleHistorique());
        }
        supprimerButton.setOnAction(event -> handleSupprimer());
        supprimerButton.setOnAction(event -> handleSupprimer());
        retourButton.setOnAction(event -> sceneManager.showDashboard());
        if (rafraichirButton != null) {
            rafraichirButton.setOnAction(event -> {
                blessureService.mettreAJourStatutsBlessures();
                if (affichageHistorique) {
                    try {
                        var blessures = blessureService.obtenirToutesBlessures();
                        blessuresTable.setItems(FXCollections.observableArrayList(blessures));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    chargerBlessures();
                }
                updateStatsLabels();
            });
        }

        blessuresTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                afficherDetailsBlessure(newVal);
            }
        });

        // Configure table placeholder for empty tables
        blessuresTable.setPlaceholder(new Label("Aucune blessure enregistrée"));

        chargerBlessures();
        updateStatsLabels();
    }

    private void handleHistorique() {
        affichageHistorique = !affichageHistorique;
        if (affichageHistorique) {
            historiqueButton.setText("Masquer Historique");
            historiqueButton.getStyleClass().remove("btn-info");
            historiqueButton.getStyleClass().add("btn-secondary");

            // Charger TOUTES les blessures
            try {
                var blessures = blessureService.obtenirToutesBlessures();
                blessuresTable.setItems(FXCollections.observableArrayList(blessures));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            historiqueButton.setText("📜 Historique");
            historiqueButton.getStyleClass().remove("btn-secondary");
            historiqueButton.getStyleClass().add("btn-info");

            // Recharger seulement les blessures actives
            chargerBlessures();
        }
    }

    /**
     * Met à jour les labels de statistiques
     */
    private void updateStatsLabels() {
        var compteurs = blessureService.getCompteursBlessures();

        if (blessuresActuellesLabel != null) {
            blessuresActuellesLabel.setText(String.valueOf(compteurs.getOrDefault("actives", 0)));
        }
        if (joueursIndisponiblesLabel != null) {
            joueursIndisponiblesLabel.setText(String.valueOf(compteurs.getOrDefault("actives", 0)));
        }
        if (gueriesLabel != null) {
            gueriesLabel.setText(String.valueOf(compteurs.getOrDefault("gueries", 0)));
        }
    }

    private void configurerTableau() {
        joueurIdColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getIdJoueur()));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        // Format LocalDateTime for display in table
        dateRetourColumn.setCellValueFactory(cellData -> {
            LocalDateTime dt = cellData.getValue().getDateRetour();
            if (dt != null) {
                return new SimpleStringProperty(dt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            }
            return new SimpleStringProperty("");
        });
        statutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }

    private void configurerComboBoxes() {
        // Charger uniquement les joueurs qui n'ont PAS de blessure active
        var joueursNonBlesses = blessureService.obtenirJoueursNonBlesses();
        joueurCombo.setItems(FXCollections.observableArrayList(joueursNonBlesses));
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
            // Rafraîchir le combo des joueurs pour exclure les joueurs nouvellement blessés
            rafraichirComboJoueurs();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Rafraîchit la liste des joueurs dans le ComboBox (exclut les joueurs blessés)
     */
    private void rafraichirComboJoueurs() {
        var joueursNonBlesses = blessureService.obtenirJoueursNonBlesses();
        joueurCombo.setItems(FXCollections.observableArrayList(joueursNonBlesses));
        joueurCombo.setValue(null);
    }

    private void afficherDetailsBlessure(Blessure blessure) {
        blessureSelectionnee = blessure;
        // Set joueurCombo by matching id (DAO returns id_joueur but not full Joueur
        // object)
        if (blessure.getIdJoueur() > 0) {
            var joueurs = joueurService.obtenirTousLesJoueurs();
            for (Joueur j : joueurs) {
                if (j.getIdJoueur() == blessure.getIdJoueur()) {
                    joueurCombo.setValue(j);
                    break;
                }
            }
        }
        typeCombo.setValue(blessure.getType());
        // Split LocalDateTime into date and time components for form display
        if (blessure.getDateRetour() != null) {
            dateRetourPicker.setValue(blessure.getDateRetour().toLocalDate());
            if (heureRetourSpinner != null) {
                heureRetourSpinner.getValueFactory().setValue(blessure.getDateRetour().getHour());
            }
            if (minuteRetourSpinner != null) {
                minuteRetourSpinner.getValueFactory().setValue(blessure.getDateRetour().getMinute());
            }
        } else {
            dateRetourPicker.setValue(null);
        }
        graviteSpinner.getValueFactory().setValue(2);
    }

    @FXML
    private void handleEnregistrer() {
        try {
            // RBAC Check: Coach cannot manage injuries
            if (authService.isCoach()) {
                afficherAlerte(Alert.AlertType.WARNING, "Accès Refusé",
                        "Les coachs ne peuvent que consulter les blessures.");
                return;
            }

            if (joueurCombo.getValue() == null || typeCombo.getValue() == null) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", "Remplissez tous les champs");
                return;
            }

            // Validation: la date de retour ne peut pas être dans le passé
            if (dateRetourPicker.getValue() != null
                    && dateRetourPicker.getValue().isBefore(java.time.LocalDate.now())) {
                afficherAlerte(Alert.AlertType.WARNING, "Validation", Constants.MSG_DATE_RETOUR_PAST_ERROR);
                return;
            }

            Blessure blessure = new Blessure();
            // Use new schema: store player id and dateRetour
            blessure.setIdJoueur(joueurCombo.getValue().getIdJoueur());
            blessure.setType(typeCombo.getValue());
            // Combine DatePicker + hour/minute spinners into LocalDateTime
            if (dateRetourPicker.getValue() != null) {
                int heure = heureRetourSpinner != null ? heureRetourSpinner.getValue() : 12;
                int minute = minuteRetourSpinner != null ? minuteRetourSpinner.getValue() : 0;
                LocalDateTime dateTimeRetour = dateRetourPicker.getValue().atTime(heure, minute);
                blessure.setDateRetour(dateTimeRetour);
            }
            // use DB-canonical statut value
            blessure.setStatut(Constants.STATUT_BLESSURE_ACTIVE_DB);
            // set id_staff only if the connected user is a staff member
            try {
                var utilisateur = new com.footcoach.services.AuthService().getUtilisateurConnecte();
                if (utilisateur != null && "STAFF".equals(utilisateur.getRole())) {
                    // personne.id_personne maps to staff.id_staff in this schema
                    blessure.setIdStaff(utilisateur.getIdPersonne());
                } else {
                    blessure.setIdStaff(0); // leave NULL in DB
                }
            } catch (Exception ex) {
                blessure.setIdStaff(0);
            }

            boolean ok = blessureService.enregistrerBlessure(blessure);
            if (ok) {
                afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Blessure enregistrée");
                effacerFormulaire();
                chargerBlessures();
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur",
                        "Impossible d'enregistrer la blessure (vérifiez les champs)");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleEnregistrerRetour() {
        if (authService.isCoach()) {
            afficherAlerte(Alert.AlertType.WARNING, "Accès Refusé",
                    "Les coachs ne peuvent que consulter les blessures.");
            return;
        }

        if (blessureSelectionnee == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez une blessure");
            return;
        }

        try {
            blessureService.enregistrerRetour(blessureSelectionnee.getIdBles(), LocalDateTime.now());
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Retour enregistré");
            chargerBlessures();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSupprimer() {
        if (authService.isCoach()) {
            afficherAlerte(Alert.AlertType.WARNING, "Accès Refusé",
                    "Les coachs ne peuvent que consulter les blessures.");
            return;
        }

        if (blessureSelectionnee == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Sélectionnez une blessure");
            return;
        }

        blessureService.supprimerBlessure(blessureSelectionnee.getIdBles());
        effacerFormulaire();
        chargerBlessures();
    }

    private void effacerFormulaire() {
        joueurCombo.setValue(null);
        typeCombo.setValue(null);
        dateRetourPicker.setValue(null);
        // description not stored in schema
        blessureSelectionnee = null;
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}