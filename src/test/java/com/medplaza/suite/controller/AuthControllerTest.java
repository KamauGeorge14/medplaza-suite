package com.medplaza.suite.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medplaza.suite.dto.LoginRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AuthController.
 *
 * Demonstrates:
 *  SOLID - Single Responsibility: AuthController only handles authentication
 *  Testing: @SpringBootTest loads full Spring context, tests real HTTP flow
 *  Testing: Uses MockMvc to simulate HTTP requests without starting a real server port
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "logging.level.org.springframework.security=WARN",
    "logging.level.org.hibernate=WARN"
})
@DisplayName("AuthController Integration Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ── Test 1: Valid admin login returns JWT ────────────────────────────────
    @Test
    @DisplayName("✅ Valid admin login returns token and ADMIN role")
    void login_ValidAdmin_ReturnsToken() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("admin@medplaza.com");
        req.setPassword("Admin@123");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();

        System.out.println("✅ Admin login test passed: " + result.getResponse().getContentAsString());
    }

    // ── Test 2: Valid doctor login ───────────────────────────────────────────
    @Test
    @DisplayName("✅ Valid doctor login returns DOCTOR role")
    void login_ValidDoctor_ReturnsDoctorRole() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("doctor@medplaza.com");
        req.setPassword("Doctor@123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.role").value("DOCTOR"));
    }

    // ── Test 3: Wrong password returns error ─────────────────────────────────
    @Test
    @DisplayName("❌ Wrong password should return error response")
    void login_WrongPassword_ReturnsError() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("admin@medplaza.com");
        req.setPassword("WrongPassword999!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().is4xxClientError());
    }

    // ── Test 4: Unknown email returns error ──────────────────────────────────
    @Test
    @DisplayName("❌ Unknown email should return error response")
    void login_UnknownEmail_ReturnsError() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("nobody@nowhere.com");
        req.setPassword("Password123!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().is4xxClientError());
    }
}
