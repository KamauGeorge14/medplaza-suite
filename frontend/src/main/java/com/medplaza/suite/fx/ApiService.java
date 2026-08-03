package com.medplaza.suite.fx;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.medplaza.suite.dto.LoginRequest;
import com.medplaza.suite.model.*;
import org.apache.hc.core5.http.ParseException;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Service layer that maps high-level operations to REST API calls.
 * All network calls should be made on a background thread from the controller.
 */
public class ApiService {

    private static final String BASE = "http://localhost:8080";
    private static final ObjectMapper mapper;

    static {
        mapper = new ObjectMapper();
        mapper.findAndRegisterModules(); // handles LocalDate, LocalTime, etc.
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  AUTH
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    /**
     * Calls POST /api/auth/login and returns the full response map.
     * Keys: "success" (Boolean), "token" (String), "role" (String), "email" (String), "message" (String)
     */
    public static Map<String, Object> login(LoginRequest request) throws IOException, ParseException {
        try {
            return HttpClientUtil.postJson(BASE + "/api/auth/login", request);
        } catch (Exception e) {
            System.err.println("Login call failed: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  PATIENTS
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    public static List<Patient> getAllPatients() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/patients");
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), new TypeReference<>() {});
        }
        System.err.println("Failed to load patients: " + resp.get("message"));
        return List.of();
    }

