/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.medplaza.suite.service;

import com.medplaza.suite.dto.PatientRegistrationDto;
import com.medplaza.suite.exception.EmailAlreadyExistsException;
import com.medplaza.suite.exception.ResourceNotFoundException;
import com.medplaza.suite.exception.ValidationException;
import com.medplaza.suite.model.MedicalHistory;
import com.medplaza.suite.model.Patient;
import com.medplaza.suite.repository.MedicalHistoryRepository;
import com.medplaza.suite.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PatientManagementService {
    
    private final PatientRepository patientRepository;
    private final MedicalHistoryRepository medicalHistoryRepository;
    
    @Autowired
    public PatientManagementService(PatientRepository patientRepository, 
                                  MedicalHistoryRepository medicalHistoryRepository) {
        this.patientRepository = patientRepository;
        this.medicalHistoryRepository = medicalHistoryRepository;
    }
    
    public Patient registerPatient(PatientRegistrationDto registrationDto) {
        // Validate required fields
        if (registrationDto.getFirstName() == null || registrationDto.getFirstName().trim().isEmpty()) {
            throw new ValidationException("First name is required");
        }
        if (registrationDto.getLastName() == null || registrationDto.getLastName().trim().isEmpty()) {
            throw new ValidationException("Last name is required");
        }
        if (registrationDto.getDateOfBirth() == null) {
            throw new ValidationException("Date of birth is required");
        }
        
        // Check for duplicate email
        if (registrationDto.getEmail() != null && 
            patientRepository.existsByEmail(registrationDto.getEmail())) {
            throw new EmailAlreadyExistsException("Patient", registrationDto.getEmail());
        }
        
        // Check for duplicate ID number
        if (registrationDto.getIdNumber() != null && 
            patientRepository.existsByIdNumber(registrationDto.getIdNumber())) {
            throw new ValidationException("ID number already exists: " + registrationDto.getIdNumber());
        }
        
        // Create new patient
        Patient patient = new Patient();
        patient.setFirstName(registrationDto.getFirstName());
        patient.setLastName(registrationDto.getLastName());
        patient.setEmail(registrationDto.getEmail());
        patient.setPhoneNumber(registrationDto.getPhoneNumber());
        patient.setAddress(registrationDto.getAddress());
        patient.setGender(registrationDto.getGender());
        patient.setIdNumber(registrationDto.getIdNumber());
        patient.setDateOfBirth(registrationDto.getDateOfBirth());
        patient.setEmergencyContactName(registrationDto.getEmergencyContactName());
        patient.setEmergencyContactPhone(registrationDto.getEmergencyContactPhone());
        patient.setInsuranceNumber(registrationDto.getInsuranceNumber());
        patient.setInsuranceProvider(registrationDto.getInsuranceProvider());
        patient.setIsActive(true);
        
        Patient savedPatient = patientRepository.save(patient);
        
        // Create empty medical history record
        MedicalHistory medicalHistory = new MedicalHistory();
        medicalHistory.setPatientId(savedPatient.getPatientId());
        medicalHistoryRepository.save(medicalHistory);
        
        return savedPatient;
    }
    
    public List<Patient> getAllActivePatients() {
        return patientRepository.findByIsActiveTrue();
    }
    
    public Patient getPatientById(Long patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));
    }
    
    public Patient updatePatient(Long patientId, PatientRegistrationDto updateDto) {
        Patient patient = getPatientById(patientId);
        
        // Check email uniqueness if changing email
        if (updateDto.getEmail() != null && !updateDto.getEmail().equals(patient.getEmail())) {
            if (patientRepository.existsByEmail(updateDto.getEmail())) {
                throw new EmailAlreadyExistsException("Patient", updateDto.getEmail());
            }
            patient.setEmail(updateDto.getEmail());
        }
        
        // Check ID number uniqueness if changing
        if (updateDto.getIdNumber() != null && !updateDto.getIdNumber().equals(patient.getIdNumber())) {
            if (patientRepository.existsByIdNumber(updateDto.getIdNumber())) {
                throw new ValidationException("ID number already exists: " + updateDto.getIdNumber());
            }
            patient.setIdNumber(updateDto.getIdNumber());
        }
        
        // Update other fields
        if (updateDto.getFirstName() != null) patient.setFirstName(updateDto.getFirstName());
        if (updateDto.getLastName() != null) patient.setLastName(updateDto.getLastName());
        if (updateDto.getPhoneNumber() != null) patient.setPhoneNumber(updateDto.getPhoneNumber());
        if (updateDto.getAddress() != null) patient.setAddress(updateDto.getAddress());
        if (updateDto.getGender() != null) patient.setGender(updateDto.getGender());
        if (updateDto.getDateOfBirth() != null) patient.setDateOfBirth(updateDto.getDateOfBirth());
        if (updateDto.getEmergencyContactName() != null) patient.setEmergencyContactName(updateDto.getEmergencyContactName());
        if (updateDto.getEmergencyContactPhone() != null) patient.setEmergencyContactPhone(updateDto.getEmergencyContactPhone());
        if (updateDto.getInsuranceNumber() != null) patient.setInsuranceNumber(updateDto.getInsuranceNumber());
        if (updateDto.getInsuranceProvider() != null) patient.setInsuranceProvider(updateDto.getInsuranceProvider());
        
        return patientRepository.save(patient);
    }
    
    public void deactivatePatient(Long patientId) {
        Patient patient = getPatientById(patientId);
        patient.setIsActive(false);
        patientRepository.save(patient);
    }
    
    public void activatePatient(Long patientId) {
        Patient patient = getPatientById(patientId);
        patient.setIsActive(true);
        patientRepository.save(patient);
    }
    
    public List<Patient> searchPatients(String searchTerm) {
        return patientRepository.searchByName(searchTerm);
    }
    
    public MedicalHistory getMedicalHistory(Long patientId) {
        return medicalHistoryRepository.findByPatientId(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Medical history", "patient id", patientId));
    }
    
    public MedicalHistory updateMedicalHistory(Long patientId, MedicalHistory medicalHistory) {
        // Verify patient exists
        getPatientById(patientId);
        
        MedicalHistory existingHistory = medicalHistoryRepository.findByPatientId(patientId)
                .orElse(new MedicalHistory());
        
        existingHistory.setPatientId(patientId);
        if (medicalHistory.getFamilyHistory() != null) existingHistory.setFamilyHistory(medicalHistory.getFamilyHistory());
        if (medicalHistory.getPreExistingConditions() != null) existingHistory.setPreExistingConditions(medicalHistory.getPreExistingConditions());
        if (medicalHistory.getMedications() != null) existingHistory.setMedications(medicalHistory.getMedications());
        if (medicalHistory.getAllergies() != null) existingHistory.setAllergies(medicalHistory.getAllergies());
        
        return medicalHistoryRepository.save(existingHistory);
    }
    
    public Long getActivePatientsCount() {
        return patientRepository.countActivePatients();
    }
}
