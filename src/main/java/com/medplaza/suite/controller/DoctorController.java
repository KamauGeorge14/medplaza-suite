package com.medplaza.suite.controller;

import com.medplaza.suite.dto.ApiResponse;
import com.medplaza.suite.model.Doctor;
import com.medplaza.suite.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing doctor data for use in combo-boxes and scheduling.
 */
@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    @Autowired
    private DoctorRepository doctorRepository;

    /** Returns all active doctors — used by the FX appointment dialog. */
    @GetMapping
    public ResponseEntity<ApiResponse> getAllActiveDoctors() {
        try {
            List<Doctor> doctors = doctorRepository.findByIsActiveTrue();
            return ResponseEntity.ok(new ApiResponse(true, "Doctors retrieved successfully", doctors));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve doctors: " + e.getMessage()));
        }
    }

    @GetMapping("/{doctorId}")
    public ResponseEntity<ApiResponse> getDoctorById(@PathVariable Long doctorId) {
        try {
            Doctor doctor = doctorRepository.findById(doctorId)
                    .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + doctorId));
            return ResponseEntity.ok(new ApiResponse(true, "Doctor retrieved successfully", doctor));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}