    public static Patient createPatient(Patient patient) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.postJson(BASE + "/api/patients", patient);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), Patient.class);
        }
        throw new IOException("Create patient failed: " + resp.get("message"));
    }

    public static Patient updatePatient(Long id, Patient patient) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.putJson(BASE + "/api/patients/" + id, patient);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), Patient.class);
        }
        throw new IOException("Update patient failed: " + resp.get("message"));
    }

    public static void deletePatient(Long id) throws IOException, ParseException {
        HttpClientUtil.deleteJson(BASE + "/api/patients/" + id);
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  APPOINTMENTS
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    public static void cancelAppointment(Long id) throws IOException, ParseException {
        HttpClientUtil.putJson(BASE + "/api/appointments/" + id + "/cancel", Map.of());
    }

    public static List<Appointment> getAllAppointments() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/appointments");
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), new TypeReference<>() {});
        }
        return List.of();
    }

    public static List<Appointment> getTodayAppointments() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/appointments/today");
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), new TypeReference<>() {});
        }
        return List.of();
    }

    public static Appointment createAppointment(Appointment appointment) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.postJson(BASE + "/api/appointments", appointment);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), Appointment.class);
        }
        throw new IOException("Create appointment failed: " + resp.get("message"));
    }

    public static Appointment updateAppointment(Long id, Appointment appointment) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.putJson(BASE + "/api/appointments/" + id, appointment);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), Appointment.class);
        }
        throw new IOException("Update appointment failed: " + resp.get("message"));
    }

    public static void deleteAppointment(Long id) throws IOException, ParseException {
        HttpClientUtil.deleteJson(BASE + "/api/appointments/" + id);
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  INVOICES
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    public static List<Invoice> getAllInvoices() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/invoices");
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), new TypeReference<>() {});
        }
        return List.of();
    }

    public static List<Invoice> getPendingInvoices() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/invoices/pending");
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), new TypeReference<>() {});
        }
        return List.of();
    }

    public static Invoice createInvoice(Invoice invoice) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.postJson(BASE + "/api/invoices", invoice);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), Invoice.class);
        }
        throw new IOException("Create invoice failed: " + resp.get("message"));
    }

    public static Invoice updateInvoice(Long id, Invoice invoice) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.putJson(BASE + "/api/invoices/" + id, invoice);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), Invoice.class);
        }
        throw new IOException("Update invoice failed: " + resp.get("message"));
    }

    public static void deleteInvoice(Long id) throws IOException, ParseException {
        HttpClientUtil.deleteJson(BASE + "/api/invoices/" + id);
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  QUEUE
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    public static List<Queue> getQueue() throws IOException, ParseException {
        return getAllQueueEntries();
    }

    public static List<Queue> getAllQueueEntries() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/queue");
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), new TypeReference<>() {});
        }
        return List.of();
    }

    public static Queue addToQueue(Queue entry) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.postJson(BASE + "/api/queue", entry);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), Queue.class);
        }
        throw new IOException("Add to queue failed: " + resp.get("message"));
    }

    public static void updateQueueStatus(Long queueId, String status) throws IOException, ParseException {
        HttpClientUtil.putJson(BASE + "/api/queue/" + queueId + "/status?status=" + status, Map.of());
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  DOCTORS (for combo boxes)
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    public static List<Doctor> getAllDoctors() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/doctors");
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), new TypeReference<>() {});
        }
        return List.of();
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  ADMIN â€” DOCTOR MANAGEMENT
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    public static List<Doctor> adminGetAllDoctors() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/admin/doctors");
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), new TypeReference<>() {});
        }
        return List.of();
    }

    public static Doctor adminRegisterDoctor(Map<String, String> body) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.postJson(BASE + "/api/admin/doctors", body);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), Doctor.class);
        }
        throw new IOException("Register doctor failed: " + resp.get("message"));
    }

    public static Doctor adminUpdateDoctor(Long id, Map<String, String> body) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.putJson(BASE + "/api/admin/doctors/" + id, body);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), Doctor.class);
        }
        throw new IOException("Update doctor failed: " + resp.get("message"));
    }

    public static void adminDeleteDoctor(Long id) throws IOException, ParseException {
        HttpClientUtil.deleteJson(BASE + "/api/admin/doctors/" + id);
    }

    public static void adminToggleDoctorStatus(Long id, boolean active) throws IOException, ParseException {
        HttpClientUtil.putJson(BASE + "/api/admin/doctors/" + id + "/status?isActive=" + active, Map.of());
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  ADMIN â€” RECEPTIONIST MANAGEMENT
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    public static List<com.medplaza.suite.model.Receptionist> adminGetAllReceptionists()
            throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/admin/receptionists");
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"),
                    new TypeReference<List<com.medplaza.suite.model.Receptionist>>() {});
        }
        return List.of();
    }

    public static com.medplaza.suite.model.Receptionist adminRegisterReceptionist(Map<String, String> body)
            throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.postJson(BASE + "/api/admin/receptionists", body);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), com.medplaza.suite.model.Receptionist.class);
        }
        throw new IOException("Register receptionist failed: " + resp.get("message"));
    }

    public static com.medplaza.suite.model.Receptionist adminUpdateReceptionist(Long id, Map<String, String> body)
            throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.putJson(BASE + "/api/admin/receptionists/" + id, body);
        if (isSuccess(resp)) {
            return mapper.convertValue(resp.get("data"), com.medplaza.suite.model.Receptionist.class);
        }
        throw new IOException("Update receptionist failed: " + resp.get("message"));
    }

    public static void adminDeleteReceptionist(Long id) throws IOException, ParseException {
        HttpClientUtil.deleteJson(BASE + "/api/admin/receptionists/" + id);
    }

    public static void adminToggleReceptionistStatus(Long id, boolean active) throws IOException, ParseException {
        HttpClientUtil.putJson(BASE + "/api/admin/receptionists/" + id + "/status?isActive=" + active, Map.of());
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  REPORTS (admin only)
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    public static Map<String, Object> getReportSummary() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/admin/reports/summary");
        return isSuccess(resp) && resp.get("data") instanceof Map
                ? (Map<String, Object>) resp.get("data") : Map.of();
    }

    public static Map<String, Object> getAppointmentBreakdown() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/admin/reports/appointments");
        return isSuccess(resp) && resp.get("data") instanceof Map
                ? (Map<String, Object>) resp.get("data") : Map.of();
    }

    public static Map<String, Object> getRevenueBreakdown() throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/admin/reports/revenue");
        return isSuccess(resp) && resp.get("data") instanceof Map
                ? (Map<String, Object>) resp.get("data") : Map.of();
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  MEDICAL HISTORY & VISIT RECORDS
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    public static MedicalHistory getMedicalHistory(Long patientId) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/patients/" + patientId + "/medical-history");
        return isSuccess(resp) ? mapper.convertValue(resp.get("data"), MedicalHistory.class) : null;
    }

    public static void updateMedicalHistory(Long patientId, Map<String, String> body) throws IOException, ParseException {
        HttpClientUtil.putJson(BASE + "/api/patients/" + patientId + "/medical-history", body);
    }

    public static List<VisitRecord> getVisitRecords(Long patientId) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/patients/" + patientId + "/visit-records");
        return isSuccess(resp) ? mapper.convertValue(resp.get("data"), new TypeReference<>() {}) : List.of();
    }

    public static VisitRecord addVisitRecord(Long patientId, Map<String, String> body) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.postJson(BASE + "/api/patients/" + patientId + "/visit-records", body);
        if (isSuccess(resp)) return mapper.convertValue(resp.get("data"), VisitRecord.class);
        throw new IOException("Add visit record failed: " + resp.get("message"));
    }

    public static void deleteVisitRecord(Long patientId, Long recordId) throws IOException, ParseException {
        HttpClientUtil.deleteJson(BASE + "/api/patients/" + patientId + "/visit-records/" + recordId);
    }

    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•
    //  DOCTOR-FILTERED APPOINTMENTS
    // â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•â•

    public static List<Appointment> getAppointmentsByDoctor(Long doctorId) throws IOException, ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/appointments?doctorId=" + doctorId);
        return isSuccess(resp) ? mapper.convertValue(resp.get("data"), new TypeReference<>() {}) : List.of();
    }

    // HELPER
    @SuppressWarnings("unchecked")
    private static boolean isSuccess(Map<String, Object> resp) {
        return resp != null && resp.containsKey("success") && Boolean.TRUE.equals(resp.get("success"));
    }

    // CONSULTATIONS
    public static com.medplaza.suite.model.Consultation createConsultation(com.medplaza.suite.model.Consultation c) throws IOException, org.apache.hc.core5.http.ParseException {
        Map<String, Object> resp = HttpClientUtil.postJson(BASE + "/api/consultations", c);
        if (isSuccess(resp)) return mapper.convertValue(resp.get("data"), com.medplaza.suite.model.Consultation.class);
        throw new IOException("Save consultation failed: " + (resp != null ? resp.get("message") : "null response"));
    }

    public static List<com.medplaza.suite.model.Consultation> getConsultationsByPatient(Long patientId) throws IOException, org.apache.hc.core5.http.ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/consultations/patient/" + patientId);
        if (isSuccess(resp)) return mapper.convertValue(resp.get("data"), new com.fasterxml.jackson.core.type.TypeReference<List<com.medplaza.suite.model.Consultation>>() {});
        return List.of();
    }

    public static List<com.medplaza.suite.model.Consultation> getConsultationsByDoctor(Long doctorId) throws IOException, org.apache.hc.core5.http.ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/consultations/doctor/" + doctorId);
        if (isSuccess(resp)) return mapper.convertValue(resp.get("data"), new com.fasterxml.jackson.core.type.TypeReference<List<com.medplaza.suite.model.Consultation>>() {});
        return List.of();
    }

    public static com.medplaza.suite.model.Consultation updateConsultation(Long id, com.medplaza.suite.model.Consultation c) throws IOException, org.apache.hc.core5.http.ParseException {
        Map<String, Object> resp = HttpClientUtil.putJson(BASE + "/api/consultations/" + id, c);
        if (isSuccess(resp)) return mapper.convertValue(resp.get("data"), com.medplaza.suite.model.Consultation.class);
        throw new IOException("Update failed: " + (resp != null ? resp.get("message") : "null"));
    }

    public static com.medplaza.suite.model.Consultation getConsultationByAppointment(Long appointmentId) throws IOException, org.apache.hc.core5.http.ParseException {
        Map<String, Object> resp = HttpClientUtil.getJson(BASE + "/api/consultations/appointment/" + appointmentId);
        if (isSuccess(resp) && resp.get("data") != null) {
            return mapper.convertValue(resp.get("data"), com.medplaza.suite.model.Consultation.class);
        }
        return null;
    }
}