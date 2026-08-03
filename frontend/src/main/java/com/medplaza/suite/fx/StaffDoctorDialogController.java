package com.medplaza.suite.fx;

import com.medplaza.suite.model.Doctor;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public class StaffDoctorDialogController {

    public enum Mode { ADD, EDIT }

    @FXML private Label        dialogTitleLabel;
    @FXML private Label        dialogSubtitleLabel;
    @FXML private TextField    firstNameField;
    @FXML private TextField    lastNameField;
    @FXML private TextField    emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField    phoneField;
    @FXML private ComboBox<String> specializationCombo;
    @FXML private TextField    floorField;
    @FXML private TextField    roomField;
    @FXML private CheckBox     activeCheckBox;
    @FXML private Label        errorLabel;
    @FXML private Button       saveBtn;

    private Mode   mode   = Mode.ADD;
    private Doctor doctor = null;
    private Runnable onSaved;

    public void setDoctor(Doctor d)    { setMode(d == null ? Mode.ADD : Mode.EDIT, d); }
    public void setOnSaved(Runnable r) { this.onSaved = r; }

    private static final String[] SPECIALIZATIONS = {
        "General Practice", "Cardiology", "Dermatology", "Emergency Medicine",
        "Endocrinology", "Gastroenterology", "Gynaecology", "Neurology",
        "Oncology", "Ophthalmology", "Optician", "Orthopaedics",
        "Paediatrics", "Psychiatry", "Pulmonology", "Radiology",
        "Surgery", "Urology"
    };

    @FXML
    public void initialize() {
        specializationCombo.getItems().addAll(SPECIALIZATIONS);
    }

    /** Call this after the loader to configure add vs. edit mode. */
    public void setMode(Mode mode, Doctor doctor) {
        this.mode   = mode;
        this.doctor = doctor;

        if (mode == Mode.EDIT && doctor != null) {
            dialogTitleLabel.setText("Edit Doctor");
            dialogSubtitleLabel.setText("Update the doctor's information");
            saveBtn.setText("Save Changes");

            firstNameField.setText(nvl(doctor.getFirstName()));
            lastNameField.setText(nvl(doctor.getLastName()));
            emailField.setText(nvl(doctor.getEmail()));
            emailField.setDisable(true); // don't allow email change
            phoneField.setText(nvl(doctor.getPhoneNumber()));
            specializationCombo.setValue(doctor.getSpecialization());
            floorField.setText(nvl(doctor.getOfficeFloor()));
            roomField.setText(nvl(doctor.getOfficeRoom()));
            activeCheckBox.setSelected(Boolean.TRUE.equals(doctor.getIsActive()));
        }
    }

    @FXML
    private void handleSave() {
        clearError();

        // Validation
        if (firstNameField.getText().isBlank()) { showError("First name is required."); return; }
        if (lastNameField.getText().isBlank())  { showError("Last name is required.");  return; }
        if (mode == Mode.ADD && emailField.getText().isBlank()) { showError("Email is required."); return; }
        if (specializationCombo.getValue() == null) { showError("Please select a specialization."); return; }
        if (mode == Mode.ADD && !passwordField.getText().isBlank() && passwordField.getText().length() < 6) {
            showError("Password must be at least 6 characters."); return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("firstName",     firstNameField.getText().trim());
        body.put("lastName",      lastNameField.getText().trim());
        body.put("email",         emailField.getText().trim());
        body.put("phoneNumber",   phoneField.getText().trim());
        body.put("specialization", specializationCombo.getValue());
        body.put("officeFloor",   floorField.getText().trim());
        body.put("officeRoom",    roomField.getText().trim());
        body.put("isActive",      String.valueOf(activeCheckBox.isSelected()));
        if (!passwordField.getText().isBlank()) {
            body.put("password", passwordField.getText());
        }

        saveBtn.setDisable(true);
        saveBtn.setText("Saving…");

        new Thread(() -> {
            try {
                if (mode == Mode.ADD) {
                    ApiService.adminRegisterDoctor(body);
                } else {
                    ApiService.adminUpdateDoctor(doctor.getDoctorId(), body);
                }
                javafx.application.Platform.runLater(() -> {
                    if (onSaved != null) onSaved.run();
                    closeDialog();
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    showError("Error: " + e.getMessage());
                    saveBtn.setDisable(false);
                    saveBtn.setText(mode == Mode.ADD ? "Register Doctor" : "Save Changes");
                });
            }
        }, "save-doctor-thread").start();
    }

    @FXML
    private void handleCancel() { closeDialog(); }

    private void closeDialog() {
        ((Stage) saveBtn.getScene().getWindow()).close();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void clearError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private static String nvl(String s) { return s != null ? s : ""; }
}
