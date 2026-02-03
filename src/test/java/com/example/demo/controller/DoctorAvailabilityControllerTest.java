package com.example.demo.controller;

import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.example.demo.dto.SlotDTO;
import com.example.demo.entity.DoctorAvailability;
import com.example.demo.service.DoctorAvailabilityService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.http.MediaType;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

@SuppressWarnings("java:S5738") // Allow MockBean in tests
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class DoctorAvailabilityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ================= MOCK =================

    @MockitoBean
    private DoctorAvailabilityService availabilityService;

    // =================================================
    // ================= ADD ===========================
    // =================================================

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testAddAvailability() throws Exception {

        DoctorAvailability availability = new DoctorAvailability();

        when(availabilityService.addAvailability(1, availability))
                .thenReturn(availability);

        mockMvc.perform(post("/api/doctor-availability/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(availability)))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= GET ===========================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAvailability() throws Exception {

        List<DoctorAvailability> list = new ArrayList<>();

        when(availabilityService.getAvailabilityByDoctor(1))
                .thenReturn(list);

        mockMvc.perform(get("/api/doctor-availability/1"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= GET SLOTS =====================
    // =================================================

    @Test
    @WithMockUser(roles = "RECEPTIONIST")
    void testGetAvailableSlots() throws Exception {

        List<SlotDTO> slots = new ArrayList<>();

        LocalDate date = LocalDate.of(2026, 1, 28);

        when(availabilityService.getAvailableSlots(1, date))
                .thenReturn(slots);

        mockMvc.perform(get("/api/doctor-availability/1/slots")
                        .param("date", "2026-01-28"))
                .andExpect(status().isOk());
    }

}
