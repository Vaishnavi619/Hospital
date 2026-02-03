package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.dto.DoctorDto;
import com.example.demo.dto.DoctorRegistrationResponse;
import com.example.demo.entity.Doctor;
import com.example.demo.service.DoctorService;
import com.example.demo.utility.ResponseStructure;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

@SuppressWarnings("java:S5738") // Allow MockBean in tests
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ================= MOCK =================

    @MockitoBean
    private DoctorService doctorService;

    // =================================================
    // ================= SAVE ==========================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testSaveDoctor() throws Exception {

        DoctorDto dto = new DoctorDto();

        DoctorRegistrationResponse regResponse =
                new DoctorRegistrationResponse();

        ResponseStructure<DoctorRegistrationResponse> response =
                new ResponseStructure<>();

        response.setStatuscode(201);
        response.setMessage("Saved");
        response.setData(regResponse);

        when(doctorService.saveDoctor(any()))
                .thenReturn(ResponseEntity.status(201).body(response));

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    // =================================================
    // ================= GET ALL =======================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllDoctors() throws Exception {

        List<Doctor> doctors = new ArrayList<>();

        ResponseStructure<List<Doctor>> response =
                new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("All Doctors");
        response.setData(doctors);

        when(doctorService.getAllDoctors())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/doctors"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= GET BY ID =====================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetDoctorById() throws Exception {

        Doctor doctor = new Doctor();

        ResponseStructure<Doctor> response =
                new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("Found");
        response.setData(doctor);

        when(doctorService.getDoctorById(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/doctors/1"))
                .andExpect(status().isOk());
    }

}
