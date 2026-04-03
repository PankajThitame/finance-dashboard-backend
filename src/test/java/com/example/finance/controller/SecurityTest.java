package com.example.finance.controller;

import com.example.finance.config.SecurityConfig;
import com.example.finance.dto.AuthResponse;
import com.example.finance.dto.LoginRequest;
import com.example.finance.dto.RecordRequest;
import com.example.finance.entity.RecordType;
import com.example.finance.security.CustomUserDetailsService;
import com.example.finance.security.JwtAuthenticationFilter;
import com.example.finance.security.JwtUtil;
import com.example.finance.service.AuthService;
import com.example.finance.service.FinancialRecordService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(controllers = { AuthController.class, FinancialRecordController.class })
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class })
public class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private FinancialRecordService recordService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    // --- ACCESS CONTROL TESTS ---

    @Test
    void shouldFailWhenUnauthorizedRequestWithoutToken() throws Exception {
        // Attempting to access protected API without token
        mockMvc.perform(get("/api/records"))
                .andExpect(status().isUnauthorized()); // Expect 401
    }

    @Test
    @WithMockUser(username = "viewer", authorities = { "VIEWER" })
    void viewerCannotCreateRecord_ShouldReturnForbidden() throws Exception {
        RecordRequest request = new RecordRequest();
        request.setAmount(100.0);
        request.setType(RecordType.INCOME);
        request.setCategory("Test");
        request.setDate(LocalDate.now());

        mockMvc.perform(post("/api/records")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden()); // Expect 403
    }

    @Test
    @WithMockUser(username = "analyst", authorities = { "ANALYST" })
    void analystCannotCreateRecord_ShouldReturnForbidden() throws Exception {
        RecordRequest request = new RecordRequest();
        request.setAmount(100.0);
        request.setType(RecordType.INCOME);
        request.setCategory("Test");
        request.setDate(LocalDate.now());

        mockMvc.perform(post("/api/records")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden()); // Expect 403
    }

    @Test
    @WithMockUser(username = "admin", authorities = { "ADMIN" })
    void adminCanAccessRecords() throws Exception {
        mockMvc.perform(get("/api/records"))
                .andExpect(status().isOk()); // Extpect 200
    }

    // --- VALIDATION TESTS ---

    @Test
    void missingRequiredFields_ShouldThrowValidationError() throws Exception {
        // Login Request missing password
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()); // Expect 400 Bad Request
    }

    @Test
    void invalidEmail_ShouldThrowValidationError() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("not-an-email");
        request.setPassword("password");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()); // Expect 400 Bad Request
    }

    @Test
    @WithMockUser(username = "admin", authorities = { "ADMIN" })
    void negativeAmount_ShouldThrowValidationError() throws Exception {
        RecordRequest request = new RecordRequest();
        request.setAmount(-500.0); // Negative amount is invalid
        request.setType(RecordType.EXPENSE);
        request.setCategory("Shopping");
        request.setDate(LocalDate.now());

        mockMvc.perform(post("/api/records")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()); // Expect 400 Bad Request
    }
}
