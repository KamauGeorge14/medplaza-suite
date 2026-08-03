package com.medplaza.suite.fx;

import com.medplaza.suite.model.*;
import com.medplaza.suite.model.Queue;  // explicit import shadows java.util.Queue
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DashboardController {

    // ── Top Bar ──────────────────────────────────────────────────────────────
    @FXML private Label pageTitle;
    @FXML private Label dateTimeLabel;

    // ── Sidebar ──────────────────────────────────────────────────────────────
    @FXML private Label  sidebarUserName;
    @FXML private Label  sidebarUserRole;
    @FXML private Button dashboardBtn;
    @FXML private Button patientsBtn;
    @FXML private Button appointmentsBtn;
    @FXML private Button invoicesBtn;
    @FXML private Button queueBtn;
    @FXML private Button staffBtn;
    @FXML private Button reportsBtn;
    @FXML private Label  adminSectionLabel;
    @FXML private Label  apptSubtitle;
    @FXML private Button newApptBtn;
    @FXML private Button addQueueBtn;

    // ── Pages ─────────────────────────────────────────────────────────────────
    @FXML private StackPane contentStack;
    @FXML private VBox dashboardPage;
    @FXML private VBox patientsPage;
    @FXML private VBox appointmentsPage;
    @FXML private VBox invoicesPage;
    @FXML private VBox queuePage;
    @FXML private VBox staffPage;
    @FXML private VBox reportsPage;

    // ── Dashboard Overview ────────────────────────────────────────────────────
    @FXML private Label    totalPatientsLabel;
    @FXML private Label    appointmentsTodayLabel;
    @FXML private Label    pendingInvoicesLabel;
    @FXML private Label    queueSizeLabel;
    @FXML private ListView<String>       dashboardQueueList;
    @FXML private TableView<Appointment> recentAppointmentsTable;
    @FXML private TableColumn<Appointment, String> rApptDateCol;
    @FXML private TableColumn<Appointment, String> rApptTimeCol;
    @FXML private TableColumn<Appointment, String> rApptPatCol;
    @FXML private TableColumn<Appointment, String> rApptStatusCol;

    // ── Patients ──────────────────────────────────────────────────────────────
    @FXML private TextField          patientSearchField;
    @FXML private TableView<Patient> patientTable;
    @FXML private TableColumn<Patient, Long>   patIdCol;
    @FXML private TableColumn<Patient, String> patNameCol;
    @FXML private TableColumn<Patient, String> patDobCol;
    @FXML private TableColumn<Patient, String> patEmailCol;
    @FXML private TableColumn<Patient, String> patPhoneCol;
    @FXML private TableColumn<Patient, String> patGenderCol;
    @FXML private TableColumn<Patient, Void>   patActionsCol;

    // ── Appointments ──────────────────────────────────────────────────────────
    @FXML private TextField               appointmentSearchField;
    @FXML private TableView<Appointment>  appointmentTable;
    @FXML private TableColumn<Appointment, Long>   apptIdCol;
    @FXML private TableColumn<Appointment, String> apptPatCol;
    @FXML private TableColumn<Appointment, String> apptDocCol;
    @FXML private TableColumn<Appointment, String> apptDateCol;
    @FXML private TableColumn<Appointment, String> apptTimeCol;
    @FXML private TableColumn<Appointment, String> apptStatusCol;
    @FXML private TableColumn<Appointment, Void>   apptActionsCol;

    // ── Invoices ──────────────────────────────────────────────────────────────
    @FXML private TextField           invoiceSearchField;
    @FXML private TableView<Invoice>  invoiceTable;
    @FXML private TableColumn<Invoice, Long>   invIdCol;
    @FXML private TableColumn<Invoice, String> invPatCol;
    @FXML private TableColumn<Invoice, String> invAmountCol;
    @FXML private TableColumn<Invoice, String> invStatusCol;
    @FXML private TableColumn<Invoice, String> invDateCol;
    @FXML private TableColumn<Invoice, Void>   invActionsCol;

    // ── Queue ─────────────────────────────────────────────────────────────────
    @FXML private TableView<Queue>    queueTable;
    @FXML private TableColumn<Queue, Long>   queueIdCol;
    @FXML private TableColumn<Queue, String> queuePatCol;
    @FXML private TableColumn<Queue, String> queueDocCol;
    @FXML private TableColumn<Queue, String> queueStatusCol;
    @FXML private TableColumn<Queue, String> queueTimeCol;
    @FXML private TableColumn<Queue, Void>   queueActionsCol;

    // ── Staff (Admin) ─────────────────────────────────────────────────────────
    @FXML private TextField              doctorSearchField;
    @FXML private TableView<Doctor>      doctorStaffTable;
    @FXML private TableColumn<Doctor, Long>   drIdCol;
    @FXML private TableColumn<Doctor, String> drNameCol;
    @FXML private TableColumn<Doctor, String> drSpecCol;
    @FXML private TableColumn<Doctor, String> drEmailCol;
    @FXML private TableColumn<Doctor, String> drPhoneCol;
    @FXML private TableColumn<Doctor, String> drFloorCol;
    @FXML private TableColumn<Doctor, String> drStatusCol;
    @FXML private TableColumn<Doctor, Void>   drActionsCol;

    @FXML private TextField                    receptionistSearchField;
    @FXML private TableView<Receptionist>      receptionistStaffTable;
    @FXML private TableColumn<Receptionist, Long>   recIdCol;
    @FXML private TableColumn<Receptionist, String> recNameCol;
    @FXML private TableColumn<Receptionist, String> recEmailCol;
    @FXML private TableColumn<Receptionist, String> recPhoneCol;
    @FXML private TableColumn<Receptionist, String> recStatusCol;
    @FXML private TableColumn<Receptionist, Void>   recActionsCol;

    // ── Reports (Admin) ───────────────────────────────────────────────────────
    @FXML private Label rptPatients;
    @FXML private Label rptDoctors;
    @FXML private Label rptReceptionists;
    @FXML private Label rptAppointments;
    @FXML private Label rptRevenuePaid;
    @FXML private Label rptRevenuePending;
    @FXML private Label rptInvPaid;
    @FXML private Label rptInvPending;
    @FXML private Label rptInvCancelled;
    @FXML private TableView<Map.Entry<String, Long>>  apptBreakdownTable;
    @FXML private TableColumn<Map.Entry<String, Long>, String> apptBreakStatusCol;
    @FXML private TableColumn<Map.Entry<String, Long>, String> apptBreakCountCol;

    // ── Observable Data ───────────────────────────────────────────────────────
    private final ObservableList<Patient>     patientData     = FXCollections.observableArrayList();
    private final ObservableList<Appointment> appointmentData = FXCollections.observableArrayList();
    private final ObservableList<Invoice>     invoiceData     = FXCollections.observableArrayList();
    private final ObservableList<Queue>       queueData       = FXCollections.observableArrayList();
    private final ObservableList<Doctor>      doctorStaffData = FXCollections.observableArrayList();
    private final ObservableList<Receptionist> recStaffData   = FXCollections.observableArrayList();
    private final ObservableList<Map.Entry<String, Long>> apptBreakData = FXCollections.observableArrayList();

    private List<Button> navButtons;
    private SessionManager session;
    private boolean isAdmin;
    private boolean isDoctor;

    /** Lookup caches: id → "First Last" — populated when patient/doctor data loads */
    private final Map<Long, String> patientNameCache = new HashMap<>();
    private final Map<Long, String> doctorNameCache  = new HashMap<>();

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter TM_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    // ═══════════════════════════════════════════════════
    //  INIT
    // ═══════════════════════════════════════════════════

    @FXML
    public void initialize() {
        session  = SessionManager.getInstance();
        isAdmin  = session.isAdmin();
        isDoctor = session.isDoctor();

        navButtons = Arrays.asList(dashboardBtn, patientsBtn, appointmentsBtn,
                invoicesBtn, queueBtn, staffBtn, reportsBtn);

        sidebarUserName.setText(session.getUserName() != null ? session.getUserName() : "User");
        sidebarUserRole.setText(session.getUserRole() != null ? session.getUserRole() : "USER");
        dateTimeLabel.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy")));

        // Admin-only sidebar items
        if (isAdmin) {
            adminSectionLabel.setVisible(true); adminSectionLabel.setManaged(true);
            staffBtn.setVisible(true);          staffBtn.setManaged(true);
            reportsBtn.setVisible(true);        reportsBtn.setManaged(true);
        }

        // Doctor view — appointments subtitle
        if (isDoctor && apptSubtitle != null) {
            apptSubtitle.setText("Your appointments only — Doctor #" + session.getDoctorId());
        }

        // Doctors don't see the New Appointment button (handled per-role below)

        setupDashboardTable();
        setupPatientTable();
        setupAppointmentTable();
        setupInvoiceTable();
        setupQueueTable();
        setupDoctorStaffTable();
        setupReceptionistStaffTable();
        setupReportsTable();

        // Pre-fetch name caches so all table columns resolve real names immediately
        runAsync(() -> {
            try {
                List<Patient> pats = ApiService.getAllPatients();
                List<Doctor>  docs = ApiService.adminGetAllDoctors();
                Map<Long, String> pCache = new HashMap<>();
                Map<Long, String> dCache = new HashMap<>();
                for (Patient p : pats) if (p.getPatientId() != null)
                    pCache.put(p.getPatientId(), p.getFirstName() + " " + p.getLastName());
                for (Doctor d : docs) if (d.getDoctorId() != null)
                    dCache.put(d.getDoctorId(), "Dr. " + d.getFirstName() + " " + d.getLastName());
                Platform.runLater(() -> {
                    patientNameCache.putAll(pCache);
                    doctorNameCache.putAll(dCache);
                });
            } catch (Exception ignored) {}
        });

        showDashboard();
    }

    // ═══════════════════════════════════════════════════
    //  NAVIGATION
    // ═══════════════════════════════════════════════════

    private void showPage(VBox page, Button activeBtn, String title) {
        List<VBox> all = Arrays.asList(dashboardPage, patientsPage, appointmentsPage,
                invoicesPage, queuePage, staffPage, reportsPage);
        for (VBox p : all) { p.setVisible(false); p.setManaged(false); }
        for (Button b : navButtons) b.getStyleClass().setAll("sidebar-btn");
        page.setVisible(true); page.setManaged(true);
        activeBtn.getStyleClass().setAll("sidebar-btn", "sidebar-active");
        pageTitle.setText(title);
    }

    @FXML public void showDashboard()    { showPage(dashboardPage,    dashboardBtn,    "Dashboard Overview");       loadDashboardSummary(); }
    @FXML public void showPatients()     { showPage(patientsPage,      patientsBtn,     "Patient Management");       loadPatientData(); }
    @FXML public void showAppointments() { showPage(appointmentsPage,  appointmentsBtn, "Appointment Scheduling");   loadAppointmentData(); }
    @FXML public void showInvoices()     { showPage(invoicesPage,      invoicesBtn,     "Invoicing & Billing");      loadInvoiceData(); }
    @FXML public void showQueue()        { showPage(queuePage,         queueBtn,        "Queue Management");         loadQueueData(); }
    @FXML public void showStaff()        { showPage(staffPage,         staffBtn,        "Staff Management");         loadStaffData(); }
    @FXML public void showReports()      { showPage(reportsPage,       reportsBtn,      "Analytics & Reports");      loadReportsData(); }

    @FXML
    public void handleLogout() {
        SessionManager.getInstance().clearSession();
        try { MedPlazaSuiteFXApplication.showLoginView(); }
        catch (Exception e) { e.printStackTrace(); }
    }

    // ═══════════════════════════════════════════════════
    //  DASHBOARD SUMMARY
    // ═══════════════════════════════════════════════════

    private void loadDashboardSummary() {
        runAsync(() -> {
            try {
                List<Patient>     pats   = ApiService.getAllPatients();
                List<Appointment> appts  = ApiService.getAllAppointments();
                List<Invoice>     invs   = ApiService.getAllInvoices();
                List<Queue>       queues = ApiService.getAllQueueEntries();
                List<Doctor>      docs   = ApiService.adminGetAllDoctors();
                LocalDate today = LocalDate.now();

                // Refresh name caches
                Map<Long, String> pCache = new HashMap<>();
                Map<Long, String> dCache = new HashMap<>();
                for (Patient p : pats) if (p.getPatientId() != null)
                    pCache.put(p.getPatientId(), p.getFirstName() + " " + p.getLastName());
                for (Doctor d : docs) if (d.getDoctorId() != null)
                    dCache.put(d.getDoctorId(), "Dr. " + d.getFirstName() + " " + d.getLastName());

                long todayCount   = appts.stream().filter(a -> today.equals(a.getAppointmentDate())).count();
                long pendingCount = invs.stream()
                        .filter(i -> Invoice.PaymentStatus.PENDING.equals(i.getPaymentStatus())).count();

                // Queue list shows real patient names
                List<String> queueItems = queues.stream()
                        .filter(q -> Queue.QueueStatus.WAITING.equals(q.getStatus()) || Queue.QueueStatus.IN_PROGRESS.equals(q.getStatus()))
                        .map(q -> {
                            String patName = pCache.getOrDefault(q.getPatientId(), "Patient #" + q.getPatientId());
                            String docName = dCache.getOrDefault(q.getDoctorId(), "Dr. #" + q.getDoctorId());
                            return "#" + q.getQueueId() + "  " + patName + "  → " + docName + "  [" + q.getStatus() + "]";
                        })
                        .toList();

                Platform.runLater(() -> {
                    patientNameCache.putAll(pCache);
                    doctorNameCache.putAll(dCache);
                    totalPatientsLabel.setText(String.valueOf(pats.size()));
                    appointmentsTodayLabel.setText(String.valueOf(todayCount));
                    pendingInvoicesLabel.setText(String.valueOf(pendingCount));
                    queueSizeLabel.setText(String.valueOf(queues.size()));
                    dashboardQueueList.setItems(FXCollections.observableArrayList(queueItems));

                    // Today's appointments in the mini-table — refresh columns so names resolve
                    List<Appointment> todayAppts = appts.stream()
                            .filter(a -> today.equals(a.getAppointmentDate()))
                            .toList();
                    recentAppointmentsTable.getItems().setAll(todayAppts);
                });
            } catch (Exception e) {
                System.err.println("Dashboard load failed: " + e.getMessage());
            }
        });
    }

    private void setupDashboardTable() {
        rApptDateCol.setCellValueFactory(d -> {
            LocalDate dt = d.getValue().getAppointmentDate();
            return new SimpleStringProperty(dt != null ? dt.format(DT_FMT) : "—");
        });
        rApptTimeCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getAppointmentTime() != null ? d.getValue().getAppointmentTime().toString() : "—"));
        rApptPatCol.setCellValueFactory(d -> {
            Long pid = d.getValue().getPatientId();
            return new SimpleStringProperty(patientNameCache.getOrDefault(pid, "Patient #" + pid));
        });
        rApptStatusCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getStatus() != null ? d.getValue().getStatus().name() : "—"));
    }

    // ═══════════════════════════════════════════════════
    //  PATIENTS
    // ═══════════════════════════════════════════════════

    private void setupPatientTable() {
        patIdCol.setCellValueFactory(d -> new javafx.beans.property.SimpleLongProperty(
                d.getValue().getPatientId() != null ? d.getValue().getPatientId() : 0L).asObject());
        patNameCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFirstName() + " " + d.getValue().getLastName()));
        patDobCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateOfBirth() != null ? d.getValue().getDateOfBirth().format(DT_FMT) : "—"));
        patEmailCol.setCellValueFactory(d -> new SimpleStringProperty(nvl(d.getValue().getEmail())));
        patPhoneCol.setCellValueFactory(d -> new SimpleStringProperty(nvl(d.getValue().getPhoneNumber())));
        patGenderCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getGender() != null ? d.getValue().getGender().name() : "—"));
        patActionsCol.setCellFactory(c -> new TableCell<>() {
            private final Button edit    = new Button("✏ Edit");
            private final Button records = new Button("📋 Records");
            private final Button delete  = new Button("🗑 Delete");
            private final HBox box = new HBox(6, edit, records, delete);
            {
                edit.getStyleClass().add("edit-btn");
                records.getStyleClass().add("secondary-btn");
                delete.getStyleClass().add("danger-btn");
                Tooltip.install(edit,    new Tooltip("Edit this patient's details"));
                Tooltip.install(records, new Tooltip("View full medical history & past consultations"));
                Tooltip.install(delete,  new Tooltip("Permanently remove this patient"));
                edit.setOnAction(e    -> openPatientDialog(getTableView().getItems().get(getIndex())));
                records.setOnAction(e -> openPatientRecords(getTableView().getItems().get(getIndex())));
                delete.setOnAction(e  -> deletePatient(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : box);
            }
        });

        patientTable.setItems(patientData);
        patientSearchField.textProperty().addListener((obs, o, n) -> {
            FilteredList<Patient> filtered = new FilteredList<>(patientData, p -> {
                if (n == null || n.isBlank()) return true;
                String lc = n.toLowerCase();
                return (p.getFirstName() + " " + p.getLastName()).toLowerCase().contains(lc)
                        || (p.getEmail() != null && p.getEmail().toLowerCase().contains(lc))
                        || (p.getPhoneNumber() != null && p.getPhoneNumber().contains(lc));
            });
            patientTable.setItems(filtered);
        });
    }

    private void loadPatientData() {
        runAsync(() -> {
            try {
                List<Patient> data = ApiService.getAllPatients();
                // Refresh name cache
                Map<Long, String> cache = new HashMap<>();
                for (Patient p : data) {
                    if (p.getPatientId() != null)
                        cache.put(p.getPatientId(), p.getFirstName() + " " + p.getLastName());
                }
                Platform.runLater(() -> { patientNameCache.clear(); patientNameCache.putAll(cache); patientData.setAll(data); });
            } catch (Exception e) {
                Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Failed to load patients: " + e.getMessage()));
            }
        });
    }

    @FXML private void handleNewPatient() { openPatientDialog(null); }

    private void openPatientDialog(Patient existing) {
        openDialog("patient-dialog.fxml", existing == null ? "New Patient" : "Edit Patient", ctrl -> {
            if (ctrl instanceof PatientDialogController pdc) {
                pdc.setPatient(existing);
                pdc.setOnSaved(this::loadPatientData);
            }
        });
    }

    private void openPatientRecords(Patient p) {
        openDialog("patient-records-dialog.fxml", "Medical Records", ctrl -> {
            if (ctrl instanceof PatientRecordsController prc) prc.setPatient(p);
        });
    }

    private void deletePatient(Patient p) {
        confirm("Delete patient " + p.getFirstName() + " " + p.getLastName() + "?", () ->
            runAsync(() -> {
                try {
                    ApiService.deletePatient(p.getPatientId());
                    Platform.runLater(() -> { loadPatientData(); toast(ToastNotification.Type.SUCCESS, "Patient removed."); });
                } catch (Exception e) {
                    Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Delete failed: " + e.getMessage()));
                }
            })
        );
    }

    // ═══════════════════════════════════════════════════
    //  APPOINTMENTS
    // ═══════════════════════════════════════════════════

    private void setupAppointmentTable() {
        apptIdCol.setCellValueFactory(d -> new javafx.beans.property.SimpleLongProperty(
                d.getValue().getAppointmentId() != null ? d.getValue().getAppointmentId() : 0L).asObject());
        // Show real patient name from cache, fallback to ID
        apptPatCol.setCellValueFactory(d -> {
            Long pid = d.getValue().getPatientId();
            String name = patientNameCache.getOrDefault(pid, "Patient #" + pid);
            return new SimpleStringProperty(name);
        });
        // Show real doctor name from cache, fallback to ID
        apptDocCol.setCellValueFactory(d -> {
            Long did = d.getValue().getDoctorId();
            String name = doctorNameCache.getOrDefault(did, "Dr. #" + did);
            return new SimpleStringProperty(name);
        });
        apptDateCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getAppointmentDate() != null ? d.getValue().getAppointmentDate().format(DT_FMT) : "—"));
        apptTimeCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getAppointmentTime() != null ? d.getValue().getAppointmentTime().toString() : "—"));
        apptStatusCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getStatus() != null ? d.getValue().getStatus().name() : "—"));
        apptActionsCol.setCellFactory(c -> new TableCell<>() {
            private final Button edit    = new Button("✏ Edit");
            private final Button consult = new Button("🩺 Consult");
            private final Button cancel  = new Button("✘ Cancel");
            private final HBox box       = new HBox(6, edit, consult, cancel);
            {
                edit.getStyleClass().add("edit-btn");
                consult.getStyleClass().add("secondary-btn");
                consult.setStyle("-fx-background-color: #2D6A4F; -fx-text-fill: #B7E4C7; -fx-font-weight: bold;");
                cancel.getStyleClass().add("danger-btn");
                Tooltip.install(edit,    new Tooltip("Edit appointment details"));
                Tooltip.install(consult, new Tooltip("Open consultation form — record diagnosis, drugs, invoice & pharmacy referral"));
                Tooltip.install(cancel,  new Tooltip("Cancel this appointment"));
                edit.setOnAction(e    -> openApptDialog(getTableView().getItems().get(getIndex())));
                consult.setOnAction(e -> openConsultationDialog(getTableView().getItems().get(getIndex())));
                cancel.setOnAction(e  -> cancelAppointment(getTableView().getItems().get(getIndex())));
                if (!isDoctor && !isAdmin) consult.setVisible(false);
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : box);
            }
        });
        appointmentTable.setItems(appointmentData);
        appointmentSearchField.textProperty().addListener((obs, o, n) -> {
            FilteredList<Appointment> f = new FilteredList<>(appointmentData, a -> {
                if (n == null || n.isBlank()) return true;
                String lc = n.toLowerCase();
                String patName = patientNameCache.getOrDefault(a.getPatientId(), "patient #" + a.getPatientId()).toLowerCase();
                String docName = doctorNameCache.getOrDefault(a.getDoctorId(), "dr. #" + a.getDoctorId()).toLowerCase();
                return patName.contains(lc) || docName.contains(lc)
                        || (a.getStatus() != null && a.getStatus().name().toLowerCase().contains(lc));
            });
            appointmentTable.setItems(f);
        });
    }

    private void loadAppointmentData() {
        runAsync(() -> {
            try {
                // Also refresh doctor cache in case doctors weren't loaded yet
                List<Doctor> docs = ApiService.adminGetAllDoctors();
                Map<Long, String> dCache = new HashMap<>();
                for (Doctor d : docs) {
                    if (d.getDoctorId() != null)
                        dCache.put(d.getDoctorId(), "Dr. " + d.getFirstName() + " " + d.getLastName());
                }
                // Doctors see only their own appointments
                List<Appointment> data = (isDoctor && session.getDoctorId() != null)
                        ? ApiService.getAppointmentsByDoctor(session.getDoctorId())
                        : ApiService.getAllAppointments();
                Platform.runLater(() -> {
                    doctorNameCache.clear(); doctorNameCache.putAll(dCache);
                    appointmentData.setAll(data);
                });
            } catch (Exception e) {
                Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Failed to load appointments: " + e.getMessage()));
            }
        });
    }

    @FXML private void handleNewAppointment() { openApptDialog(null); }

    /** Opens the full consultation dialog — pre-loads real patient data from cache or API. */
    private void openConsultationDialog(Appointment appt) {
        runAsync(() -> {
            try {
                // Try from existing patientData first, else fetch
                Patient patient = patientData.stream()
                        .filter(p -> p.getPatientId() != null && p.getPatientId().equals(appt.getPatientId()))
                        .findFirst().orElse(null);
                if (patient == null) {
                    List<Patient> all = ApiService.getAllPatients();
                    patient = all.stream()
                            .filter(p -> p.getPatientId() != null && p.getPatientId().equals(appt.getPatientId()))
                            .findFirst().orElse(null);
                }
                final Patient finalPatient = patient;
                String title = finalPatient != null
                        ? "🩺 Consultation — " + finalPatient.getFirstName() + " " + finalPatient.getLastName()
                        : "🩺 Consultation — Patient #" + appt.getPatientId();
                Platform.runLater(() -> {
                    openDialog("consultation-dialog.fxml", title, ctrl -> {
                        if (ctrl instanceof ConsultationDialogController cdc) {
                            cdc.setAppointmentAndPatient(appt, finalPatient);
                            cdc.setOnSaved(this::loadAppointmentData);
                        }
                    });
                });
            } catch (Exception e) {
                Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Failed to load patient: " + e.getMessage()));
            }
        });
    }

    private void openApptDialog(Appointment existing) {
        openDialog("appointment-dialog.fxml", existing == null ? "Schedule Appointment" : "Edit Appointment", ctrl -> {
            if (ctrl instanceof AppointmentDialogController adc) {
                adc.setAppointment(existing);
                adc.setOnSaved(this::loadAppointmentData);
            }
        });
    }

    private void cancelAppointment(Appointment a) {
        confirm("Cancel this appointment?", () ->
            runAsync(() -> {
                try {
                    ApiService.cancelAppointment(a.getAppointmentId());
                    Platform.runLater(() -> { loadAppointmentData(); toast(ToastNotification.Type.SUCCESS, "Appointment cancelled."); });
                } catch (Exception e) {
                    Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Cancel failed: " + e.getMessage()));
                }
            })
        );
    }

    // ═══════════════════════════════════════════════════
    //  INVOICES
    // ═══════════════════════════════════════════════════

    private void setupInvoiceTable() {
        invIdCol.setCellValueFactory(d -> new javafx.beans.property.SimpleLongProperty(
                d.getValue().getInvoiceId() != null ? d.getValue().getInvoiceId() : 0L).asObject());
        // Show patient name instead of raw ID
        invPatCol.setCellValueFactory(d -> {
            Long pid = d.getValue().getPatientId();
            String name = patientNameCache.getOrDefault(pid, pid != null ? "Patient #" + pid : "—");
            return new SimpleStringProperty(name);
        });
        invAmountCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getAmount() != null ? "KES " + d.getValue().getAmount().toPlainString() : "—"));
        invStatusCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getPaymentStatus() != null ? d.getValue().getPaymentStatus().name() : "—"));
        invDateCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getPaymentDate() != null ? d.getValue().getPaymentDate().format(DT_FMT) : "—"));
        invActionsCol.setCellFactory(c -> new TableCell<>() {
            private final Button edit  = new Button("✏ Edit");
            private final Button print = new Button("🖨 Print");
            private final Button del   = new Button("🗑 Delete");
            private final HBox box = new HBox(6, edit, print, del);
            {
                edit.getStyleClass().add("edit-btn");
                print.getStyleClass().add("secondary-btn");
                del.getStyleClass().add("danger-btn");
                Tooltip.install(edit,  new Tooltip("Edit invoice status or amount"));
                Tooltip.install(print, new Tooltip("Print / Save as PDF"));
                Tooltip.install(del,   new Tooltip("Delete this invoice"));
                edit.setOnAction(e  -> openInvoiceDialog(getTableView().getItems().get(getIndex())));
                print.setOnAction(e -> printInvoice(getTableView().getItems().get(getIndex())));
                del.setOnAction(e   -> deleteInvoice(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : box);
            }
        });
        invoiceTable.setItems(invoiceData);
        invoiceSearchField.textProperty().addListener((obs, o, n) -> {
            FilteredList<Invoice> f = new FilteredList<>(invoiceData, i -> {
                if (n == null || n.isBlank()) return true;
                String lc = n.toLowerCase();
                return String.valueOf(i.getPatientId()).contains(lc)
                        || (i.getPaymentStatus() != null && i.getPaymentStatus().name().toLowerCase().contains(lc));
            });
            invoiceTable.setItems(f);
        });
    }

    private void loadInvoiceData() {
        runAsync(() -> {
            try {
                List<Invoice> data = ApiService.getAllInvoices();
                Platform.runLater(() -> invoiceData.setAll(data));
            } catch (Exception e) {
                Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Failed to load invoices: " + e.getMessage()));
            }
        });
    }

    @FXML private void handleNewInvoice() { openInvoiceDialog(null); }

    private void openInvoiceDialog(Invoice existing) {
        openDialog("invoice-dialog.fxml", existing == null ? "Create Invoice" : "Edit Invoice", ctrl -> {
            if (ctrl instanceof InvoiceDialogController idc) {
                idc.setInvoice(existing);
                idc.setOnSaved(this::loadInvoiceData);
            }
        });
    }

    /** 🖨️ Invoice PDF — uses JavaFX PrinterJob (system print dialog → Save as PDF) */
    private void printInvoice(Invoice inv) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) { toast(ToastNotification.Type.ERROR, "No printer available."); return; }

        // Build a formatted invoice node
        VBox printNode = new VBox(10);
        printNode.setStyle("-fx-background-color: white; -fx-padding: 40; -fx-font-family: 'Arial';");
        printNode.setPrefSize(595, 842); // A4

        Label header = new Label("MedPlaza Suite  —  Invoice");
        header.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1A2A3A;");
        Label divider = new Label("─────────────────────────────────────────────────────");
        divider.setStyle("-fx-text-fill: #888;");

        printNode.getChildren().addAll(
            header, divider,
            infoRow("Invoice #",    String.valueOf(inv.getInvoiceId())),
            infoRow("Patient ID",   String.valueOf(inv.getPatientId())),
            infoRow("Amount",       inv.getAmount() != null ? "$" + inv.getAmount().toPlainString() : "—"),
            infoRow("Status",       inv.getPaymentStatus() != null ? inv.getPaymentStatus().name() : "—"),
            infoRow("Payment Date", inv.getPaymentDate() != null ? inv.getPaymentDate().format(DT_FMT) : "Pending"),
            divider,
            new Label("Thank you for choosing MedPlaza Suite")
        );

        Stage stage = (Stage) invoiceTable.getScene().getWindow();
        boolean ok = job.showPrintDialog(stage);
        if (ok) {
            boolean printed = job.printPage(printNode);
            if (printed) { job.endJob(); toast(ToastNotification.Type.SUCCESS, "Invoice sent to printer."); }
            else toast(ToastNotification.Type.ERROR, "Print failed.");
        }
    }

    private Label infoRow(String label, String value) {
        Label l = new Label(String.format("%-18s  %s", label + ":", value));
        l.setStyle("-fx-font-size: 13px; -fx-text-fill: #333; -fx-font-family: 'Courier New';");
        return l;
    }

    private void deleteInvoice(Invoice inv) {
        confirm("Delete invoice #" + inv.getInvoiceId() + "?", () ->
            runAsync(() -> {
                try {
                    ApiService.deleteInvoice(inv.getInvoiceId());
                    Platform.runLater(() -> { loadInvoiceData(); toast(ToastNotification.Type.SUCCESS, "Invoice deleted."); });
                } catch (Exception e) {
                    Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Delete failed: " + e.getMessage()));
                }
            })
        );
    }

    // ═══════════════════════════════════════════════════
    //  QUEUE
    // ═══════════════════════════════════════════════════

    private void setupQueueTable() {
        queueIdCol.setCellValueFactory(d -> new javafx.beans.property.SimpleLongProperty(
                d.getValue().getQueueId() != null ? d.getValue().getQueueId() : 0L).asObject());
        // Show real patient name
        queuePatCol.setCellValueFactory(d -> {
            Long pid = d.getValue().getPatientId();
            String name = patientNameCache.getOrDefault(pid, pid != null ? "Patient #" + pid : "—");
            return new SimpleStringProperty(name);
        });
        // Show real doctor name
        queueDocCol.setCellValueFactory(d -> {
            Long did = d.getValue().getDoctorId();
            String name = doctorNameCache.getOrDefault(did, did != null ? "Dr. #" + did : "—");
            return new SimpleStringProperty(name);
        });
        queueStatusCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getStatus() != null ? d.getValue().getStatus().name() : "—"));
        queueTimeCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getQueuedAt() != null ? d.getValue().getQueuedAt().toString() : "—"));
        queueActionsCol.setCellFactory(c -> new TableCell<>() {
            private final Button done   = new Button("✔ Done");
            private final Button cancel = new Button("✘ Cancel");
            private final HBox box = new HBox(6, done, cancel);
            {
                done.getStyleClass().add("secondary-btn");
                cancel.getStyleClass().add("danger-btn");
                Tooltip.install(done,   new Tooltip("Mark as completed — patient has been attended to"));
                Tooltip.install(cancel, new Tooltip("Remove patient from the queue"));
                done.setOnAction(e   -> updateQueueStatus(getTableView().getItems().get(getIndex()), "COMPLETED"));
                cancel.setOnAction(e -> updateQueueStatus(getTableView().getItems().get(getIndex()), "CANCELLED"));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : box);
            }
        });
        queueTable.setItems(queueData);
    }

    @FXML
    public void loadQueueData() {
        runAsync(() -> {
            try {
                List<Queue> data = isDoctor && session.getDoctorId() != null
                        ? ApiService.getAllQueueEntries().stream()
                            .filter(q -> session.getDoctorId().equals(q.getDoctorId())).toList()
                        : ApiService.getAllQueueEntries();
                Platform.runLater(() -> queueData.setAll(data));
            } catch (Exception e) {
                Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Failed to load queue: " + e.getMessage()));
            }
        });
    }

    @FXML private void handleAddToQueue() {
        openDialog("queue-dialog.fxml", "Add to Queue", ctrl -> {});
    }

    private void updateQueueStatus(Queue q, String newStatus) {
        runAsync(() -> {
            try {
                ApiService.updateQueueStatus(q.getQueueId(), newStatus);
                Platform.runLater(() -> { loadQueueData(); toast(ToastNotification.Type.SUCCESS, "Queue entry: " + newStatus); });
            } catch (Exception e) {
                Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Update failed: " + e.getMessage()));
            }
        });
    }

    // ═══════════════════════════════════════════════════
    //  STAFF MANAGEMENT (Admin only)
    // ═══════════════════════════════════════════════════

    private void setupDoctorStaffTable() {
        drIdCol.setCellValueFactory(d -> new javafx.beans.property.SimpleLongProperty(
                d.getValue().getDoctorId() != null ? d.getValue().getDoctorId() : 0L).asObject());
        drNameCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFirstName() + " " + d.getValue().getLastName()));
        drSpecCol.setCellValueFactory(d -> new SimpleStringProperty(nvl(d.getValue().getSpecialization())));
        drEmailCol.setCellValueFactory(d -> new SimpleStringProperty(nvl(d.getValue().getEmail())));
        drPhoneCol.setCellValueFactory(d -> new SimpleStringProperty(nvl(d.getValue().getPhoneNumber())));
        drFloorCol.setCellValueFactory(d -> new SimpleStringProperty(nvl(d.getValue().getOfficeFloor())));
        drStatusCol.setCellValueFactory(d -> new SimpleStringProperty(
                Boolean.TRUE.equals(d.getValue().getIsActive()) ? "✅" : "❌"));
        drActionsCol.setCellFactory(c -> new TableCell<>() {
            private final Button edit   = new Button("✏ Edit");
            private final Button toggle = new Button("⏯ Toggle");
            private final Button del    = new Button("🗑 Remove");
            private final HBox box = new HBox(6, edit, toggle, del);
            {
                edit.getStyleClass().add("edit-btn");
                toggle.getStyleClass().add("secondary-btn");
                del.getStyleClass().add("danger-btn");
                Tooltip.install(edit,   new Tooltip("Edit doctor profile — name, specialization, contact"));
                Tooltip.install(toggle, new Tooltip("Activate / Deactivate this doctor's account"));
                Tooltip.install(del,    new Tooltip("Permanently deregister this doctor"));
                edit.setOnAction(e   -> openDoctorDialog(getTableView().getItems().get(getIndex())));
                toggle.setOnAction(e -> toggleDoctorStatus(getTableView().getItems().get(getIndex())));
                del.setOnAction(e    -> deleteDoctor(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : box);
            }
        });
        doctorStaffTable.setItems(doctorStaffData);
        doctorSearchField.textProperty().addListener((obs, o, n) -> {
            FilteredList<Doctor> f = new FilteredList<>(doctorStaffData, d -> {
                if (n == null || n.isBlank()) return true;
                String lc = n.toLowerCase();
                return (d.getFirstName() + " " + d.getLastName()).toLowerCase().contains(lc)
                        || (d.getEmail() != null && d.getEmail().toLowerCase().contains(lc))
                        || (d.getSpecialization() != null && d.getSpecialization().toLowerCase().contains(lc));
            });
            doctorStaffTable.setItems(f);
        });
    }

    private void setupReceptionistStaffTable() {
        recIdCol.setCellValueFactory(d -> new javafx.beans.property.SimpleLongProperty(
                d.getValue().getReceptionistId() != null ? d.getValue().getReceptionistId() : 0L).asObject());
        recNameCol.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFirstName() + " " + d.getValue().getLastName()));
        recEmailCol.setCellValueFactory(d -> new SimpleStringProperty(nvl(d.getValue().getEmail())));
        recPhoneCol.setCellValueFactory(d -> new SimpleStringProperty(nvl(d.getValue().getPhoneNumber())));
        recStatusCol.setCellValueFactory(d -> new SimpleStringProperty(
                Boolean.TRUE.equals(d.getValue().getIsActive()) ? "✅" : "❌"));
        recActionsCol.setCellFactory(c -> new TableCell<>() {
            private final Button edit   = new Button("✏ Edit");
            private final Button toggle = new Button("⏯ Toggle");
            private final Button del    = new Button("🗑 Remove");
            private final HBox box = new HBox(6, edit, toggle, del);
            {
                edit.getStyleClass().add("edit-btn");
                toggle.getStyleClass().add("secondary-btn");
                del.getStyleClass().add("danger-btn");
                Tooltip.install(edit,   new Tooltip("Edit receptionist profile — name, phone, contact"));
                Tooltip.install(toggle, new Tooltip("Activate / Deactivate this receptionist's account"));
                Tooltip.install(del,    new Tooltip("Permanently deregister this receptionist"));
                edit.setOnAction(e   -> openReceptionistDialog(getTableView().getItems().get(getIndex())));
                toggle.setOnAction(e -> toggleReceptionistStatus(getTableView().getItems().get(getIndex())));
                del.setOnAction(e    -> deleteReceptionist(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : box);
            }
        });
        receptionistStaffTable.setItems(recStaffData);
        receptionistSearchField.textProperty().addListener((obs, o, n) -> {
            FilteredList<Receptionist> f = new FilteredList<>(recStaffData, r -> {
                if (n == null || n.isBlank()) return true;
                String lc = n.toLowerCase();
                return (r.getFirstName() + " " + r.getLastName()).toLowerCase().contains(lc)
                        || (r.getEmail() != null && r.getEmail().toLowerCase().contains(lc));
            });
            receptionistStaffTable.setItems(f);
        });
    }

    private void loadStaffData() {
        runAsync(() -> {
            try {
                List<Doctor>      docs = ApiService.adminGetAllDoctors();
                List<Receptionist> recs = ApiService.adminGetAllReceptionists();
                Platform.runLater(() -> { doctorStaffData.setAll(docs); recStaffData.setAll(recs); });
            } catch (Exception e) {
                Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Failed to load staff: " + e.getMessage()));
            }
        });
    }

    @FXML private void handleRegisterDoctor()      { openDoctorDialog(null); }
    @FXML private void handleRegisterReceptionist() { openReceptionistDialog(null); }

    private void openDoctorDialog(Doctor existing) {
        openDialog("staff-doctor-dialog.fxml", existing == null ? "Register Doctor" : "Edit Doctor", ctrl -> {
            if (ctrl instanceof StaffDoctorDialogController sdc) {
                sdc.setDoctor(existing);
                sdc.setOnSaved(this::loadStaffData);
            }
        });
    }

    private void openReceptionistDialog(Receptionist existing) {
        openDialog("staff-receptionist-dialog.fxml", existing == null ? "Register Receptionist" : "Edit Receptionist", ctrl -> {
            if (ctrl instanceof StaffReceptionistDialogController src) {
                src.setReceptionist(existing);
                src.setOnSaved(this::loadStaffData);
            }
        });
    }

    private void toggleDoctorStatus(Doctor d) {
        boolean newStatus = !Boolean.TRUE.equals(d.getIsActive());
        runAsync(() -> {
            try {
                ApiService.adminToggleDoctorStatus(d.getDoctorId(), newStatus);
                Platform.runLater(() -> { loadStaffData(); toast(ToastNotification.Type.SUCCESS,
                        "Doctor " + (newStatus ? "activated" : "deactivated") + "."); });
            } catch (Exception e) {
                Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Toggle failed: " + e.getMessage()));
            }
        });
    }

    private void deleteDoctor(Doctor d) {
        confirm("Permanently deregister Dr. " + d.getFirstName() + " " + d.getLastName() + "?", () ->
            runAsync(() -> {
                try {
                    ApiService.adminDeleteDoctor(d.getDoctorId());
                    Platform.runLater(() -> { loadStaffData(); toast(ToastNotification.Type.SUCCESS, "Doctor deregistered."); });
                } catch (Exception e) {
                    Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Delete failed: " + e.getMessage()));
                }
            })
        );
    }

    private void toggleReceptionistStatus(Receptionist r) {
        boolean newStatus = !Boolean.TRUE.equals(r.getIsActive());
        runAsync(() -> {
            try {
                ApiService.adminToggleReceptionistStatus(r.getReceptionistId(), newStatus);
                Platform.runLater(() -> { loadStaffData(); toast(ToastNotification.Type.SUCCESS,
                        "Receptionist " + (newStatus ? "activated" : "deactivated") + "."); });
            } catch (Exception e) {
                Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Toggle failed: " + e.getMessage()));
            }
        });
    }

    private void deleteReceptionist(Receptionist r) {
        confirm("Permanently deregister " + r.getFirstName() + " " + r.getLastName() + "?", () ->
            runAsync(() -> {
                try {
                    ApiService.adminDeleteReceptionist(r.getReceptionistId());
                    Platform.runLater(() -> { loadStaffData(); toast(ToastNotification.Type.SUCCESS, "Receptionist deregistered."); });
                } catch (Exception e) {
                    Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Delete failed: " + e.getMessage()));
                }
            })
        );
    }

    // ═══════════════════════════════════════════════════
    //  REPORTS (Admin only)
    // ═══════════════════════════════════════════════════

    private void setupReportsTable() {
        apptBreakStatusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKey()));
        apptBreakCountCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getValue())));
        apptBreakdownTable.setItems(apptBreakData);
    }

    @FXML
    public void loadReportsData() {
        runAsync(() -> {
            try {
                Map<String, Object> summary  = ApiService.getReportSummary();
                Map<String, Object> revenue  = ApiService.getRevenueBreakdown();
                Map<String, Object> apptRpt  = ApiService.getAppointmentBreakdown();

                Platform.runLater(() -> {
                    // Summary
                    rptPatients.setText(String.valueOf(summary.getOrDefault("totalPatients", "—")));
                    rptDoctors.setText(String.valueOf(summary.getOrDefault("activeDoctors", "—")));
                    rptReceptionists.setText(String.valueOf(summary.getOrDefault("totalReceptionists", "—")));
                    rptAppointments.setText(String.valueOf(summary.getOrDefault("totalAppointments", "—")));

                    // Revenue
                    Object paid = summary.get("totalRevenuePaid");
                    Object pend = summary.get("totalRevenuePending");
                    rptRevenuePaid.setText(paid != null ? "$" + paid : "$—");
                    rptRevenuePending.setText(pend != null ? "$" + pend : "$—");

                    // Invoice breakdown
                    rptInvPaid.setText(String.valueOf(revenue.getOrDefault("paid", "—")));
                    rptInvPending.setText(String.valueOf(revenue.getOrDefault("pending", "—")));
                    rptInvCancelled.setText(String.valueOf(revenue.getOrDefault("cancelled", "—")));

                    // Appointment breakdown table
                    Object byStatus = apptRpt.get("byStatus");
                    if (byStatus instanceof Map<?, ?> m) {
                        apptBreakData.clear();
                        m.forEach((k, v) -> apptBreakData.add(
                                Map.entry(String.valueOf(k), ((Number) v).longValue())));
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> toast(ToastNotification.Type.ERROR, "Failed to load reports: " + e.getMessage()));
            }
        });
    }

    // ═══════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════

    /** Open a modal dialog by FXML name. controllerConsumer receives the FXML controller for setup. */
    private void openDialog(String fxmlName, String title, java.util.function.Consumer<Object> setup) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlName));
            VBox root = loader.load();
            Object ctrl = loader.getController();
            setup.accept(ctrl);
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.getScene().getStylesheets().add(
                    getClass().getResource("styles.css").toExternalForm());
            stage.showAndWait();
        } catch (IOException e) {
            toast(ToastNotification.Type.ERROR, "Could not open dialog: " + e.getMessage());
        }
    }

    private void confirm(String msg, Runnable onConfirm) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.OK, ButtonType.CANCEL);
        a.showAndWait().ifPresent(b -> { if (b == ButtonType.OK) onConfirm.run(); });
    }

    private void toast(ToastNotification.Type type, String msg) {
        Stage s = (Stage) pageTitle.getScene().getWindow();
        ToastNotification.show(s, msg, type);
    }

    private void runAsync(Runnable r) {
        new Thread(r, "async-" + System.currentTimeMillis()).start();
    }

    private static String nvl(String s) { return s != null ? s : "—"; }
}