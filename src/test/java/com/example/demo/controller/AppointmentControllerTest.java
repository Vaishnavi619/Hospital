package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.User;
import com.example.demo.jwt.config.JwtService;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.DoctorService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;


import org.springframework.context.annotation.Bean;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.entity.Appointment;
import com.example.demo.service.AppointmentService;
import com.example.demo.service.PatientService;
import com.example.demo.utility.ResponseStructure;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(AppointmentController.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AppointmentControllerTest {

    // ================= SECURITY CONFIG =================

    @TestConfiguration
    static class TestSecurityConfig {

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

            http
                    .csrf(csrf -> csrf.disable())   // ✅ No CSRF
                    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

            return http.build();
        }
    }

    // ================= MOCK MVC =================

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentService appointmentService;

    @MockitoBean
    private PatientService patientService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private DoctorService doctorService;

    @Autowired
    private ObjectMapper objectMapper;

    // ================= SAVE =================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testSaveAppointment() throws Exception {

        Appointment appointment = new Appointment();

        ResponseStructure<Appointment> response = new ResponseStructure<>();
        response.setStatuscode(201);
        response.setMessage("Saved");
        response.setData(appointment);

        when(appointmentService.saveAppointment(any()))
                .thenReturn(ResponseEntity.status(201).body(response));

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appointment)))
                .andExpect(status().isCreated());
    }

    // ================= GET BY ID =================

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testGetAppointmentById() throws Exception {

        Appointment appointment = new Appointment();

        ResponseStructure<Appointment> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Found");
        response.setData(appointment);

        when(appointmentService.getAppointmentById(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/appointments/1"))
                .andExpect(status().isOk());
    }

    // ================= GET ALL =================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllAppointments() throws Exception {

        List<Appointment> list = new ArrayList<>();

        ResponseStructure<List<Appointment>> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("All");
        response.setData(list);

        when(appointmentService.getAllAppointments())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/appointments"))
                .andExpect(status().isOk());
    }

    // ================= DELETE =================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteAppointment() throws Exception {

        Appointment appointment = new Appointment();

        ResponseStructure<Appointment> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Deleted");
        response.setData(appointment);

        when(appointmentService.deleteAppointmentById(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(delete("/api/appointments/1"))
                .andExpect(status().isOk());
    }

    // ================= UPDATE =================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateAppointment() throws Exception {

        Appointment appointment = new Appointment();

        ResponseStructure<Appointment> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Updated");
        response.setData(appointment);

        when(appointmentService.updateAppointment(anyInt(), any()))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(put("/api/appointments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appointment)))
                .andExpect(status().isOk());
    }

    // ================= PATIENT =================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testGetPatientAppointments() throws Exception {

        List<Appointment> list = new ArrayList<>();

        ResponseStructure<List<Appointment>> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Patient Appointments");
        response.setData(list);

        when(patientService.getLoggedInPatientAppointments())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/appointments/patient/appointments"))
                .andExpect(status().isOk());
    }

    // ================= DOCTOR =================

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testGetDoctorAppointments() throws Exception {

        Doctor doctor = new Doctor();
        List<Appointment> list = new ArrayList<>();

        when(doctorService.getLoggedInDoctor())
                .thenReturn(doctor);

        when(appointmentService.getAppointmentsByDoctor(doctor))
                .thenReturn(list);

        mockMvc.perform(get("/api/appointments/doctor/appointments"))
                .andExpect(status().isOk());
    }

    // ================= CANCEL =================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testCancelAppointment() throws Exception {

        Appointment appointment = new Appointment();

        User user = new User();
        user.setUserId(1);

        when(jwtService.extractUsername(any()))
                .thenReturn("testuser");

        when(userRepository.findByUsername("testuser"))
                .thenReturn(Optional.of(user));

        when(appointmentService.cancelAppointment(1, 1))
                .thenReturn(appointment);

        mockMvc.perform(post("/api/appointments/1/cancel")
                        .header("Authorization", "Bearer token"))
                .andExpect(status().isOk());
    }

}
