/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.medplaza.suite.service;

import com.medplaza.suite.dto.DoctorRegistrationDto;
import com.medplaza.suite.model.Admin;
import com.medplaza.suite.model.Doctor;
import com.medplaza.suite.repository.AdminRepository;
import com.medplaza.suite.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserManagementService {
    
    private final DoctorRepository doctorRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Autowired
    public UserManagementService(DoctorRepository doctorRepository, 
                               AdminRepository adminRepository,
                               PasswordEncoder passwordEncoder) {
        this.doctorRepository = doctorRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public Doctor createDoctor(DoctorRegistrationDto registrationDto) {
        // Check if email already exists
        if (doctorRepository.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("Doctor email already exists: " + registrationDto.getEmail());
        }
        
        // Create new doctor
        Doctor doctor = new Doctor();
        doctor.setFirstName(registrationDto.getFirstName());
        doctor.setLastName(registrationDto.getLastName());
        doctor.setEmail(registrationDto.getEmail());
        doctor.setPasswordHash(passwordEncoder.encode(registrationDto.getPassword()));
        doctor.setPhoneNumber(registrationDto.getPhoneNumber());
        doctor.setSpecialization(registrationDto.getSpecialization());
        doctor.setOfficeFloor(registrationDto.getOfficeFloor());
        doctor.setOfficeRoom(registrationDto.getOfficeRoom());
        doctor.setIsActive(true);
        
        return doctorRepository.save(doctor);
    }
    
    public List<Doctor> getAllActiveDoctors() {
        return doctorRepository.findByIsActiveTrue();
    }
    
    public void updateDoctorStatus(Long doctorId, Boolean isActive) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + doctorId));
        doctor.setIsActive(isActive);
        doctorRepository.save(doctor);
    }
    
    public Admin findAdminByEmail(String email) {
        return adminRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Admin not found with email: " + email));
    }
}