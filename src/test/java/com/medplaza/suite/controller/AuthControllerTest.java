package com.medplaza.suite.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medplaza.suite.dto.LoginRequest;
import com.medplaza.suite.security.JwtTokenProvider;
import com.medplaza.suite.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web layer tests for AuthController using @WebMvcTest.
 *
 * SOLID Demonstrated:
 *  - Single Responsibility: AuthController only handles HTTP auth logic
 *  - Dependency Inversion: Controller depends on AuthService/JwtTokenProvider
 *    abstractions — mocked here with @MockBean
 *
 * Testing Pattern: @WebMvcTest loads ONLY the web/controller layer.
 *  No database, no full Spring context needed.
 *  AuthService and JwtTokenProvider replaced with Mockito mocks.
 */
@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AuthController — Web Layer Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtTokenProvider tokenProvider;

    // ── Test 1: Valid admin login returns JWT and role ───────────────────────
    @Test
    @DisplayName("✅ Valid admin credentials should return success with JWT token")
    void login_ValidAdmin_ReturnsTokenAndRole() throws Exception {
        // ARRANGE — mock the real AuthService methods
        when(authService.validateUser("admin@medplaza.com", "Admin@123")).thenReturn(true);
        when(authService.getUserRole("admin@medplaza.com")).thenReturn("ADMIN");
        when(tokenProvider.generateToken("admin@medplaza.com"))
                .thenReturn("eyJhbGciOiJIUzI1NiJ9.admin.mock");

        LoginRequest req = new LoginRequest();
        req.setEmail("admin@medplaza.com");
        req.setPassword("Admin@123");

        // ACT + ASSERT — check response JSON structure
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.token").value("eyJhbGciOiJIUzI1NiJ9.admin.mock"))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.email").value("admin@medplaza.com"));
    }

    // ── Test 2: Valid doctor login returns DOCTOR role ───────────────────────
    @Test
    @DisplayName("✅ Valid doctor credentials should return DOCTOR role")
    void login_ValidDoctor_ReturnsDoctorRole() throws Exception {
        // ARRANGE
        when(authService.validateUser("doctor@medplaza.com", "Doctor@123")).thenReturn(true);
        when(authService.getUserRole("doctor@medplaza.com")).thenReturn("DOCTOR");
        when(authService.getDoctorId("doctor@medplaza.com")).thenReturn(Optional.of(1L));
        when(tokenProvider.generateToken("doctor@medplaza.com"))
                .thenReturn("eyJhbGciOiJIUzI1NiJ9.doctor.mock");

        LoginRequest req = new LoginRequest();
        req.setEmail("doctor@medplaza.com");
        req.setPassword("Doctor@123");

        // ACT + ASSERT
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.role").value("DOCTOR"))
                .andExpect(jsonPath("$.doctorId").value(1));
    }

    // ── Test 3: Wrong password returns 401 ───────────────────────────────────
    @Test
    @DisplayName("❌ Wrong password should return 401 with success=false")
    void login_WrongPassword_Returns401() throws Exception {
        // ARRANGE — validateUser returns false for bad password
        when(authService.validateUser(anyString(), anyString())).thenReturn(false);

        LoginRequest req = new LoginRequest();
        req.setEmail("admin@medplaza.com");
        req.setPassword("WrongPassword!");

        // ACT + ASSERT
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    // ── Test 4: Receptionist login returns correct role ──────────────────────
    @Test
    @DisplayName("✅ Valid receptionist login should return RECEPTIONIST role")
    void login_ValidReceptionist_ReturnsReceptionistRole() throws Exception {
        // ARRANGE
        when(authService.validateUser("receptionist@medplaza.com", "Recept@123")).thenReturn(true);
        when(authService.getUserRole("receptionist@medplaza.com")).thenReturn("RECEPTIONIST");
        when(tokenProvider.generateToken("receptionist@medplaza.com"))
                .thenReturn("eyJhbGciOiJIUzI1NiJ9.recept.mock");

        LoginRequest req = new LoginRequest();
        req.setEmail("receptionist@medplaza.com");
        req.setPassword("Recept@123");

        // ACT + ASSERT
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.role").value("RECEPTIONIST"));
    }
}
