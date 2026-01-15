package com.footcoach.controllers;

import com.footcoach.models.Joueur;
import com.footcoach.services.JoueurService;
import com.footcoach.utils.Constants;
import com.footcoach.utils.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.stream.Collectors;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;
import java.util.logging.Logger;

/**
 * Contrôleur pour la gestion des Joueurs
 * CRUD complet + recherche et filtrage
 */
public class JoueurController {

    private static final Logger LOGGER = Logger.getLogger(JoueurController.class.getName());

    @FXML
    private TableView<Joueur> joueursTable; // Field Players
    @FXML
    private TableView<Joueur> gardiensTable;
    @FXML
    private Label joueursLabel;
    @FXML
    private Label gardiensLabel;

    @FXML
    private TableColumn<Joueur, String> nomColumn;

    @FXML
    private TableColumn<Joueur, String> prenomColumn;

    @FXML
    private TableColumn<Joueur, Integer> ageColumn;

    @FXML
    private TableColumn<Joueur, Integer> numeroColumn;

    @FXML
    private TableColumn<Joueur, String> posteColumn;

    @FXML
    private TableColumn<Joueur, String> statutColumn;

    @FXML
    private TableColumn<Joueur, Double> formeColumn;

    @FXML
    private TableColumn<Joueur, Integer> butsColumn;

    @FXML
    private TableColumn<Joueur, Integer> passesColumn;

    // Goalkeeper columns
    @FXML
    private TableColumn<Joueur, String> gNomColumn;
    @FXML
    private TableColumn<Joueur, String> gPrenomColumn;
    @FXML
    private TableColumn<Joueur, Integer> gAgeColumn;
    @FXML
    private TableColumn<Joueur, Integer> gNumeroColumn;
    @FXML
    private TableColumn<Joueur, Double> gFormeColumn;
    @FXML
    private TableColumn<Joueur, String> gStatutColumn;
    @FXML
    private TableColumn<Joueur, Integer> cleanSheetsColumn;
    @FXML
    private TableColumn<Joueur, Integer> savesColumn;
    @FXML
    private TableColumn<Joueur, Integer> gMinutesColumn;

    // Stats modification inputs
    @FXML
    private Spinner<Integer> butsSpinner;
    @FXML
    private Spinner<Integer> passesSpinner;
    @FXML
    private Spinner<Integer> cleanSheetsSpinner;
    @FXML
    private Spinner<Integer> savesSpinner;
    @FXML
    private Spinner<Integer> minutesSpinner;
    @FXML
    private TextField formeField; // Read-only
    @FXML
    private Button viderButton;
    @FXML
    private Button saveStatsButton;

    @FXML
    private TextField nomField;

    @FXML
    private TextField prenomField;

    @FXML
    private Spinner<Integer> ageSpinner;

    @FXML
    private ComboBox<String> posteCombo;

    @FXML
    private ComboBox<String> posteFormCombo;

    @FXML
    private Spinner<Integer> numeroSpinner;

    @FXML
    private ComboBox<String> statutCombo;

    @FXML
    private ComboBox<String> statutFormCombo;

    @FXML
    private Button ajouterButton;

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
    private Joueur joueurSelectionne;

    // ========== INITIALISATION ==========

