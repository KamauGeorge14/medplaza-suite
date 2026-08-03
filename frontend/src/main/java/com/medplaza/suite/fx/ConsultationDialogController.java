package com.medplaza.suite.fx;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.medplaza.suite.model.Appointment;
import com.medplaza.suite.model.Consultation;
import com.medplaza.suite.model.Patient;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.*;

/**
 * Controller for the Doctor Consultation dialog.
 * Handles: diagnosis, drug prescriptions, clinical notes,
 * consultation fee (auto-creates invoice), pharmacy referral (auto-adds to queue).
 */
public class ConsultationDialogController {

    // ── Patient info header ────────────────────────────────────────────────────
    @FXML private Label patientNameLabel;
    @FXML private Label patientDobLabel;
    @FXML private Label patientGenderLabel;
    @FXML private Label patientPhoneLabel;
    @FXML private Label appointmentDateLabel;

    // ── Medical History ────────────────────────────────────────────────────────
    @FXML private TableView<Consultation>         historyTable;
    @FXML private TableColumn<Consultation,String> histDateCol;
    @FXML private TableColumn<Consultation,String> histDiagCol;
    @FXML private TableColumn<Consultation,String> histDrugsCol;
    @FXML private TableColumn<Consultation,String> histFeeCol;

    // ── Current Consultation ───────────────────────────────────────────────────
    @FXML private TextArea  diagnosisArea;
    @FXML private TextArea  notesArea;
    @FXML private TextField feeField;
    @FXML private CheckBox  pharmacyReferralCheckbox;
    @FXML private TextField followUpDateField;

    // ── Prescriptions table ────────────────────────────────────────────────────
    @FXML private TableView<Map<String,String>>         drugsTable;
    @FXML private TableColumn<Map<String,String>,String> drugNameCol;
    @FXML private TableColumn<Map<String,String>,String> drugDosageCol;
    @FXML private TableColumn<Map<String,String>,String> drugFreqCol;
    @FXML private TableColumn<Map<String,String>,String> drugDurCol;
    @FXML private TableColumn<Map<String,String>,Void>   drugActCol;
    @FXML private TextField newDrugName;
    @FXML private TextField newDrugDosage;
    @FXML private TextField newDrugFreq;
    @FXML private TextField newDrugDur;

    @FXML private Label  statusLabel;
    @FXML private Button saveBtn;

    // ── State ──────────────────────────────────────────────────────────────────
    private Appointment appointment;
    private Patient     patient;
    private Consultation existingConsultation; // null if new
    private Runnable    onSaved;

    private final ObservableList<Consultation>      historyData = FXCollections.observableArrayList();
    private final ObservableList<Map<String,String>> drugsData   = FXCollections.observableArrayList();

    private static final ObjectMapper MAPPER = new ObjectMapper();

    // ═══════════════════════════════════════════════════
    //  INIT
    // ═══════════════════════════════════════════════════

    @FXML
    public void initialize() {
        setupHistoryTable();
        setupDrugsTable();
    }

    /** Called by DashboardController before opening this dialog. */
    public void setAppointmentAndPatient(Appointment appt, Patient pat) {
        this.appointment = appt;
        this.patient     = pat;

        // Fill patient header
        if (pat != null) {
            patientNameLabel.setText(pat.getFirstName() + " " + pat.getLastName());
            patientDobLabel.setText(pat.getDateOfBirth() != null ? pat.getDateOfBirth().toString() : "—");
            patientGenderLabel.setText(pat.getGender() != null ? pat.getGender().name() : "—");
            patientPhoneLabel.setText(nvl(pat.getPhoneNumber()));
        }
        if (appt != null) {
            appointmentDateLabel.setText(
                    appt.getAppointmentDate() != null ? appt.getAppointmentDate().toString() : "Today");
        }

        // Load history + check for existing consultation
        loadHistory();
        loadExistingConsultation();
    }

    public void setOnSaved(Runnable r) { this.onSaved = r; }

