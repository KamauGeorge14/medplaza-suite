package com.medplaza.suite.fx;

import com.medplaza.suite.model.Receptionist;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public class StaffReceptionistDialogController {

    public enum Mode { ADD, EDIT }

    @FXML private Label        dialogTitleLabel;
    @FXML private Label        dialogSubtitleLabel;
    @FXML private TextField    firstNameField;
    @FXML private TextField    lastNameField;
    @FXML private TextField    emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField    phoneField;
    @FXML private CheckBox     activeCheckBox;
    @FXML private Label        errorLabel;
    @FXML private Button       saveBtn;

    private Mode        mode        = Mode.ADD;
    private Receptionist receptionist = null;
    private Runnable    onSaved;

    public void setReceptionist(Receptionist r) { setMode(r == null ? Mode.ADD : Mode.EDIT, r); }
    public void setOnSaved(Runnable r)           { this.onSaved = r; }

    public void setMode(Mode mode, Receptionist receptionist) {
        this.mode        = mode;
        this.receptionist = receptionist;

        if (mode == Mode.EDIT && receptionist != null) {
            dialogTitleLabel.setText("Edit Receptionist");
            dialogSubtitleLabel.setText("Update the receptionist's information");
            saveBtn.setText("Save Changes");

            firstNameField.setText(nvl(receptionist.getFirstName()));
            lastNameField.setText(nvl(receptionist.getLastName()));
            emailField.setText(nvl(receptionist.getEmail()));
            emailField.setDisable(true);
            phoneField.setText(nvl(receptionist.getPhoneNumber()));
            activeCheckBox.setSelected(Boolean.TRUE.equals(receptionist.getIsActive()));
        }
    }

    @FXML
    private void handleSave() {
        clearError();

        if (firstNameField.getText().isBlank()) { showError("First name is required."); return; }
        if (lastNameField.getText().isBlank())  { showError("Last name is required.");  return; }
        if (mode == Mode.ADD && emailField.getText().isBlank()) { showError("Email is required."); return; }
        if (mode == Mode.ADD && !passwordField.getText().isBlank() && passwordField.getText().length() < 6) {
            showError("Password must be at least 6 characters."); return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("firstName",   firstNameField.getText().trim());
        body.put("lastName",    lastNameField.getText().trim());
        body.put("email",       emailField.getText().trim());
        body.put("phoneNumber", phoneField.getText().trim());
        body.put("isActive",    String.valueOf(activeCheckBox.isSelected()));
        if (!passwordField.getText().isBlank()) {
            body.put("password", passwordField.getText());
        }

        saveBtn.setDisable(true);
        saveBtn.setText("Saving…");

        new Thread(() -> {
            try {
                if (mode == Mode.ADD) {
                    ApiService.adminRegisterReceptionist(body);
                } else {
                    ApiService.adminUpdateReceptionist(receptionist.getReceptionistId(), body);
                }
                javafx.application.Platform.runLater(() -> {
                    if (onSaved != null) onSaved.run();
                    closeDialog();
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    showError("Error: " + e.getMessage());
                    saveBtn.setDisable(false);
                    saveBtn.setText(mode == Mode.ADD ? "Register Receptionist" : "Save Changes");
                });
            }
        }, "save-rec-thread").start();
    }

    @FXML private void handleCancel() { closeDialog(); }

    private void closeDialog() { ((Stage) saveBtn.getScene().getWindow()).close(); }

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