    @FXML
    public void initialize() {
        this.joueurService = new JoueurService();
        this.sceneManager = SceneManager.getInstance();

        configurerTableaux();
        configurerInputs();

        // Ajouter les écouteurs des boutons
        if (ajouterButton != null)
            ajouterButton.setOnAction(event -> handleCreer());
        if (modifierButton != null)
            modifierButton.setOnAction(event -> handleModifier());
        if (supprimerButton != null)
            supprimerButton.setOnAction(event -> handleSupprimer());
        if (rafraichirButton != null)
            rafraichirButton.setOnAction(event -> chargerJoueurs());
        if (retourButton != null && sceneManager != null)
            retourButton.setOnAction(event -> sceneManager.showDashboard());
        if (viderButton != null)
            viderButton.setOnAction(event -> effacerFormulaire());
        if (saveStatsButton != null)
            saveStatsButton.setOnAction(event -> handleUpdateStats());

        if (searchField != null)
            searchField.textProperty().addListener((obs, oldVal, newVal) -> filtrerTableau());

        // Listeners selection
        if (joueursTable != null) {
            joueursTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
                if (n != null) {
                    if (gardiensTable != null)
                        gardiensTable.getSelectionModel().clearSelection();
                    afficherDetailsJoueur(n);
                }
            });
        }
        if (gardiensTable != null) {
            gardiensTable.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
                if (n != null) {
                    if (joueursTable != null)
                        joueursTable.getSelectionModel().clearSelection();
                    afficherDetailsJoueur(n);
                }
            });
        }

        chargerJoueurs();
    }

    private void configurerInputs() {
        // Postes
        // Removed posteCombo filter logic as per request

        if (posteFormCombo != null) {
            posteFormCombo.setItems(FXCollections.observableArrayList(Constants.POSTES));
            posteFormCombo.valueProperty().addListener((obs, oldVal, val) -> updateStatsVisibility(val));
        }

        // Statuts
        // Removed statutCombo filter logic as per request

        if (statutFormCombo != null)
            statutFormCombo.setItems(FXCollections.observableArrayList(Constants.STATUT_DISPONIBLE,
                    Constants.STATUT_BLESSE, Constants.STATUT_SUSPENDU));

        // Spinners
        if (ageSpinner != null)
            ageSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(Constants.AGE_MIN_JOUEUR,
                    Constants.AGE_MAX_JOUEUR, 25));
        if (numeroSpinner != null)
            numeroSpinner.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(Constants.NUMERO_MIN, Constants.NUMERO_MAX, 1));

        // Stats inputs
        configureStatSpinner(butsSpinner);
        configureStatSpinner(passesSpinner);
        configureStatSpinner(cleanSheetsSpinner);
        configureStatSpinner(savesSpinner);
        // Removed minutesSpinner config
    }

    private void configureStatSpinner(Spinner<Integer> spinner) {
        if (spinner != null) {
            spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 1000, 0));
            spinner.setEditable(true);
            // Add listener to auto-calculate form visual preview if we wanted to (omitted
            // for brevity, done on save)
        }
    }

    private void updateStatsVisibility(String poste) {
        boolean isGardien = "Gardien".equalsIgnoreCase(poste);

        // Show CS/Saves for Gardien, Buts/Passes for field players
        if (cleanSheetsSpinner != null && cleanSheetsSpinner.getParent() != null)
            cleanSheetsSpinner.getParent().setVisible(isGardien);
        if (savesSpinner != null && savesSpinner.getParent() != null)
            savesSpinner.getParent().setVisible(isGardien);
        if (butsSpinner != null && butsSpinner.getParent() != null)
            butsSpinner.getParent().setVisible(!isGardien);
        if (passesSpinner != null && passesSpinner.getParent() != null)
            passesSpinner.getParent().setVisible(!isGardien);
    }

    /**
     * Configure les colonnes du tableau
     */
    private void configurerTableaux() {
        // Field Players Table
        setupColumns(nomColumn, prenomColumn, numeroColumn, ageColumn, posteColumn, formeColumn, statutColumn);
        if (butsColumn != null)
            butsColumn.setCellValueFactory(new PropertyValueFactory<>("buts"));
        if (passesColumn != null)
            passesColumn.setCellValueFactory(new PropertyValueFactory<>("passes"));

        // Goalkeepers Table
        setupColumns(gNomColumn, gPrenomColumn, gNumeroColumn, gAgeColumn, null, gFormeColumn, gStatutColumn);
        if (cleanSheetsColumn != null)
            cleanSheetsColumn.setCellValueFactory(new PropertyValueFactory<>("cleanSheets"));
        if (savesColumn != null)
            savesColumn.setCellValueFactory(new PropertyValueFactory<>("saves"));
        if (gMinutesColumn != null)
            gMinutesColumn.setCellValueFactory(new PropertyValueFactory<>("minutesJouees"));
    }

    private void setupColumns(TableColumn<Joueur, String> nom, TableColumn<Joueur, String> prenom,
            TableColumn<Joueur, Integer> num, TableColumn<Joueur, Integer> age,
            TableColumn<Joueur, String> poste, TableColumn<Joueur, Double> forme,
            TableColumn<Joueur, String> statut) {
        if (nom != null)
            nom.setCellValueFactory(new PropertyValueFactory<>("nomComplet"));
        if (prenom != null)
            prenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        if (num != null)
            num.setCellValueFactory(new PropertyValueFactory<>("numero"));
        if (age != null)
            age.setCellValueFactory(new PropertyValueFactory<>("age"));
        if (poste != null)
            poste.setCellValueFactory(new PropertyValueFactory<>("poste"));
        if (forme != null)
            forme.setCellValueFactory(new PropertyValueFactory<>("forme"));
        if (statut != null) {
            statut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        }
    }

    /**
     * Charge les joueurs depuis la base de données
     */
    private void chargerJoueurs() {
        try {
            var joueurs = joueurService.obtenirTousLesJoueurs();
            recalculerMinutes(joueurs);
            remplirTableaux(joueurs);
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de charger les joueurs");
            e.printStackTrace();
        }
    }

    private void recalculerMinutes(java.util.List<Joueur> joueurs) {
        try {
            var matchs = new com.footcoach.services.MatchService().obtenirTousLesMatchs();
            var now = java.time.LocalDateTime.now();

            for (Joueur j : joueurs) {
                int totalMinutes = 0;
                for (var m : matchs) {
                    // Only count matches after player creation
                    if (j.getDateCreation() != null && m.getDate() != null
                            && m.getDate().isBefore(j.getDateCreation())) {
                        continue;
                    }

                    // Logic: Terminé = 90min, En cours = calc, Planifié = 0
                    if (Constants.STATUT_MATCH_TERMINE_DB.equals(m.getStatut())) {
                        totalMinutes += 90;
                    } else if (Constants.STATUT_MATCH_EN_COURS_DB.equals(m.getStatut()) && m.getDate() != null) {
                        long minutes = java.time.Duration.between(m.getDate(), now).toMinutes();
                        if (minutes > 0)
                            totalMinutes += Math.min(minutes, 90); // Cap at 90
                    }
                }
                j.setMinutesJouees(totalMinutes);
                j.recalculerFormeAuto(); // Ensure form is up to date with new minutes
            }
        } catch (Exception e) {
            e.printStackTrace(); // Non-blocking
        }
    }

    private void remplirTableaux(java.util.List<Joueur> joueurs) {
        var gardiens = joueurs.stream()
                .filter(j -> "Gardien".equalsIgnoreCase(j.getPoste()))
                .collect(Collectors.toList());
        var joueursChamp = joueurs.stream()
                .filter(j -> !"Gardien".equalsIgnoreCase(j.getPoste()))
                .collect(Collectors.toList());

        if (joueursTable != null)
            joueursTable.setItems(FXCollections.observableArrayList(joueursChamp));
        if (gardiensTable != null)
            gardiensTable.setItems(FXCollections.observableArrayList(gardiens));

        if (joueursTable != null)
            joueursTable.setPlaceholder(new Label("Aucun joueur de champ"));
        if (gardiensTable != null)
            gardiensTable.setPlaceholder(new Label("Aucun gardien"));

        if (joueursLabel != null)
            joueursLabel.setText(joueursChamp.size() + " joueur(s)");
        if (gardiensLabel != null)
            gardiensLabel.setText(gardiens.size() + " gardien(s)");

        LOGGER.info("✓ Chargé: " + joueursChamp.size() + " Joueurs, " + gardiens.size() + " Gardiens");
    }

    /**
     * Filtre le tableau selon le critère de recherche
     */
    /**
     * Filtre le tableau selon tous les critères
     */
    private void filtrerTableau() {
        try {
            var all = joueurService.obtenirTousLesJoueurs();
            // We should ensure minutes are recalculated even on filter if we want real-time
            // accuracy,
            // but for performance maybe stick to cached/previously calculated.
            // Recalculating here for safety:
            recalculerMinutes(all);

            String search = (searchField != null) ? searchField.getText() : "";

            // Only search text filtering remaning
            var filteredStream = all.stream();

            // 1. Filter by Search Text
            if (search != null && !search.isEmpty()) {
                String s = search.toLowerCase();
                filteredStream = filteredStream
                        .filter(j -> (j.getNom() != null && j.getNom().toLowerCase().contains(s)) ||
                                (j.getPrenom() != null && j.getPrenom().toLowerCase().contains(s)) ||
                                String.valueOf(j.getNumero()).contains(s));
            }

            var result = filteredStream.collect(Collectors.toList());
            remplirTableaux(result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche les détails d'un joueur sélectionné
     */
    private void afficherDetailsJoueur(Joueur joueur) {
        this.joueurSelectionne = joueur;
        if (nomField != null)
            nomField.setText(joueur.getNom());
        if (prenomField != null)
            prenomField.setText(joueur.getPrenom());
        if (ageSpinner != null)
            ageSpinner.getValueFactory().setValue(joueur.getAge());
        if (posteFormCombo != null)
            posteFormCombo.setValue(joueur.getPoste());
        else if (posteCombo != null)
            posteCombo.setValue(joueur.getPoste());

        if (numeroSpinner != null)
            numeroSpinner.getValueFactory().setValue(joueur.getNumero());

        // Statut
        if (statutFormCombo != null) {
            statutFormCombo.setValue(joueur.getStatut());
            // Disable if injured
            boolean isBlesse = Constants.STATUT_BLESSE.equals(joueur.getStatut());
            statutFormCombo.setDisable(isBlesse);
        } else if (statutCombo != null) {
            statutCombo.setValue(joueur.getStatut());
            boolean isBlesse = Constants.STATUT_BLESSE.equals(joueur.getStatut());
            statutCombo.setDisable(isBlesse);
        }

        // Stats
        if (butsSpinner != null)
            butsSpinner.getValueFactory().setValue(joueur.getButs());
        if (passesSpinner != null)
            passesSpinner.getValueFactory().setValue(joueur.getPasses());
        // Minutes removed from UI
        if (cleanSheetsSpinner != null)
            cleanSheetsSpinner.getValueFactory().setValue(joueur.getCleanSheets());
        if (savesSpinner != null)
            savesSpinner.getValueFactory().setValue(joueur.getSaves());
        if (formeField != null)
            formeField.setText(String.format("%.2f/10", joueur.getForme()));

        updateStatsVisibility(joueur.getPoste());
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
            joueur.setNom(nomField.getText());
            joueur.setPrenom(prenomField.getText());
            joueur.setAge(parseSpinnerValue(ageSpinner));
            // prefer form combo if present
            joueur.setPoste(posteFormCombo != null && posteFormCombo.getValue() != null ? posteFormCombo.getValue()
                    : "Attaquant");
            joueur.setNumero(parseSpinnerValue(numeroSpinner));
            joueur.setStatut(statutFormCombo != null && statutFormCombo.getValue() != null ? statutFormCombo.getValue()
                    : Constants.STATUT_DISPONIBLE);

            // Stats initiales
            joueur.setButs(parseSpinnerValue(butsSpinner));
            joueur.setPasses(parseSpinnerValue(passesSpinner));
            joueur.setCleanSheets(parseSpinnerValue(cleanSheetsSpinner));
            joueur.setSaves(parseSpinnerValue(savesSpinner));

            joueur.setMinutesJouees(0);

            // Auto-calculate form
            joueur.recalculerFormeAuto();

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
     * Helper robust pour lire la valeur d'un spinner
     * Force le commit de l'éditeur vers la valueFactory
     */
    private int parseSpinnerValue(Spinner<Integer> spinner) {
        if (spinner == null)
            return 0;

        try {
            spinner.commitValue();
        } catch (Exception e) {
            // ignore
        }
        return spinner.getValue() != null ? spinner.getValue() : 0;
    }

    /**
     * Modifie le joueur sélectionné
     */
    @FXML
    private void handleModifier() {
        if (joueurSelectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner un joueur");
            return;
        }

        try {
            // Update TextFields
            if (nomField != null)
                joueurSelectionne.setNom(nomField.getText());
            if (prenomField != null)
                joueurSelectionne.setPrenom(prenomField.getText());

            // Numeric Fields
            joueurSelectionne.setAge(parseSpinnerValue(ageSpinner));
            joueurSelectionne.setNumero(parseSpinnerValue(numeroSpinner));

            // Poste
            String newPoste = joueurSelectionne.getPoste();
            if (posteFormCombo != null && posteFormCombo.getValue() != null) {
                newPoste = posteFormCombo.getValue();
            }
            joueurSelectionne.setPoste(newPoste);

            // Statut - Prevent changing status manually if player is injured
            if (Constants.STATUT_BLESSE.equals(joueurSelectionne.getStatut())) {
                // Ignore UI status change, enforce 'Blessé'
                // User must go through Blessure view to heal player
                // (Optional: Show alert if user tried to change it, but disabling the combo is
                // usually enough)
            } else {
                if (statutFormCombo != null)
                    joueurSelectionne.setStatut(statutFormCombo.getValue());
            }

            // --- Stats removed from here, moved to dedicated button ---

            joueurService.modifierJoueur(joueurSelectionne);

            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Info de base modifiée (Stats inchangées)");
            // Do NOT clear form here to allow user to edit stats right after
            chargerJoueurs();
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de modifier le joueur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Modifie UNIQUEMENT les statistiques - VERSION FINALE
     * IMPORTANT: Only reads spinners that are VISIBLE for the current player type
     */
    @FXML
    private void handleUpdateStats() {
        LOGGER.info("========== DÉBUT handleUpdateStats ==========");

        if (joueurSelectionne == null) {
            LOGGER.warning("ERROR: joueurSelectionne is NULL!");
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner un joueur");
            return;
        }

        String poste = joueurSelectionne.getPoste();
        boolean isGardien = "Gardien".equalsIgnoreCase(poste != null ? poste.trim() : "");

        LOGGER.info(
                "Joueur: " + joueurSelectionne.getNomComplet() + " | Poste: " + poste + " | isGardien: " + isGardien);

        try {
            if (isGardien) {
                // GARDIEN: Only update CleanSheets and Saves (these spinners are VISIBLE)
                int newCS = readSpinnerText(cleanSheetsSpinner, "cleanSheetsSpinner");
                int newSaves = readSpinnerText(savesSpinner, "savesSpinner");

                LOGGER.info("GARDIEN - Avant: CS=" + joueurSelectionne.getCleanSheets() + ", Saves="
                        + joueurSelectionne.getSaves());
                LOGGER.info("GARDIEN - Nouvelles valeurs: CS=" + newCS + ", Saves=" + newSaves);

                joueurSelectionne.setCleanSheets(newCS);
                joueurSelectionne.setSaves(newSaves);

                LOGGER.info("GARDIEN - Après setters: CS=" + joueurSelectionne.getCleanSheets() + ", Saves="
                        + joueurSelectionne.getSaves());

            } else {
                // JOUEUR DE CHAMP: Only update Buts and Passes (these spinners are VISIBLE)
                int newButs = readSpinnerText(butsSpinner, "butsSpinner");
                int newPasses = readSpinnerText(passesSpinner, "passesSpinner");

                LOGGER.info("JOUEUR - Avant: Buts=" + joueurSelectionne.getButs() + ", Passes="
                        + joueurSelectionne.getPasses());
                LOGGER.info("JOUEUR - Nouvelles valeurs: Buts=" + newButs + ", Passes=" + newPasses);

                joueurSelectionne.setButs(newButs);
                joueurSelectionne.setPasses(newPasses);

                LOGGER.info("JOUEUR - Après setters: Buts=" + joueurSelectionne.getButs() + ", Passes="
                        + joueurSelectionne.getPasses());
            }

            joueurSelectionne.recalculerFormeAuto();
            LOGGER.info("Forme recalculée: " + joueurSelectionne.getForme());

            LOGGER.info(">>> Appel joueurService.modifierJoueur() >>>");
            joueurService.modifierJoueur(joueurSelectionne);
            LOGGER.info("<<< Retour de joueurService.modifierJoueur() <<<");

            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Statistiques mises à jour!");
            chargerJoueurs();

            LOGGER.info("========== FIN handleUpdateStats (SUCCESS) ==========");

        } catch (Exception e) {
            LOGGER.severe("EXCEPTION: " + e.getMessage());
            e.printStackTrace();
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Erreur: " + e.getMessage());
        }
    }

    /**
     * Lit la valeur d'un spinner de manière fiable
     * Utilise commitValue() pour forcer la synchronisation du texte avec la
     * valueFactory
     */
    private int readSpinnerText(Spinner<Integer> spinner, String spinnerName) {
        if (spinner == null) {
            LOGGER.warning("  [" + spinnerName + "] is NULL, returning 0");
            return 0;
        }

        // Force commit the editor text to the valueFactory
        try {
            spinner.commitValue();
        } catch (Exception e) {
            LOGGER.warning("  [" + spinnerName + "] commitValue failed: " + e.getMessage());
        }

        // Now read from valueFactory which should have the committed value
        Integer value = spinner.getValue();
        LOGGER.info("  [" + spinnerName + "] value after commit: " + value);

        return value != null ? value : 0;
    }

    /**
     * Supprime le joueur sélectionné
     */
    @FXML
    private void handleSupprimer() {
        if (joueurSelectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner un joueur");
            return;
        }

        Optional<ButtonType> resultat = afficherConfirmation("Confirmation",
                "Êtes-vous sûr de vouloir supprimer ce joueur?");

        if (resultat.isPresent() && resultat.get() == ButtonType.OK) {
            try {
                joueurService.supprimerJoueur(joueurSelectionne.getIdJoueur());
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
        boolean nomOk = nomField != null && nomField.getText() != null && !nomField.getText().isEmpty();
        boolean prenomOk = prenomField != null && prenomField.getText() != null && !prenomField.getText().isEmpty();
        boolean posteOk = (posteCombo != null && posteCombo.getValue() != null)
                || (posteFormCombo != null && posteFormCombo.getValue() != null);
        return nomOk && prenomOk && posteOk;
    }

    /**
     * Efface les champs du formulaire
     */
    private void effacerFormulaire() {
        nomField.clear();
        prenomField.clear();
        ageSpinner.getValueFactory().setValue(25);
        if (posteCombo != null)
            posteCombo.setValue(null);
        if (posteFormCombo != null)
            posteFormCombo.setValue(null);
        numeroSpinner.getValueFactory().setValue(1);
        if (butsSpinner != null)
            butsSpinner.getValueFactory().setValue(0);
        if (passesSpinner != null)
            passesSpinner.getValueFactory().setValue(0);
        if (minutesSpinner != null)
            minutesSpinner.getValueFactory().setValue(0);
        if (cleanSheetsSpinner != null)
            cleanSheetsSpinner.getValueFactory().setValue(0);
        if (savesSpinner != null)
            savesSpinner.getValueFactory().setValue(0);
        if (formeField != null)
            formeField.clear();

        if (statutCombo != null)
            statutCombo.setValue(Constants.STATUT_DISPONIBLE);
        joueurSelectionne = null;
        if (joueursTable != null)
            joueursTable.getSelectionModel().clearSelection();
        if (gardiensTable != null)
            gardiensTable.getSelectionModel().clearSelection();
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