    // ═══════════════════════════════════════════════════
    //  DATA LOADING
    // ═══════════════════════════════════════════════════

    private void loadHistory() {
        if (patient == null) return;
        new Thread(() -> {
            try {
                List<Consultation> history = ApiService.getConsultationsByPatient(patient.getPatientId());
                Platform.runLater(() -> historyData.setAll(history));
            } catch (Exception e) {
                System.err.println("History load failed: " + e.getMessage());
            }
        }).start();
    }

    private void loadExistingConsultation() {
        if (appointment == null) return;
        new Thread(() -> {
            try {
                Consultation existing = ApiService.getConsultationByAppointment(appointment.getAppointmentId());
                if (existing != null) {
                    existingConsultation = existing;
                    Platform.runLater(() -> populateForm(existing));
                }
            } catch (Exception e) {
                System.err.println("Existing consultation load: " + e.getMessage());
            }
        }).start();
    }

    private void populateForm(Consultation c) {
        diagnosisArea.setText(nvl(c.getDiagnosis()));
        notesArea.setText(nvl(c.getNotes()));
        if (c.getConsultationFee() != null) feeField.setText(c.getConsultationFee().toPlainString());
        pharmacyReferralCheckbox.setSelected(Boolean.TRUE.equals(c.getPharmacyReferral()));
        if (c.getFollowUpDate() != null) followUpDateField.setText(c.getFollowUpDate());

        // Parse prescriptions JSON
        try {
            if (c.getPrescriptions() != null && !c.getPrescriptions().isBlank()) {
                List<Map<String, String>> drugs = MAPPER.readValue(
                        c.getPrescriptions(), new TypeReference<>() {});
                drugsData.setAll(drugs);
            }
        } catch (Exception e) {
            System.err.println("Prescription parse error: " + e.getMessage());
        }

        saveBtn.setText("Update Consultation");
        statusLabel.setText("Loaded existing consultation — editing.");
    }

    // ═══════════════════════════════════════════════════
    //  PRESCRIPTIONS TABLE
    // ═══════════════════════════════════════════════════

