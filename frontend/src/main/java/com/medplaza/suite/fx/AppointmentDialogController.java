package com.medplaza.suite.fx;

import com.medplaza.suite.model.Appointment;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AppointmentDialogController {

    public enum Mode { ADD, EDIT }

    @FXML private Label    dialogTitle;
    @FXML private TextField patientIdField;
    @FXML private TextField doctorIdField;
    @FXML private DatePicker datePicker;
    @FXML private TextField  timeField;
    @FXML private ComboBox<Appointment.Status> statusCombo;
    @FXML private Label      errorLabel;

    private Mode        mode        = Mode.ADD;
    private Appointment appointment = null;
    private Runnable    onSaved;

    public void setAppointment(Appointment a) { setMode(a == null ? Mode.ADD : Mode.EDIT, a); }
    public void setOnSaved(Runnable r) { this.onSaved = r; }

    @FXML
    public void initialize() {
        statusCombo.getItems().addAll(Appointment.Status.values());
        statusCombo.setValue(Appointment.Status.SCHEDULED);
    }

    public void setMode(Mode mode, Appointment appt) {
        this.mode        = mode;
        this.appointment = appt;

        if (mode == Mode.EDIT && appt != null) {
            dialogTitle.setText("Edit Appointment");
            patientIdField.setText(appt.getPatientId() != null ? String.valueOf(appt.getPatientId()) : "");
            doctorIdField.setText(appt.getDoctorId() != null ? String.valueOf(appt.getDoctorId()) : "");
            datePicker.setValue(appt.getAppointmentDate());
            if (appt.getAppointmentTime() != null) {
                timeField.setText(appt.getAppointmentTime()
                        .format(DateTimeFormatter.ofPattern("HH:mm")));
            }
            statusCombo.setValue(appt.getStatus());
        } else {
            dialogTitle.setText("Schedule Appointment");
        }
    }

    @FXML
    private void handleSave() {
        String pidTxt = patientIdField.getText().trim();
        String didTxt = doctorIdField.getText().trim();
        String timeTxt = timeField.getText().trim();

        if (pidTxt.isEmpty() || didTxt.isEmpty() || datePicker.getValue() == null || timeTxt.isEmpty()) {
            showError("Patient ID, Doctor ID, date and time are required.");
            return;
        }

        Long patientId, doctorId;
        try { patientId = Long.parseLong(pidTxt); }
        catch (NumberFormatException e) { showError("Patient ID must be a number."); return; }
        try { doctorId = Long.parseLong(didTxt); }
        catch (NumberFormatException e) { showError("Doctor ID must be a number."); return; }

        LocalTime time;
        try {
            time = LocalTime.parse(timeTxt, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            showError("Time must be in HH:MM format (e.g. 09:30).");
            return;
        }

        Appointment a = (mode == Mode.EDIT && appointment != null) ? appointment : new Appointment();
        a.setPatientId(patientId);
        a.setDoctorId(doctorId);
        a.setAppointmentDate(datePicker.getValue());
        a.setAppointmentTime(time);
        a.setStatus(statusCombo.getValue() != null ? statusCombo.getValue() : Appointment.Status.SCHEDULED);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                if (mode == Mode.ADD) {
                    ApiService.createAppointment(a);
                } else {
                    ApiService.updateAppointment(appointment.getAppointmentId(), a);
                }
                return null;
            }
        };
        task.setOnSucceeded(e -> { if (onSaved != null) onSaved.run(); closeDialog(); });
        task.setOnFailed(e -> showError("Save failed: " + task.getException().getMessage()));
        new Thread(task, "save-appt").start();
    }

    @FXML private void handleCancel() { closeDialog(); }

    private void closeDialog() {
        ((Stage) patientIdField.getScene().getWindow()).close();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
