package com.medplaza.suite.controller;

import com.medplaza.suite.dto.ApiResponse;
import com.medplaza.suite.dto.DoctorRegistrationDto;
import com.medplaza.suite.exception.EmailAlreadyExistsException;
import com.medplaza.suite.exception.InvalidPasswordException;
import com.medplaza.suite.exception.ResourceNotFoundException;
import com.medplaza.suite.model.Doctor;
import com.medplaza.suite.model.Receptionist;
import com.medplaza.suite.repository.DoctorRepository;
import com.medplaza.suite.repository.ReceptionistRepository;
import com.medplaza.suite.service.UserManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin-only endpoints for managing staff (doctors & receptionists).
 *
 * Base path: /api/admin
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired private UserManagementService userManagementService;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private ReceptionistRepository receptionistRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    // ═══════════════════════════════════════════════════════════════
    //  DOCTOR MANAGEMENT
    // ═══════════════════════════════════════════════════════════════

    /** GET /api/admin/doctors — list all doctors (active + inactive) */
    @GetMapping("/doctors")
    public ResponseEntity<ApiResponse> getAllDoctors() {
        try {
            List<Doctor> doctors = doctorRepository.findAll();
            return ResponseEntity.ok(new ApiResponse(true, "Doctors retrieved", doctors));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to retrieve doctors: " + e.getMessage()));
        }
    }

    /** POST /api/admin/doctors — register a new doctor */
    @PostMapping("/doctors")
    public ResponseEntity<ApiResponse> createDoctor(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            if (email != null && doctorRepository.findByEmail(email).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "Email already registered: " + email));
            }
            Doctor doc = new Doctor();
            doc.setFirstName(body.getOrDefault("firstName", ""));
            doc.setLastName(body.getOrDefault("lastName", ""));
            doc.setEmail(email);
            doc.setPhoneNumber(body.get("phoneNumber"));
            doc.setSpecialization(body.getOrDefault("specialization", "General"));
            doc.setOfficeFloor(body.get("officeFloor"));
            doc.setOfficeRoom(body.get("officeRoom"));
            doc.setIsActive(true);
            String rawPassword = body.getOrDefault("password", "doctor123");
            doc.setPasswordHash(passwordEncoder.encode(rawPassword));
            Doctor saved = doctorRepository.save(doc);
            return ResponseEntity.ok(new ApiResponse(true, "Doctor registered successfully", saved));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to register doctor: " + e.getMessage()));
        }
    }

    /** PUT /api/admin/doctors/{id} — update doctor details */
    @PutMapping("/doctors/{id}")
    public ResponseEntity<ApiResponse> updateDoctor(@PathVariable Long id,
                                                     @RequestBody Map<String, String> body) {
        try {
            Doctor doc = doctorRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + id));
            if (body.containsKey("firstName"))     doc.setFirstName(body.get("firstName"));
            if (body.containsKey("lastName"))      doc.setLastName(body.get("lastName"));
            if (body.containsKey("phoneNumber"))   doc.setPhoneNumber(body.get("phoneNumber"));
            if (body.containsKey("specialization")) doc.setSpecialization(body.get("specialization"));
            if (body.containsKey("officeFloor"))   doc.setOfficeFloor(body.get("officeFloor"));
            if (body.containsKey("officeRoom"))    doc.setOfficeRoom(body.get("officeRoom"));
            if (body.containsKey("isActive"))      doc.setIsActive(Boolean.parseBoolean(body.get("isActive")));
            if (body.containsKey("password") && !body.get("password").isBlank()) {
                doc.setPasswordHash(passwordEncoder.encode(body.get("password")));
            }
            Doctor saved = doctorRepository.save(doc);
            return ResponseEntity.ok(new ApiResponse(true, "Doctor updated successfully", saved));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to update doctor: " + e.getMessage()));
        }
    }

    /** DELETE /api/admin/doctors/{id} — deregister (hard delete) a doctor */
    @DeleteMapping("/doctors/{id}")
    public ResponseEntity<ApiResponse> deleteDoctor(@PathVariable Long id) {
        try {
            if (!doctorRepository.existsById(id)) {
                return ResponseEntity.status(404)
                        .body(new ApiResponse(false, "Doctor not found: " + id));
            }
            doctorRepository.deleteById(id);
            return ResponseEntity.ok(new ApiResponse(true, "Doctor deregistered successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to deregister doctor: " + e.getMessage()));
        }
    }

    /** PUT /api/admin/doctors/{id}/status — activate or deactivate a doctor */
    @PutMapping("/doctors/{id}/status")
    public ResponseEntity<ApiResponse> toggleDoctorStatus(@PathVariable Long id,
                                                           @RequestParam Boolean isActive) {
        try {
            Doctor doc = doctorRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + id));
            doc.setIsActive(isActive);
            doctorRepository.save(doc);
            String msg = isActive ? "Doctor activated" : "Doctor deactivated";
            return ResponseEntity.ok(new ApiResponse(true, msg));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to update doctor status: " + e.getMessage()));
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  RECEPTIONIST MANAGEMENT
    // ═══════════════════════════════════════════════════════════════

    /** GET /api/admin/receptionists — list all receptionists */
    @GetMapping("/receptionists")
    public ResponseEntity<ApiResponse> getAllReceptionists() {
        try {
            List<Receptionist> recs = receptionistRepository.findAll();
            return ResponseEntity.ok(new ApiResponse(true, "Receptionists retrieved", recs));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to retrieve receptionists: " + e.getMessage()));
        }
    }

    /** POST /api/admin/receptionists — register a new receptionist */
    @PostMapping("/receptionists")
    public ResponseEntity<ApiResponse> createReceptionist(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            if (email != null && receptionistRepository.findByEmail(email).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "Email already registered: " + email));
            }
            Receptionist rec = new Receptionist();
            rec.setFirstName(body.getOrDefault("firstName", ""));
            rec.setLastName(body.getOrDefault("lastName", ""));
            rec.setEmail(email);
            rec.setPhoneNumber(body.get("phoneNumber"));
            rec.setIsActive(true);
            String rawPassword = body.getOrDefault("password", "recept123");
            rec.setPasswordHash(passwordEncoder.encode(rawPassword));
            Receptionist saved = receptionistRepository.save(rec);
            return ResponseEntity.ok(new ApiResponse(true, "Receptionist registered successfully", saved));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to register receptionist: " + e.getMessage()));
        }
    }

    /** PUT /api/admin/receptionists/{id} — update receptionist details */
    @PutMapping("/receptionists/{id}")
    public ResponseEntity<ApiResponse> updateReceptionist(@PathVariable Long id,
                                                           @RequestBody Map<String, String> body) {
        try {
            Receptionist rec = receptionistRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Receptionist not found: " + id));
            if (body.containsKey("firstName"))   rec.setFirstName(body.get("firstName"));
            if (body.containsKey("lastName"))    rec.setLastName(body.get("lastName"));
            if (body.containsKey("phoneNumber")) rec.setPhoneNumber(body.get("phoneNumber"));
            if (body.containsKey("isActive"))    rec.setIsActive(Boolean.parseBoolean(body.get("isActive")));
            if (body.containsKey("password") && !body.get("password").isBlank()) {
                rec.setPasswordHash(passwordEncoder.encode(body.get("password")));
            }
            Receptionist saved = receptionistRepository.save(rec);
            return ResponseEntity.ok(new ApiResponse(true, "Receptionist updated successfully", saved));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to update receptionist: " + e.getMessage()));
        }
    }

    /** DELETE /api/admin/receptionists/{id} — deregister a receptionist */
    @DeleteMapping("/receptionists/{id}")
    public ResponseEntity<ApiResponse> deleteReceptionist(@PathVariable Long id) {
        try {
            if (!receptionistRepository.existsById(id)) {
                return ResponseEntity.status(404)
                        .body(new ApiResponse(false, "Receptionist not found: " + id));
            }
            receptionistRepository.deleteById(id);
            return ResponseEntity.ok(new ApiResponse(true, "Receptionist deregistered successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to deregister receptionist: " + e.getMessage()));
        }
    }

    /** PUT /api/admin/receptionists/{id}/status — activate or deactivate */
    @PutMapping("/receptionists/{id}/status")
    public ResponseEntity<ApiResponse> toggleReceptionistStatus(@PathVariable Long id,
                                                                  @RequestParam Boolean isActive) {
        try {
            Receptionist rec = receptionistRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Receptionist not found: " + id));
            rec.setIsActive(isActive);
            receptionistRepository.save(rec);
            String msg = isActive ? "Receptionist activated" : "Receptionist deactivated";
            return ResponseEntity.ok(new ApiResponse(true, msg));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse(false, "Failed to update receptionist status: " + e.getMessage()));
        }
    }
}