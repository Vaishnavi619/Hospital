package com.example.demo.controller;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import com.example.demo.ennums.Role;
import com.example.demo.entity.OtpVerification;
import com.example.demo.entity.User;
import com.example.demo.jwt.config.JwtService;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.OtpVerificationRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.EmailService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;


import org.springframework.context.annotation.Bean;

import org.springframework.http.MediaType;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@WebMvcTest(AuthController.class)
class AuthControllerTest {

    // ================= SECURITY CONFIG =================

    @TestConfiguration
    static class TestSecurityConfig {

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

            http
                    .csrf(csrf -> csrf.disable()) // ✅ Disable CSRF
                    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

            return http.build();
        }
    }

    // ================= MOCK MVC =================

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ================= MOCK BEANS =================

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private OtpVerificationRepository otpVerificationRepository;

    @MockitoBean
    private EmailService emailService;

    @MockitoBean
    private PatientRepository patientRepository;

    @MockitoBean
    private DoctorRepository doctorRepository;

    // =================================================
    // ================= LOGIN TEST ====================
    // =================================================

    @Test
    void testLoginWithEmail_Success() throws Exception {

        Map<String, String> request = Map.of(
                "email", "test@gmail.com"
        );

        User user = new User();
        user.setEmail("test@gmail.com");

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(otpVerificationRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= VERIFY OTP ====================
    // =================================================

    @Test
    void testVerifyOtp_Success() throws Exception {

        Map<String, String> request = Map.of(
                "email", "test@gmail.com",
                "otp", "123456"
        );

        // User mock
        User user = new User();
        user.setEmail("test@gmail.com");
        user.setRole(Role.PATIENT);

        // OTP mock
        OtpVerification otp = new OtpVerification();
        otp.setEmail("test@gmail.com");
        otp.setOtp("123456");
        otp.setTimestamp(LocalDateTime.now());

        when(otpVerificationRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(otp));

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(any()))
                .thenReturn("fake-jwt-token");

        mockMvc.perform(post("/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    // =================================================
    // ============ VERIFY OTP - WRONG OTP ==============
    // =================================================

    @Test
    void testVerifyOtp_InvalidOtp() throws Exception {

        Map<String, String> request = Map.of(
                "email", "test@gmail.com",
                "otp", "999999"
        );

        OtpVerification otp = new OtpVerification();
        otp.setEmail("test@gmail.com");
        otp.setOtp("123456");
        otp.setTimestamp(LocalDateTime.now());

        when(otpVerificationRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(otp));

        mockMvc.perform(post("/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // =================================================
    // ============ VERIFY OTP - NOT FOUND ==============
    // =================================================

    @Test
    void testVerifyOtp_OtpNotFound() throws Exception {

        Map<String, String> request = Map.of(
                "email", "test@gmail.com",
                "otp", "123456"
        );

        when(otpVerificationRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

}
