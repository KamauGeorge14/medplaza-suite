package com.medplaza.suite.controller;

import com.medplaza.suite.dto.ApiResponse;
import com.medplaza.suite.dto.AppointmentRequestDto;
import com.medplaza.suite.model.Appointment;
import com.medplaza.suite.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    // ─── CREATE ─────────────────────────────────────────────────────────────

    /**
     * Standard REST POST — accepts an Appointment JSON body directly.
     * This is the path called by the FX client.
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createAppointment(@RequestBody Appointment appointment) {
        try {
            Appointment saved = appointmentService.createAppointment(appointment);
            return ResponseEntity.ok(new ApiResponse(true, "Appointment scheduled successfully", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    /** Legacy DTO-based scheduling endpoint — kept for backwards compatibility. */
    @PostMapping("/schedule")
    public ResponseEntity<ApiResponse> scheduleAppointment(@RequestBody AppointmentRequestDto requestDto) {
        try {
            Appointment appointment = appointmentService.scheduleAppointment(requestDto);
            return ResponseEntity.ok(new ApiResponse(true, "Appointment scheduled successfully", appointment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // ─── READ ────────────────────────────────────────────────────────────────

    /** Returns ALL appointments — used by FX dashboard table. */
    @GetMapping
    public ResponseEntity<ApiResponse> getAllAppointments() {
        try {
            List<Appointment> appointments = appointmentService.getAllAppointments();
            return ResponseEntity.ok(new ApiResponse(true, "Appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve appointments: " + e.getMessage()));
        }
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse> getTodayAppointments() {
        try {
            List<Appointment> appointments = appointmentService.getTodayAppointments();
            return ResponseEntity.ok(new ApiResponse(true, "Today's appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve today's appointments: " + e.getMessage()));
        }
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse> getPatientAppointments(@PathVariable Long patientId) {
        try {
            List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patientId);
            return ResponseEntity.ok(new ApiResponse(true, "Patient appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse> getDoctorAppointments(@PathVariable Long doctorId) {
        try {
            List<Appointment> appointments = appointmentService.getAppointmentsByDoctor(doctorId);
            return ResponseEntity.ok(new ApiResponse(true, "Doctor appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/doctor/{doctorId}/schedule")
    public ResponseEntity<ApiResponse> getDoctorScheduleForDate(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            List<Appointment> appointments = appointmentService.getDoctorScheduleForDate(doctorId, date);
            return ResponseEntity.ok(new ApiResponse(true, "Doctor schedule retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse> getAppointmentsByStatus(@PathVariable Appointment.Status status) {
        try {
            List<Appointment> appointments = appointmentService.getAppointmentsByStatus(status);
            return ResponseEntity.ok(new ApiResponse(true, "Appointments retrieved successfully", appointments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to retrieve appointments: " + e.getMessage()));
        }
    }

    @GetMapping("/availability")
    public ResponseEntity<ApiResponse> checkDoctorAvailability(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time) {
        try {
            boolean isAvailable = appointmentService.checkDoctorAvailability(doctorId, date, time);
            return ResponseEntity.ok(new ApiResponse(true,
                    isAvailable ? "Doctor is available" : "Doctor is not available", isAvailable));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to check availability: " + e.getMessage()));
        }
    }

    @GetMapping("/slots")
    public ResponseEntity<ApiResponse> getAvailableSlots(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            List<LocalTime> availableSlots = appointmentService.getAvailableSlots(doctorId, date);
            return ResponseEntity.ok(new ApiResponse(true, "Available slots retrieved successfully", availableSlots));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to get available slots: " + e.getMessage()));
        }
    }

    // ─── UPDATE ──────────────────────────────────────────────────────────────

    /** Full appointment update — called by FX Edit dialog. */
    @PutMapping("/{appointmentId}")
    public ResponseEntity<ApiResponse> updateAppointment(@PathVariable Long appointmentId,
                                                         @RequestBody Appointment appointment) {
        try {
            Appointment updated = appointmentService.updateAppointment(appointmentId, appointment);
            return ResponseEntity.ok(new ApiResponse(true, "Appointment updated successfully", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{appointmentId}/status")
    public ResponseEntity<ApiResponse> updateAppointmentStatus(
            @PathVariable Long appointmentId,
            @RequestParam Appointment.Status status) {
        try {
            Appointment appointment = appointmentService.updateAppointmentStatus(appointmentId, status);
            return ResponseEntity.ok(new ApiResponse(true, "Appointment status updated successfully", appointment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{appointmentId}/cancel")
    public ResponseEntity<ApiResponse> cancelAppointment(@PathVariable Long appointmentId) {
        try {
            appointmentService.cancelAppointment(appointmentId);
            return ResponseEntity.ok(new ApiResponse(true, "Appointment cancelled successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────

    @DeleteMapping("/{appointmentId}")
    public ResponseEntity<ApiResponse> deleteAppointment(@PathVariable Long appointmentId) {
        try {
            appointmentService.cancelAppointment(appointmentId);
            return ResponseEntity.ok(new ApiResponse(true, "Appointment cancelled successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}
