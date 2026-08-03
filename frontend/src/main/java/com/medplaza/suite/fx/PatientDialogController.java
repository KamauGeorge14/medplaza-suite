package com.medplaza.suite.fx;

import com.medplaza.suite.model.Patient;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class PatientDialogController {

    public enum Mode { ADD, EDIT }

    @FXML private Label       dialogTitle;
    @FXML private TextField   firstNameField;
    @FXML private TextField   lastNameField;
    @FXML private DatePicker  dobPicker;
    @FXML private ComboBox<Patient.Gender> genderCombo;
    @FXML private TextField   emailField;
    @FXML private TextField   phoneField;
    @FXML private TextField   idNumberField;
    @FXML private TextField   insuranceProviderField;
    @FXML private TextField   insuranceNumberField;
    @FXML private TextField   addressField;
    @FXML private TextField   emergencyNameField;
    @FXML private TextField   emergencyPhoneField;
    @FXML private Label       errorLabel;

    private Mode    mode    = Mode.ADD;
    private Patient patient = null;
    private Runnable onSaved;

    /** New API used by DashboardController */
    public void setPatient(Patient p) { setMode(p == null ? Mode.ADD : Mode.EDIT, p); }
    public void setOnSaved(Runnable r) { this.onSaved = r; }

    @FXML
    public void initialize() {
        genderCombo.getItems().addAll(Patient.Gender.values());
    }

    /** Called by DashboardController after loading the FXML. */
    public void setMode(Mode mode, Patient patient) {
        this.mode    = mode;
        this.patient = patient;

        if (mode == Mode.EDIT && patient != null) {
            dialogTitle.setText("Edit Patient");
            firstNameField.setText(nvl(patient.getFirstName()));
            lastNameField.setText(nvl(patient.getLastName()));
            dobPicker.setValue(patient.getDateOfBirth());
            genderCombo.setValue(patient.getGender());
            emailField.setText(nvl(patient.getEmail()));
            phoneField.setText(nvl(patient.getPhoneNumber()));
            idNumberField.setText(nvl(patient.getIdNumber()));
            insuranceProviderField.setText(nvl(patient.getInsuranceProvider()));
            insuranceNumberField.setText(nvl(patient.getInsuranceNumber()));
            addressField.setText(nvl(patient.getAddress()));
            emergencyNameField.setText(nvl(patient.getEmergencyContactName()));
            emergencyPhoneField.setText(nvl(patient.getEmergencyContactPhone()));
        } else {
            dialogTitle.setText("Add New Patient");
        }
    }

    @FXML
    private void handleSave() {
        // Validate required fields
        if (firstNameField.getText().isBlank() || lastNameField.getText().isBlank()
                || dobPicker.getValue() == null) {
            showError("First name, last name and date of birth are required.");
            return;
        }

        Patient p = (mode == Mode.EDIT && patient != null) ? patient : new Patient();
        p.setFirstName(firstNameField.getText().trim());
        p.setLastName(lastNameField.getText().trim());
        p.setDateOfBirth(dobPicker.getValue());
        p.setGender(genderCombo.getValue());
        p.setEmail(trim(emailField));
        p.setPhoneNumber(trim(phoneField));
        p.setIdNumber(trim(idNumberField));
        p.setInsuranceProvider(trim(insuranceProviderField));
        p.setInsuranceNumber(trim(insuranceNumberField));
        p.setAddress(trim(addressField));
        p.setEmergencyContactName(trim(emergencyNameField));
        p.setEmergencyContactPhone(trim(emergencyPhoneField));

        // Run in background
        final Patient toSave = p;
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                if (mode == Mode.ADD) {
                    ApiService.createPatient(toSave);
                } else {
                    ApiService.updatePatient(patient.getPatientId(), toSave);
                }
                return null;
            }
        };
        task.setOnSucceeded(e -> { if (onSaved != null) onSaved.run(); closeDialog(); });
        task.setOnFailed(e -> showError("Save failed: " + task.getException().getMessage()));
        new Thread(task, "save-patient").start();
    }

    @FXML private void handleCancel() { closeDialog(); }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void closeDialog() {
        ((Stage) firstNameField.getScene().getWindow()).close();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private static String nvl(String s)        { return s != null ? s : ""; }
    private static String trim(TextField tf)   { return tf.getText() != null ? tf.getText().trim() : null; }
}
