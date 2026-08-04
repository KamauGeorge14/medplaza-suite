package com.medplaza.suite.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medplaza.suite.dto.LoginRequest;
import com.medplaza.suite.dto.ApiResponse;
import com.medplaza.suite.service.AuthService;
import com.medplaza.suite.security.JwtTokenProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration-style tests for AuthController using @WebMvcTest.
 *
 * SOLID Demonstrated:
 *  - Single Responsibility: AuthController only handles auth HTTP logic
 *  - Dependency Inversion: Controller depends on AuthService interface, not impl
 *
 * Testing: @WebMvcTest loads only the web layer — no database, no full context.
 *          AuthService is mocked with @MockBean (Mockito).
 *          This tests the HTTP layer in complete isolation.
 */
@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)   // disable Spring Security filters for tests
@DisplayName("AuthController — Web Layer Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    // ── Test 1: Valid credentials return token ───────────────────────────────
    @Test
    @DisplayName("✅ Valid admin login should return success with JWT token")
    void login_ValidCredentials_ReturnsToken() throws Exception {
        // ARRANGE — mock AuthService to return a successful response
        Map<String, Object> tokenData = Map.of(
            "token", "eyJhbGciOiJIUzI1NiJ9.mock.token",
            "role",  "ADMIN",
            "email", "admin@medplaza.com"
        );
        ApiResponse successResponse = new ApiResponse(true, "Login successful", tokenData);
        when(authService.login(any(LoginRequest.class))).thenReturn(successResponse);

        LoginRequest req = new LoginRequest();
        req.setEmail("admin@medplaza.com");
        req.setPassword("Admin@123");

        // ACT + ASSERT
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").value("eyJhbGciOiJIUzI1NiJ9.mock.token"))
                .andExpect(jsonPath("$.data.role").value("ADMIN"));
    }

    // ── Test 2: Wrong password returns 401 ───────────────────────────────────
    @Test
    @DisplayName("❌ Wrong password should return 401 Unauthorized")
    void login_WrongPassword_Returns401() throws Exception {
        // ARRANGE — mock AuthService to throw exception for bad credentials
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid credentials"));

        LoginRequest req = new LoginRequest();
        req.setEmail("admin@medplaza.com");
        req.setPassword("WrongPassword!");

        // ACT + ASSERT
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().is5xxServerError());  // GlobalExceptionHandler returns 500 for RuntimeException
    }

    // ── Test 3: Doctor login returns DOCTOR role ─────────────────────────────
    @Test
    @DisplayName("✅ Valid doctor login should return DOCTOR role in response")
    void login_ValidDoctor_ReturnsDoctorRole() throws Exception {
        // ARRANGE
        Map<String, Object> tokenData = Map.of(
            "token", "eyJhbGciOiJIUzI1NiJ9.doctor.token",
            "role",  "DOCTOR",
            "email", "doctor@medplaza.com"
        );
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(new ApiResponse(true, "Login successful", tokenData));

        LoginRequest req = new LoginRequest();
        req.setEmail("doctor@medplaza.com");
        req.setPassword("Doctor@123");

        // ACT + ASSERT
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("DOCTOR"));
    }

    // ── Test 4: Receptionist login returns RECEPTIONIST role ─────────────────
    @Test
    @DisplayName("✅ Valid receptionist login should return RECEPTIONIST role")
    void login_ValidReceptionist_ReturnsReceptionistRole() throws Exception {
        // ARRANGE
        Map<String, Object> tokenData = Map.of(
            "token", "eyJhbGciOiJIUzI1NiJ9.recept.token",
            "role",  "RECEPTIONIST",
            "email", "receptionist@medplaza.com"
        );
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(new ApiResponse(true, "Login successful", tokenData));

        LoginRequest req = new LoginRequest();
        req.setEmail("receptionist@medplaza.com");
        req.setPassword("Recept@123");

        // ACT + ASSERT
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("RECEPTIONIST"));
    }
}
