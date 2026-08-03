/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.medplaza.suite.controller;

import com.medplaza.suite.dto.LoginRequest;
import com.medplaza.suite.exception.ResourceNotFoundException;
import com.medplaza.suite.exception.ValidationException;
import com.medplaza.suite.security.JwtTokenProvider;
import com.medplaza.suite.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private JwtTokenProvider tokenProvider;
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            // Check if user exists and password is correct
            boolean isValidUser = authService.validateUser(loginRequest.getEmail(), loginRequest.getPassword());
            
            if (isValidUser) {
                String token = tokenProvider.generateToken(loginRequest.getEmail());
                String userRole = authService.getUserRole(loginRequest.getEmail());
                
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Login successful");
                response.put("token", token);
                response.put("email", loginRequest.getEmail());
                response.put("role", userRole);
                // Include doctorId so FX can filter appointments/queue by doctor
                if ("DOCTOR".equals(userRole)) {
                    authService.getDoctorId(loginRequest.getEmail())
                            .ifPresent(id -> response.put("doctorId", id));
                }
                
                return ResponseEntity.ok(response);
            } else {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Invalid email or password");
                return ResponseEntity.status(401).body(response);
            }
            
        } catch (ResourceNotFoundException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(404).body(response);
            
        } catch (ValidationException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(400).body(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Login failed: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    // ... other methods
}