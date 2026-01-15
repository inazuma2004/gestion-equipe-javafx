package com.footcoach.controllers;

import com.footcoach.models.Coach;
import com.footcoach.models.Staff;
import com.footcoach.services.AdminService;
import com.footcoach.services.AuthService;
import com.footcoach.utils.SceneManager;
import com.footcoach.utils.PasswordUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class AdminDashboardController {

    @FXML
    private ListView<Coach> coachListView;

    @FXML
    private ListView<Staff> staffListView;

    @FXML
    private Label coachIdLabel;
    @FXML private TextField coachNomField;
    @FXML private TextField coachPrenomField;
    @FXML private TextField coachEmailField;
    @FXML private TextField coachTelephoneField;
    @FXML private TextField coachUsernameField;
    @FXML private PasswordField coachPasswordField;
    @FXML private TextField coachExperienceField;
    @FXML private TextField coachLicenceField;
    @FXML private Button coachSaveButton;
    @FXML private Button coachDeleteButton;
    @FXML private Button coachClearButton;

    @FXML
    private Label staffIdLabel;
    @FXML private TextField staffNomField;
    @FXML private TextField staffPrenomField;
    @FXML private TextField staffEmailField;
    @FXML private TextField staffTelephoneField;
    @FXML private TextField staffRoleField;
    @FXML private TextField staffUsernameField;
    @FXML private PasswordField staffPasswordField;
    @FXML private Button staffSaveButton;
    @FXML private Button staffDeleteButton;
    @FXML private Button staffClearButton;

    @FXML
    private Button logoutButton;

    private AdminService adminService;
    private AuthService authService;
    private SceneManager sceneManager;

    @FXML
    public void initialize() {
        this.adminService = new AdminService();
        this.authService = new AuthService();
        this.sceneManager = SceneManager.getInstance();
        
        setupListViews();
        setupFormHandlers();
        refreshLists();
        logoutButton.setOnAction(e -> handleLogout());
    }

    private void refreshLists() {
        try {
            List<Coach> coachs = adminService.listCoachs();
            coachListView.getItems().setAll(coachs);

            List<Staff> staffs = adminService.listStaffs();
            staffListView.getItems().setAll(staffs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupListViews() {
        coachListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Coach item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNomComplet() + " (ID:" + item.getIdPersonne() + ")");
            }
        });

        staffListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Staff item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNomComplet() + " (ID:" + item.getIdPersonne() + ")");
            }
        });

        coachListView.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) loadCoachIntoForm(newV);
        });

        staffListView.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) loadStaffIntoForm(newV);
        });
    }

    private void setupFormHandlers() {
        coachSaveButton.setOnAction(e -> saveCoachFromForm());
        coachDeleteButton.setOnAction(e -> deleteCoachFromForm());
        coachClearButton.setOnAction(e -> clearCoachForm());

        staffSaveButton.setOnAction(e -> saveStaffFromForm());
        staffDeleteButton.setOnAction(e -> deleteStaffFromForm());
        staffClearButton.setOnAction(e -> clearStaffForm());
    }

    private void loadCoachIntoForm(Coach c) {
        coachIdLabel.setText(String.valueOf(c.getIdPersonne()));
        coachNomField.setText(c.getNom());
        coachPrenomField.setText(c.getPrenom());
        coachEmailField.setText(c.getEmail());
        coachTelephoneField.setText(c.getTelephone());
        coachUsernameField.setText(c.getUsername());
        coachPasswordField.clear();
        coachExperienceField.setText(String.valueOf(c.getExperience()));
        coachLicenceField.setText(c.getLicence());
    }

    private void loadStaffIntoForm(Staff s) {
        staffIdLabel.setText(String.valueOf(s.getIdPersonne()));
        staffNomField.setText(s.getNom());
        staffPrenomField.setText(s.getPrenom());
        staffEmailField.setText(s.getEmail());
        staffTelephoneField.setText(s.getTelephone());
        staffRoleField.setText(s.getRole());
        staffUsernameField.setText(s.getUsername());
        staffPasswordField.clear();
    }

    private void clearCoachForm() {
        coachListView.getSelectionModel().clearSelection();
        coachIdLabel.setText("");
        coachNomField.clear(); coachPrenomField.clear(); coachEmailField.clear(); coachTelephoneField.clear();
        coachUsernameField.clear(); coachPasswordField.clear(); coachExperienceField.clear(); coachLicenceField.clear();
    }

    private void clearStaffForm() {
        staffListView.getSelectionModel().clearSelection();
        staffIdLabel.setText("");
        staffNomField.clear(); staffPrenomField.clear(); staffEmailField.clear(); staffTelephoneField.clear();
        staffRoleField.clear(); staffUsernameField.clear(); staffPasswordField.clear();
    }

    private void saveCoachFromForm() {
        try {
            String idText = coachIdLabel.getText();
            if (idText == null || idText.isEmpty()) {
                // create
                Coach c = new Coach(coachNomField.getText().trim(), coachPrenomField.getText().trim(), coachEmailField.getText().trim(), coachTelephoneField.getText().trim(), Integer.parseInt(coachExperienceField.getText().trim()), coachLicenceField.getText().trim());
                c.setUsername(coachUsernameField.getText().trim());
                if (!coachPasswordField.getText().isEmpty()) c.setPasswordHash(PasswordUtils.hashPassword(coachPasswordField.getText()));
                adminService.createCoach(c);
                new Alert(Alert.AlertType.INFORMATION, "Coach créé").showAndWait();
            } else {
                // update
                int id = Integer.parseInt(idText);
                Coach c = new Coach(id, coachNomField.getText().trim(), coachPrenomField.getText().trim(), coachEmailField.getText().trim(), coachTelephoneField.getText().trim(), Integer.parseInt(coachExperienceField.getText().trim()), coachLicenceField.getText().trim(), null);
                c.setUsername(coachUsernameField.getText().trim());
                if (!coachPasswordField.getText().isEmpty()) c.setPasswordHash(PasswordUtils.hashPassword(coachPasswordField.getText()));
                adminService.updateCoach(c);
                new Alert(Alert.AlertType.INFORMATION, "Coach mis à jour").showAndWait();
            }
            refreshLists();
            clearCoachForm();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Erreur enregistrement Coach: " + ex.getMessage()).showAndWait();
        }
    }

    private void deleteCoachFromForm() {
        try {
            String idText = coachIdLabel.getText();
            if (idText == null || idText.isEmpty()) return;
            int id = Integer.parseInt(idText);
            Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer le coach ?", ButtonType.YES, ButtonType.NO);
            a.showAndWait().ifPresent(b -> {
                if (b == ButtonType.YES) {
                    adminService.deletePersonne(id);
                    refreshLists();
                    clearCoachForm();
                }
            });
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Erreur suppression Coach: " + ex.getMessage()).showAndWait();
        }
    }

    private void saveStaffFromForm() {
        try {
            String idText = staffIdLabel.getText();
            if (idText == null || idText.isEmpty()) {
                Staff s = new Staff(staffNomField.getText().trim(), staffPrenomField.getText().trim(), staffEmailField.getText().trim(), staffTelephoneField.getText().trim(), staffRoleField.getText().trim());
                s.setUsername(staffUsernameField.getText().trim());
                if (!staffPasswordField.getText().isEmpty()) s.setPasswordHash(PasswordUtils.hashPassword(staffPasswordField.getText()));
                adminService.createStaff(s);
                new Alert(Alert.AlertType.INFORMATION, "Staff créé").showAndWait();
            } else {
                int id = Integer.parseInt(idText);
                Staff s = new Staff(id, staffNomField.getText().trim(), staffPrenomField.getText().trim(), staffEmailField.getText().trim(), staffTelephoneField.getText().trim(), staffRoleField.getText().trim(), null);
                s.setUsername(staffUsernameField.getText().trim());
                if (!staffPasswordField.getText().isEmpty()) s.setPasswordHash(PasswordUtils.hashPassword(staffPasswordField.getText()));
                adminService.updateStaff(s);
                new Alert(Alert.AlertType.INFORMATION, "Staff mis à jour").showAndWait();
            }
            refreshLists();
            clearStaffForm();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Erreur enregistrement Staff: " + ex.getMessage()).showAndWait();
        }
    }

    private void deleteStaffFromForm() {
        try {
            String idText = staffIdLabel.getText();
            if (idText == null || idText.isEmpty()) return;
            int id = Integer.parseInt(idText);
            Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer le staff ?", ButtonType.YES, ButtonType.NO);
            a.showAndWait().ifPresent(b -> {
                if (b == ButtonType.YES) {
                    adminService.deletePersonne(id);
                    refreshLists();
                    clearStaffForm();
                }
            });
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Erreur suppression Staff: " + ex.getMessage()).showAndWait();
        }
    }

    private void handleLogout() {
        authService.logout();
        sceneManager.showLoginScene();
    }
}
