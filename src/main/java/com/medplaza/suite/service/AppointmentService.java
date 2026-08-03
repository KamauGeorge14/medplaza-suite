/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.medplaza.suite.service;

import com.medplaza.suite.dto.AppointmentRequestDto;
import com.medplaza.suite.exception.ResourceNotFoundException;
import com.medplaza.suite.exception.ValidationException;
import com.medplaza.suite.model.Appointment;
import com.medplaza.suite.model.Doctor;
import com.medplaza.suite.model.Patient;
import com.medplaza.suite.repository.AppointmentRepository;
import com.medplaza.suite.repository.DoctorRepository;
import com.medplaza.suite.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    
    @Autowired
    public AppointmentService(AppointmentRepository appointmentRepository,
                            PatientRepository patientRepository,
                            DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }
    
    public Appointment scheduleAppointment(AppointmentRequestDto requestDto) {
        // Validate patient exists and is active
        Patient patient = patientRepository.findById(requestDto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", requestDto.getPatientId()));
        if (!patient.getIsActive()) {
            throw new ValidationException("Patient is not active");
        }
        
        // Validate doctor exists and is active
        Doctor doctor = doctorRepository.findById(requestDto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", requestDto.getDoctorId()));
       
        // Validate appointment date (not in past)
        if (requestDto.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new ValidationException("Appointment date cannot be in the past");
        }
        
        // Check for scheduling conflicts
        if (appointmentRepository.existsByDoctorAndDateTime(
                requestDto.getDoctorId(), 
                requestDto.getAppointmentDate(), 
                requestDto.getAppointmentTime())) {
            throw new ValidationException("Doctor already has an appointment at this time");
        }
        
        // Check if patient has another appointment at same time
        List<Appointment> patientAppointments = appointmentRepository.findByPatientId(requestDto.getPatientId());
        for (Appointment existing : patientAppointments) {
            if (existing.getAppointmentDate().equals(requestDto.getAppointmentDate()) &&
                existing.getAppointmentTime().equals(requestDto.getAppointmentTime()) &&
                existing.getStatus() != Appointment.Status.CANCELLED) {
                throw new ValidationException("Patient already has an appointment at this time");
            }
        }
        
        // Create appointment
        Appointment appointment = new Appointment();
        appointment.setPatientId(requestDto.getPatientId());
        appointment.setDoctorId(requestDto.getDoctorId());
        appointment.setReceptionistId(requestDto.getReceptionistId());
        appointment.setAppointmentDate(requestDto.getAppointmentDate());
        appointment.setAppointmentTime(requestDto.getAppointmentTime());
        appointment.setStatus(Appointment.Status.SCHEDULED);
        
        return appointmentRepository.save(appointment);
    }
    
    public List<Appointment> getAppointmentsByPatient(Long patientId) {
        // Verify patient exists
        patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));
        
        return appointmentRepository.findByPatientId(patientId);
    }
    
    public List<Appointment> getAppointmentsByDoctor(Long doctorId) {
        // Verify doctor exists
        doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", doctorId));
        
        return appointmentRepository.findByDoctorId(doctorId);
    }
    
    public List<Appointment> getDoctorScheduleForDate(Long doctorId, LocalDate date) {
        return appointmentRepository.findByDoctorIdAndAppointmentDate(doctorId, date);
    }
    
    public Appointment updateAppointmentStatus(Long appointmentId, Appointment.Status status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));
        
        appointment.setStatus(status);
        return appointmentRepository.save(appointment);
    }
    
    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));
        
        appointment.setStatus(Appointment.Status.CANCELLED);
        appointmentRepository.save(appointment);
    }
    
    public List<Appointment> getTodayAppointments() {
        return appointmentRepository.findTodayAppointments(LocalDate.now());
    }
    
    public List<Appointment> getAppointmentsByStatus(Appointment.Status status) {
        return appointmentRepository.findByStatus(status);
    }
    
    public boolean checkDoctorAvailability(Long doctorId, LocalDate date, LocalTime time) {
        return !appointmentRepository.existsByDoctorAndDateTime(doctorId, date, time);
    }
    
    public List<LocalTime> getAvailableSlots(Long doctorId, LocalDate date) {
        // Define available time slots (9 AM to 5 PM, 30-minute intervals)
        List<LocalTime> allSlots = List.of(
            LocalTime.of(9, 0), LocalTime.of(9, 30),
            LocalTime.of(10, 0), LocalTime.of(10, 30),
            LocalTime.of(11, 0), LocalTime.of(11, 30),
            LocalTime.of(12, 0), LocalTime.of(12, 30),
            LocalTime.of(13, 0), LocalTime.of(13, 30),
            LocalTime.of(14, 0), LocalTime.of(14, 30),
            LocalTime.of(15, 0), LocalTime.of(15, 30),
            LocalTime.of(16, 0), LocalTime.of(16, 30)
        );
        
        // Get booked appointments for the doctor on the given date
        List<Appointment> bookedAppointments = appointmentRepository.findConfirmedAppointmentsByDoctorAndDate(doctorId, date);
        
        // Filter out booked slots
        return allSlots.stream()
                .filter(slot -> bookedAppointments.stream()
                        .noneMatch(appt -> appt.getAppointmentTime().equals(slot)))
                .toList();
    }

    // ── NEW: methods required by AppointmentController REST endpoints ────────

    /** Returns all appointments regardless of status — used by the FX table. */
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    /**
     * Creates an appointment directly from an Appointment entity (no DTO).
     * Sets default status to SCHEDULED if not provided.
     */
    public Appointment createAppointment(Appointment appointment) {
        if (appointment.getStatus() == null) {
            appointment.setStatus(Appointment.Status.SCHEDULED);
        }
        if (appointment.getAppointmentDate() == null || appointment.getAppointmentTime() == null) {
            throw new com.medplaza.suite.exception.ValidationException("Appointment date and time are required");
        }
        return appointmentRepository.save(appointment);
    }

    /**
     * Full appointment update — replaces all provided fields.
     */
    public Appointment updateAppointment(Long appointmentId, Appointment update) {
        Appointment existing = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new com.medplaza.suite.exception.ResourceNotFoundException("Appointment", "id", appointmentId));
        if (update.getPatientId() != null)       existing.setPatientId(update.getPatientId());
        if (update.getDoctorId() != null)         existing.setDoctorId(update.getDoctorId());
        if (update.getReceptionistId() != null)   existing.setReceptionistId(update.getReceptionistId());
        if (update.getAppointmentDate() != null)  existing.setAppointmentDate(update.getAppointmentDate());
        if (update.getAppointmentTime() != null)  existing.setAppointmentTime(update.getAppointmentTime());
        if (update.getStatus() != null)           existing.setStatus(update.getStatus());
        if (update.getNotes() != null)            existing.setNotes(update.getNotes());
        return appointmentRepository.save(existing);
    }
}
