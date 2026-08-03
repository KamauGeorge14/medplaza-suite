package com.medplaza.suite.controller;

import com.medplaza.suite.dto.ApiResponse;
import com.medplaza.suite.model.Consultation;
import com.medplaza.suite.service.ConsultationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for consultation records.
 * All endpoints return ApiResponse{success, message, data} to match the FX client ApiService pattern.
 *
 * Endpoints:
 *   POST   /api/consultations                          — create consultation
 *   GET    /api/consultations                          — all consultations
 *   GET    /api/consultations/{id}                     — single consultation
 *   GET    /api/consultations/patient/{patientId}      — patient medical history
 *   GET    /api/consultations/appointment/{apptId}     — consultation for appointment
 *   GET    /api/consultations/doctor/{doctorId}        — doctor's consultations
 *   PUT    /api/consultations/{id}                     — update consultation
 */
@RestController
@RequestMapping("/api/consultations")
@CrossOrigin(origins = "*")
public class ConsultationController {

    private final ConsultationService consultationService;

    @Autowired
    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> create(@RequestBody Consultation consultation) {
        try {
            Consultation saved = consultationService.createConsultation(consultation);
            return ResponseEntity.ok(new ApiResponse(true, "Consultation saved", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAll() {
        List<Consultation> all = consultationService.getAll();
        return ResponseEntity.ok(new ApiResponse(true, "OK", all));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Long id) {
        try {
            Consultation c = consultationService.getById(id);
            return ResponseEntity.ok(new ApiResponse(true, "OK", c));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse> getByPatient(@PathVariable Long patientId) {
        List<Consultation> list = consultationService.getByPatient(patientId);
        return ResponseEntity.ok(new ApiResponse(true, "OK", list));
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse> getByDoctor(@PathVariable Long doctorId) {
        List<Consultation> list = consultationService.getByDoctor(doctorId);
        return ResponseEntity.ok(new ApiResponse(true, "OK", list));
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<ApiResponse> getByAppointment(@PathVariable Long appointmentId) {
        return consultationService.getByAppointment(appointmentId)
                .map(c -> ResponseEntity.ok(new ApiResponse(true, "OK", c)))
                .orElse(ResponseEntity.ok(new ApiResponse(false, "No consultation found")));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> update(@PathVariable Long id,
                                              @RequestBody Consultation update) {
        try {
            Consultation updated = consultationService.updateConsultation(id, update);
            return ResponseEntity.ok(new ApiResponse(true, "Consultation updated", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}
