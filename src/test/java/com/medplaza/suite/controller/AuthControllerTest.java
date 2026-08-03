package com.medplaza.suite.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medplaza.suite.dto.LoginRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AuthController.
 *
 * SOLID Demonstrated:
 *  - Single Responsibility: AuthController only handles authentication
 *
 * Testing: SpringBootTest boots the full application context.
 *          Tests real HTTP request → response cycle.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@DisplayName("AuthController Integration Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ── Test 1: Valid admin login returns JWT token ──────────────────────────

    @Test
    @DisplayName("✅ Valid admin credentials should return JWT token")
    void login_WithValidAdminCredentials_ShouldReturnToken() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@medplaza.com");
        request.setPassword("Admin@123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.role").value("ADMIN"));
    }

    // ── Test 2: Valid doctor login ───────────────────────────────────────────

    @Test
    @DisplayName("✅ Valid doctor credentials should return JWT with DOCTOR role")
    void login_WithValidDoctorCredentials_ShouldReturnDoctorRole() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("doctor@medplaza.com");
        request.setPassword("Doctor@123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.role").value("DOCTOR"));
    }

    // ── Test 3: Wrong password returns 401 ──────────────────────────────────

    @Test
    @DisplayName("❌ Wrong password should return 401 Unauthorized")
    void login_WithWrongPassword_ShouldReturn401() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@medplaza.com");
        request.setPassword("WrongPassword!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // ── Test 4: Unknown email returns failure ────────────────────────────────

    @Test
    @DisplayName("❌ Unknown email should return failure response")
    void login_WithUnknownEmail_ShouldReturnFailure() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("ghost@medplaza.com");
        request.setPassword("SomePassword123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is4xxClientError());
    }
}
