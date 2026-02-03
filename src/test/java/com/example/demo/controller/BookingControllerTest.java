package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.example.demo.dto.AppointmentBookingDto;
import com.example.demo.dto.AvailableSlotDto;
import com.example.demo.dto.SomeDoctorSummaryDto;
import com.example.demo.entity.Appointment;
import com.example.demo.service.AppointmentBookingService;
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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AppointmentBookingService bookingService;

    // =================================================
    // ================= GET DOCTORS ===================
    // =================================================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testGetDoctors() throws Exception {

        List<SomeDoctorSummaryDto> doctors = new ArrayList<>();

        ResponseStructure<List<SomeDoctorSummaryDto>> response =
                new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("Doctors");
        response.setData(doctors);

        when(bookingService.getDoctorsWithSlots())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/bookings/doctors"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ============ GET AVAILABLE SLOTS ================
    // =================================================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testGetAvailableSlots() throws Exception {

        List<AvailableSlotDto> slots = new ArrayList<>();

        ResponseStructure<List<AvailableSlotDto>> response =
                new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("Slots");
        response.setData(slots);

        LocalDate date = LocalDate.of(2026, 1, 28);

        when(bookingService.getAvailableSlots(1, date))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/bookings/doctors/1/available-slots")
                        .param("date", "2026-01-28"))
                .andExpect(status().isOk());
    }

    // =================================================
    // =============== BOOK APPOINTMENT ================
    // =================================================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testBookAppointment() throws Exception {

        AppointmentBookingDto dto = new AppointmentBookingDto();

        Appointment appointment = new Appointment();

        ResponseStructure<Appointment> response =
                new ResponseStructure<>();

        response.setStatuscode(201);
        response.setMessage("Booked");
        response.setData(appointment);

        when(bookingService.bookAppointment(any()))
                .thenReturn(ResponseEntity.status(201).body(response));

        mockMvc.perform(post("/api/bookings/appointments/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

}
