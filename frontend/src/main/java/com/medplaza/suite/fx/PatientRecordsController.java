package com.medplaza.suite.fx;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medplaza.suite.model.Consultation;
import com.medplaza.suite.model.Patient;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

/**
 * Shows the full medical history (past consultations) for a given patient.
 * Opened from the Patients table via the "Records" button.
 */
public class PatientRecordsController {

    @FXML private Label patientNameLabel;
    @FXML private Label patientIdLabel;
    @FXML private VBox  recordsContainer;
    @FXML private Label emptyLabel;
    @FXML private ScrollPane scrollPane;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public void setPatient(Patient patient) {
        patientNameLabel.setText(patient.getFirstName() + " " + patient.getLastName());
        patientIdLabel.setText("ID: " + patient.getPatientId() + "  |  " +
                (patient.getGender() != null ? patient.getGender().name() : "") + "  |  " +
                (patient.getDateOfBirth() != null ? patient.getDateOfBirth().toString() : ""));
        loadRecords(patient.getPatientId());
    }

    private void loadRecords(Long patientId) {
        recordsContainer.getChildren().clear();
        emptyLabel.setText("Loading medical history…");
        emptyLabel.setVisible(true);

        new Thread(() -> {
            try {
                List<Consultation> records = ApiService.getConsultationsByPatient(patientId);
                Platform.runLater(() -> {
                    if (records.isEmpty()) {
                        emptyLabel.setText("No consultation records found for this patient.");
                        return;
                    }
                    emptyLabel.setVisible(false);
                    for (Consultation c : records) {
                        recordsContainer.getChildren().add(buildRecordCard(c));
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> emptyLabel.setText("Failed to load records: " + e.getMessage()));
            }
        }).start();
    }

    private VBox buildRecordCard(Consultation c) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #162130; -fx-border-color: #1E3448; -fx-border-width: 0 0 0 3; " +
                "-fx-border-radius: 0 6 6 0; -fx-background-radius: 0 6 6 0; -fx-padding: 12 16;");

        // Date header
        String dateStr = c.getCreatedAt() != null
                ? c.getCreatedAt().substring(0, Math.min(16, c.getCreatedAt().length()))
                : "Unknown date";
        Label date = new Label("📅  " + dateStr);
        date.setStyle("-fx-font-size: 11px; -fx-text-fill: #4ECDC4; -fx-font-weight: bold;");

        // Diagnosis
        Label diagLabel = new Label("DIAGNOSIS");
        diagLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #557799; -fx-font-weight: bold;");
        Label diag = new Label(nvl(c.getDiagnosis()));
        diag.setStyle("-fx-font-size: 13px; -fx-text-fill: #D8E8F0; -fx-wrap-text: true;");
        diag.setWrapText(true);

        card.getChildren().addAll(date, diagLabel, diag);

        // Prescriptions
        if (c.getPrescriptions() != null && !c.getPrescriptions().isBlank() && !c.getPrescriptions().equals("[]")) {
            Label rxLabel = new Label("💊  PRESCRIPTIONS");
            rxLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #F7B731; -fx-font-weight: bold; -fx-padding: 6 0 0 0;");
            card.getChildren().add(rxLabel);
            try {
                List<Map<String, String>> drugs = MAPPER.readValue(c.getPrescriptions(), new TypeReference<>() {});
                for (Map<String, String> drug : drugs) {
                    String line = "  • " + drug.getOrDefault("drug", "?") +
                            "  " + drug.getOrDefault("dosage", "") +
                            "  —  " + drug.getOrDefault("frequency", "") +
                            " for " + drug.getOrDefault("duration", "?");
                    Label dl = new Label(line);
                    dl.setStyle("-fx-font-size: 12px; -fx-text-fill: #A0B8C8;");
                    card.getChildren().add(dl);
                }
            } catch (Exception ignored) {}
        }

        // Notes
        if (c.getNotes() != null && !c.getNotes().isBlank()) {
            Label notesLabel = new Label("📝  NOTES");
            notesLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #A0C4D8; -fx-font-weight: bold; -fx-padding: 6 0 0 0;");
            Label notes = new Label(c.getNotes());
            notes.setStyle("-fx-font-size: 12px; -fx-text-fill: #8899AA; -fx-wrap-text: true;");
            notes.setWrapText(true);
            card.getChildren().addAll(notesLabel, notes);
        }

        // Fee + Pharmacy footer
        if (c.getConsultationFee() != null || Boolean.TRUE.equals(c.getPharmacyReferral())) {
            Label footer = new Label(
                    (c.getConsultationFee() != null ? "💰 KES " + c.getConsultationFee().toPlainString() : "") +
                    (Boolean.TRUE.equals(c.getPharmacyReferral()) ? "  🏥 Pharmacy referral" : ""));
            footer.setStyle("-fx-font-size: 11px; -fx-text-fill: #4ECDC4; -fx-padding: 6 0 0 0;");
            card.getChildren().add(footer);
        }

        // Follow-up
        if (c.getFollowUpDate() != null && !c.getFollowUpDate().isBlank()) {
            Label fu = new Label("📅 Follow-up: " + c.getFollowUpDate());
            fu.setStyle("-fx-font-size: 11px; -fx-text-fill: #F7B731;");
            card.getChildren().add(fu);
        }

        return card;
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) recordsContainer.getScene().getWindow();
        stage.close();
    }

    private String nvl(String s) { return s != null ? s : "—"; }
}
