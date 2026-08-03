/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.medplaza.suite.service;

import com.medplaza.suite.dto.VisitRecordDto;
import com.medplaza.suite.exception.ResourceNotFoundException;
import com.medplaza.suite.exception.ValidationException;
import com.medplaza.suite.model.Doctor;
import com.medplaza.suite.model.Patient;
import com.medplaza.suite.model.VisitRecord;
import com.medplaza.suite.repository.DoctorRepository;
import com.medplaza.suite.repository.PatientRepository;
import com.medplaza.suite.repository.VisitRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class VisitRecordService {
    
    private final VisitRecordRepository visitRecordRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    
    @Autowired
    public VisitRecordService(VisitRecordRepository visitRecordRepository,
                            PatientRepository patientRepository,
                            DoctorRepository doctorRepository) {
        this.visitRecordRepository = visitRecordRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }
    
    public VisitRecord createVisitRecord(VisitRecordDto visitRecordDto) {
        // Validate patient exists
        Patient patient = patientRepository.findById(visitRecordDto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", visitRecordDto.getPatientId()));
        
        // Validate doctor exists
        Doctor doctor = doctorRepository.findById(visitRecordDto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", visitRecordDto.getDoctorId()));
        
        // Validate visit date
        LocalDate visitDate;
        try {
            visitDate = LocalDate.parse(visitRecordDto.getVisitDate());
        } catch (Exception e) {
            throw new ValidationException("Invalid visit date format. Use YYYY-MM-DD");
        }
        
        if (visitDate.isAfter(LocalDate.now())) {
            throw new ValidationException("Visit date cannot be in the future");
        }
        
        VisitRecord visitRecord = new VisitRecord();
        visitRecord.setPatientId(visitRecordDto.getPatientId());
        visitRecord.setDoctorId(visitRecordDto.getDoctorId());
        visitRecord.setReceptionistId(visitRecordDto.getReceptionistId());
        visitRecord.setSymptoms(visitRecordDto.getSymptoms());
        visitRecord.setDiagnosis(visitRecordDto.getDiagnosis());
        visitRecord.setTreatmentPlan(visitRecordDto.getTreatmentPlan());
        visitRecord.setVisitDate(visitDate);
        
        return visitRecordRepository.save(visitRecord);
    }
    
    public List<VisitRecord> getPatientVisitHistory(Long patientId) {
        // Verify patient exists
        patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", "id", patientId));
        
        return visitRecordRepository.findByPatientIdOrderByVisitDateDesc(patientId);
    }
    
    public List<VisitRecord> getDoctorVisits(Long doctorId) {
        // Verify doctor exists
        doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", "id", doctorId));
        
        return visitRecordRepository.findByDoctorId(doctorId);
    }
    
    public VisitRecord getVisitRecordById(Long recordId) {
        return visitRecordRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Visit record", "id", recordId));
    }
    
    public VisitRecord updateVisitRecord(Long recordId, VisitRecordDto updateDto) {
        VisitRecord visitRecord = getVisitRecordById(recordId);
        
        if (updateDto.getSymptoms() != null) visitRecord.setSymptoms(updateDto.getSymptoms());
        if (updateDto.getDiagnosis() != null) visitRecord.setDiagnosis(updateDto.getDiagnosis());
        if (updateDto.getTreatmentPlan() != null) visitRecord.setTreatmentPlan(updateDto.getTreatmentPlan());
        
        return visitRecordRepository.save(visitRecord);
    }
    
    public List<VisitRecord> getVisitsBetweenDates(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date cannot be after end date");
        }
        
        return visitRecordRepository.findVisitRecordsBetweenDates(startDate, endDate);
    }
    
    public Long getDailyVisitCount(Long doctorId, LocalDate date) {
        return visitRecordRepository.countVisitsByDoctorAndDate(doctorId, date);
    }
}