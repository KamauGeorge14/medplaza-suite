/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.medplaza.suite.service;

import com.medplaza.suite.model.Admin;
import com.medplaza.suite.model.Doctor;
import com.medplaza.suite.model.Receptionist;
import com.medplaza.suite.repository.AdminRepository;
import com.medplaza.suite.repository.DoctorRepository;
import com.medplaza.suite.repository.ReceptionistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final ReceptionistRepository receptionistRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Autowired
    public AuthService(AdminRepository adminRepository,
                      DoctorRepository doctorRepository,
                      ReceptionistRepository receptionistRepository,
                      PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.receptionistRepository = receptionistRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public boolean validateUser(String email, String password) {
        // Check Admin
        Optional<Admin> admin = adminRepository.findByEmail(email);
        if (admin.isPresent()) {
            return passwordEncoder.matches(password, admin.get().getPasswordHash());
        }
        
        // Check Doctor
        Optional<Doctor> doctor = doctorRepository.findByEmail(email);
        if (doctor.isPresent() && doctor.get().getIsActive()) {
            return passwordEncoder.matches(password, doctor.get().getPasswordHash());
        }
        
        // Check Receptionist
        Optional<Receptionist> receptionist = receptionistRepository.findByEmail(email);
        if (receptionist.isPresent() && receptionist.get().getIsActive()) {
            return passwordEncoder.matches(password, receptionist.get().getPasswordHash());
        }
        
        return false;
    }
    
    public String getUserRole(String email) {
        if (adminRepository.findByEmail(email).isPresent()) {
            return "ADMIN";
        } else if (doctorRepository.findByEmail(email).isPresent()) {
            return "DOCTOR";
        } else if (receptionistRepository.findByEmail(email).isPresent()) {
            return "RECEPTIONIST";
        }
        return "UNKNOWN";
    }

    public java.util.Optional<Long> getDoctorId(String email) {
        return doctorRepository.findByEmail(email).map(d -> d.getDoctorId());
    }
}