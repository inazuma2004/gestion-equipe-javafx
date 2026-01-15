package com.footcoach.controllers;

import com.footcoach.dao.EntrainementJoueurAssignmentDAO;
import com.footcoach.dao.JoueurDAO;
import com.footcoach.models.EntrainementJoueurAssignment;
import com.footcoach.models.Joueur;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssignPlayersController {

    public static class Row {
        public final Joueur joueur;
        public final SimpleBooleanProperty present = new SimpleBooleanProperty(false);
        public final SimpleStringProperty note = new SimpleStringProperty("");

        public Row(Joueur j) {
            this.joueur = j;
        }
    }

    @FXML
    private TableView<Row> playersTable;
    @FXML
    private TableColumn<Row, Boolean> presentCol;
    @FXML
    private TableColumn<Row, String> numeroCol;
    @FXML
    private TableColumn<Row, String> nomCol;
    @FXML
    private TableColumn<Row, String> prenomCol;
    @FXML
    private TableColumn<Row, String> noteCol;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;

    private final JoueurDAO joueurDAO = new JoueurDAO();
    private final EntrainementJoueurAssignmentDAO assignmentDAO = new EntrainementJoueurAssignmentDAO();
    private final ObservableList<Row> rows = FXCollections.observableArrayList();
    private int idEnt;

    @FXML
    public void initialize() {
        playersTable.setEditable(true);
        presentCol.setCellValueFactory(cell -> cell.getValue().present);
        // Use CheckBoxTableCell factory correctly
        presentCol.setCellFactory(CheckBoxTableCell.forTableColumn(presentCol));
        presentCol.setEditable(true);

        numeroCol.setCellValueFactory(
                cell -> new SimpleStringProperty(String.valueOf(cell.getValue().joueur.getNumero())));
        nomCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().joueur.getNom()));
        prenomCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().joueur.getPrenom()));

        noteCol.setCellValueFactory(cell -> cell.getValue().note);
        noteCol.setCellFactory(column -> new TableCell<Row, String>() {
            private TextField tf;
            private Row currentRow;
            private javafx.beans.value.ChangeListener<String> textListener;

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                // Remove old listener if exists
                if (tf != null && textListener != null) {
                    tf.textProperty().removeListener(textListener);
                }

                if (empty) {
                    setGraphic(null);
                    setText(null);
                    currentRow = null;
                } else {
                    int idx = getIndex();
                    if (idx >= 0 && idx < getTableView().getItems().size()) {
                        currentRow = getTableView().getItems().get(idx);

                        // Create new TextField for each cell to avoid sharing
                        tf = new TextField();
                        tf.setText(currentRow.note.get());

                        // Use listener instead of bidirectional binding
                        textListener = (obs, oldVal, newVal) -> {
                            if (currentRow != null) {
                                currentRow.note.set(newVal);
                            }
                        };
                        tf.textProperty().addListener(textListener);

                        setGraphic(tf);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });

        // Configure table placeholder
        playersTable.setPlaceholder(new Label("Aucun joueur disponible"));

        playersTable.setItems(rows);

        saveButton.setOnAction(e -> onSave());
        cancelButton.setOnAction(e -> onCancel());
    }

    public void setEntrainementId(int idEnt) {
        this.idEnt = idEnt;
        loadPlayers();
    }

    private void loadPlayers() {
        rows.clear();
        List<Joueur> joueurs = joueurDAO.readAll();
        Map<Integer, EntrainementJoueurAssignment> existing = new HashMap<>();
        try {
            List<EntrainementJoueurAssignment> assignments = assignmentDAO.findByEntrainement(idEnt);
            for (EntrainementJoueurAssignment a : assignments)
                existing.put(a.getIdJoueur(), a);
        } catch (Exception ex) {
            // ignore - maybe table not present
        }

        for (Joueur j : joueurs) {
            Row r = new Row(j);
            EntrainementJoueurAssignment a = existing.get(j.getIdJoueur());
            if (a != null) {
                r.present.set(a.isPresent());
                r.note.set(a.getNote() != null ? a.getNote() : "");
            }
            rows.add(r);
        }
    }

    private void onSave() {
        try {
            // delete existing assignments for this entrainement (we'll upsert)
            assignmentDAO.deleteAssignmentsForEntrainement(idEnt);
            for (Row r : rows) {
                if (r.present.get() || (r.note.get() != null && !r.note.get().isEmpty())) {
                    EntrainementJoueurAssignment a = new EntrainementJoueurAssignment();
                    a.setIdEnt(idEnt);
                    a.setIdJoueur(r.joueur.getIdJoueur());
                    a.setPresent(r.present.get());
                    a.setNote(r.note.get());
                    assignmentDAO.saveAssignment(a);
                }
            }
            closeWindow();
        } catch (Exception ex) {
            ex.printStackTrace();
            // show simple alert
            Alert alert = new Alert(Alert.AlertType.ERROR, "Erreur lors de l'enregistrement: " + ex.getMessage(),
                    ButtonType.OK);
            alert.showAndWait();
        }
    }

    private void onCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) playersTable.getScene().getWindow();
        stage.close();
    }
}