    private void setupDrugsTable() {
        drugNameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrDefault("drug", "")));
        drugDosageCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrDefault("dosage", "")));
        drugFreqCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrDefault("frequency", "")));
        drugDurCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrDefault("duration", "")));
        drugActCol.setCellFactory(c -> new TableCell<>() {
            private final Button del = new Button("✕");
            { del.getStyleClass().add("danger-btn");
              del.setOnAction(e -> drugsData.remove(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : del);
            }
        });
        drugsTable.setItems(drugsData);
    }

    @FXML
    private void handleAddDrug() {
        String name = newDrugName.getText().trim();
        if (name.isBlank()) { statusLabel.setText("Drug name is required."); return; }
        Map<String, String> drug = new LinkedHashMap<>();
        drug.put("drug",      name);
        drug.put("dosage",    newDrugDosage.getText().trim());
        drug.put("frequency", newDrugFreq.getText().trim());
        drug.put("duration",  newDrugDur.getText().trim());
        drugsData.add(drug);
        newDrugName.clear(); newDrugDosage.clear(); newDrugFreq.clear(); newDrugDur.clear();
        statusLabel.setText("Drug added to prescription.");
    }

    // ═══════════════════════════════════════════════════
    //  HISTORY TABLE
    // ═══════════════════════════════════════════════════

    private void setupHistoryTable() {
        histDateCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCreatedAt() != null
                        ? d.getValue().getCreatedAt().substring(0, Math.min(10, d.getValue().getCreatedAt().length()))
                        : "—"));
        histDiagCol.setCellValueFactory(d -> new SimpleStringProperty(
                truncate(d.getValue().getDiagnosis(), 40)));
        histDrugsCol.setCellValueFactory(d -> new SimpleStringProperty(
                extractDrugNames(d.getValue().getPrescriptions())));
        histFeeCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getConsultationFee() != null
                        ? "KES " + d.getValue().getConsultationFee().toPlainString()
                        : "—"));
        historyTable.setItems(historyData);

        // Click to view detail in a tooltip / expand
        historyTable.setRowFactory(tv -> {
            TableRow<Consultation> row = new TableRow<>();
            Tooltip tip = new Tooltip();
            row.itemProperty().addListener((obs, old, c) -> {
                if (c != null) {
                    tip.setText("Diagnosis: " + nvl(c.getDiagnosis()) +
                            "\nNotes: " + nvl(c.getNotes()) +
                            "\nPharmacy: " + (Boolean.TRUE.equals(c.getPharmacyReferral()) ? "Yes" : "No"));
                    Tooltip.install(row, tip);
                }
            });
            return row;
        });
    }

    // ═══════════════════════════════════════════════════
    //  SAVE
    // ═══════════════════════════════════════════════════

    @FXML
    private void handleSave() {
        if (diagnosisArea.getText().isBlank()) {
            statusLabel.setText("Diagnosis is required.");
            return;
        }

        Consultation c = existingConsultation != null ? existingConsultation : new Consultation();

        if (appointment != null) c.setAppointmentId(appointment.getAppointmentId());
        if (patient     != null) c.setPatientId(patient.getPatientId());

        // Set doctor from session
        SessionManager session = SessionManager.getInstance();
        if (session.getDoctorId() != null) c.setDoctorId(session.getDoctorId());

        c.setDiagnosis(diagnosisArea.getText().trim());
        c.setNotes(notesArea.getText().trim());
        c.setPharmacyReferral(pharmacyReferralCheckbox.isSelected());

        // Parse fee
        String feeText = feeField.getText().trim();
        if (!feeText.isBlank()) {
            try { c.setConsultationFee(new BigDecimal(feeText)); }
            catch (NumberFormatException e) { statusLabel.setText("Invalid fee amount."); return; }
        }

        // Follow-up date
        String fuDate = followUpDateField.getText().trim();
        if (!fuDate.isBlank()) c.setFollowUpDate(fuDate);

        // Prescriptions JSON
        try {
            c.setPrescriptions(MAPPER.writeValueAsString(new ArrayList<>(drugsData)));
        } catch (Exception e) { c.setPrescriptions("[]"); }

        saveBtn.setDisable(true);
        statusLabel.setText("Saving…");

        new Thread(() -> {
            try {
                Consultation saved;
                if (existingConsultation != null && existingConsultation.getConsultationId() != null) {
                    saved = ApiService.updateConsultation(existingConsultation.getConsultationId(), c);
                } else {
                    saved = ApiService.createConsultation(c);
                }

                Platform.runLater(() -> {
                    statusLabel.setText("✅ Consultation saved! " +
                            (Boolean.TRUE.equals(c.getPharmacyReferral()) ? "Patient sent to pharmacy." : "") +
                            (c.getConsultationFee() != null ? " Invoice created." : ""));
                    saveBtn.setDisable(false);
                    if (onSaved != null) onSaved.run();

                    // Auto-close after 1.5s
                    new Thread(() -> {
                        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                        Platform.runLater(this::handleClose);
                    }).start();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Save failed: " + e.getMessage());
                    saveBtn.setDisable(false);
                });
            }
        }).start();
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) saveBtn.getScene().getWindow();
        stage.close();
    }

    // ═══════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════

    private String nvl(String s)                    { return s != null ? s : "—"; }
    private String truncate(String s, int max)       {
        if (s == null) return "—";
        return s.length() > max ? s.substring(0, max) + "…" : s;
    }

    private String extractDrugNames(String prescJson) {
        if (prescJson == null || prescJson.isBlank()) return "—";
        try {
            List<Map<String,String>> drugs = MAPPER.readValue(prescJson, new TypeReference<>(){});
            return String.join(", ", drugs.stream()
                    .map(d -> d.getOrDefault("drug","?")).toList());
        } catch (Exception e) { return "—"; }
    }
}
