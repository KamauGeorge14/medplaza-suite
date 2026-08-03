package com.medplaza.suite.controller;

import com.medplaza.suite.dto.ApiResponse;
import com.medplaza.suite.dto.PatientRegistrationDto;
import com.medplaza.suite.model.MedicalHistory;
import com.medplaza.suite.model.Patient;
import com.medplaza.suite.model.VisitRecord;
import com.medplaza.suite.repository.VisitRecordRepository;
import com.medplaza.suite.service.PatientManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    @Autowired private PatientManagementService patientService;
    @Autowired private VisitRecordRepository    visitRecordRepository;

    // ─── CREATE ──────────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<ApiResponse> createPatient(@RequestBody PatientRegistrationDto dto) {
        try {
            Patient patient = patientService.registerPatient(dto);
            return ResponseEntity.ok(new ApiResponse(true, "Patient registered successfully", patient));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerPatient(@RequestBody PatientRegistrationDto dto) {
        return createPatient(dto);
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<ApiResponse> getAllActivePatients() {
        try {
            List<Patient> patients = patientService.getAllActivePatients();
            return ResponseEntity.ok(new ApiResponse(true, "Patients retrieved successfully", patients));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve patients: " + e.getMessage()));
        }
    }

    @GetMapping("/{patientId}")
    public ResponseEntity<ApiResponse> getPatientById(@PathVariable Long patientId) {
        try {
            Patient patient = patientService.getPatientById(patientId);
            return ResponseEntity.ok(new ApiResponse(true, "Patient retrieved successfully", patient));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchPatients(@RequestParam String name) {
        try {
            List<Patient> patients = patientService.searchPatients(name);
            return ResponseEntity.ok(new ApiResponse(true, "Search completed", patients));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Search failed: " + e.getMessage()));
        }
    }

    @GetMapping("/count/active")
    public ResponseEntity<ApiResponse> getActivePatientsCount() {
        try {
            Long count = patientService.getActivePatientsCount();
            return ResponseEntity.ok(new ApiResponse(true, "Count retrieved", count));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Failed: " + e.getMessage()));
        }
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    @PutMapping("/{patientId}")
    public ResponseEntity<ApiResponse> updatePatient(@PathVariable Long patientId,
                                                     @RequestBody PatientRegistrationDto updateDto) {
        try {
            Patient patient = patientService.updatePatient(patientId, updateDto);
            return ResponseEntity.ok(new ApiResponse(true, "Patient updated successfully", patient));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{patientId}/deactivate")
    public ResponseEntity<ApiResponse> deactivatePatient(@PathVariable Long patientId) {
        try {
            patientService.deactivatePatient(patientId);
            return ResponseEntity.ok(new ApiResponse(true, "Patient deactivated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{patientId}/activate")
    public ResponseEntity<ApiResponse> activatePatient(@PathVariable Long patientId) {
        try {
            patientService.activatePatient(patientId);
            return ResponseEntity.ok(new ApiResponse(true, "Patient activated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    @DeleteMapping("/{patientId}")
    public ResponseEntity<ApiResponse> deletePatient(@PathVariable Long patientId) {
        try {
            patientService.deactivatePatient(patientId);
            return ResponseEntity.ok(new ApiResponse(true, "Patient deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // ─── MEDICAL HISTORY ──────────────────────────────────────────────────────

    @GetMapping("/{patientId}/medical-history")
    public ResponseEntity<ApiResponse> getMedicalHistory(@PathVariable Long patientId) {
        try {
            MedicalHistory history = patientService.getMedicalHistory(patientId);
            return ResponseEntity.ok(new ApiResponse(true, "Medical history retrieved", history));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{patientId}/medical-history")
    public ResponseEntity<ApiResponse> updateMedicalHistory(@PathVariable Long patientId,
                                                            @RequestBody MedicalHistory medicalHistory) {
        try {
            MedicalHistory updated = patientService.updateMedicalHistory(patientId, medicalHistory);
            return ResponseEntity.ok(new ApiResponse(true, "Medical history updated", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // ─── VISIT RECORDS ────────────────────────────────────────────────────────

    @GetMapping("/{patientId}/visit-records")
    public ResponseEntity<ApiResponse> getVisitRecords(@PathVariable Long patientId) {
        try {
            List<VisitRecord> records = visitRecordRepository.findByPatientIdOrderByVisitDateDesc(patientId);
            return ResponseEntity.ok(new ApiResponse(true, "Visit records retrieved", records));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/{patientId}/visit-records")
    public ResponseEntity<ApiResponse> addVisitRecord(@PathVariable Long patientId,
                                                      @RequestBody Map<String, String> body) {
        try {
            VisitRecord rec = new VisitRecord();
            rec.setPatientId(patientId);
            rec.setVisitDate(body.containsKey("visitDate") && !body.get("visitDate").isBlank()
                    ? LocalDate.parse(body.get("visitDate")) : LocalDate.now());
            rec.setDoctorId(body.containsKey("doctorId") && !body.get("doctorId").isBlank()
                    ? Long.parseLong(body.get("doctorId")) : 1L);
            rec.setSymptoms(body.get("symptoms"));
            rec.setDiagnosis(body.get("diagnosis"));
            rec.setTreatmentPlan(body.get("treatmentPlan"));
            VisitRecord saved = visitRecordRepository.save(rec);
            return ResponseEntity.ok(new ApiResponse(true, "Visit record added", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/{patientId}/visit-records/{recordId}")
    public ResponseEntity<ApiResponse> deleteVisitRecord(@PathVariable Long patientId,
                                                         @PathVariable Long recordId) {
        try {
            visitRecordRepository.deleteById(recordId);
            return ResponseEntity.ok(new ApiResponse(true, "Visit record deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}
