package com.example.demo.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.entity.Prescription;
import com.example.demo.service.PrescriptionService;
import com.example.demo.utility.ResponseStructure;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class PrescriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PrescriptionService prescriptionService;



    // =================================================
    // ================= GET ALL =======================
    // =================================================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testGetAllPrescriptions() throws Exception {

        List<Prescription> list = new ArrayList<>();

        ResponseStructure<List<Prescription>> response =
                new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("All");
        response.setData(list);

        when(prescriptionService.getAllPrescriptions())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/prescriptions"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= GET BY ID =====================
    // =================================================

    @Test
    @WithMockUser(roles = "RECEPTIONIST")
    void testGetPrescriptionById() throws Exception {

        Prescription prescription = new Prescription();

        ResponseStructure<Prescription> response =
                new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("Found");
        response.setData(prescription);

        when(prescriptionService.getPrescriptionById(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/prescriptions/1"))
                .andExpect(status().isOk());
    }


    // =================================================
    // ================= DELETE ========================
    // =================================================

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void testDeletePrescription() throws Exception {

        Prescription prescription = new Prescription();

        ResponseStructure<Prescription> response =
                new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("Deleted");
        response.setData(prescription);

        when(prescriptionService.deletePrescription(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(delete("/api/prescriptions/1")
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    // =================================================
    // ============ DOCTOR PRESCRIPTIONS ===============
    // =================================================

    @Test
    @WithMockUser(roles = "DOCTOR")
    void testGetPrescriptionsForDoctor() throws Exception {

        List<Prescription> list = new ArrayList<>();

        ResponseStructure<List<Prescription>> response =
                new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("Doctor Prescriptions");
        response.setData(list);

        when(prescriptionService.getPrescriptionsForLoggedInDoctor())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/prescriptions/doctor/view-prescriptions"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ============ PATIENT PRESCRIPTIONS ==============
    // =================================================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testGetPrescriptionsForPatient() throws Exception {

        List<Prescription> list = new ArrayList<>();

        ResponseStructure<List<Prescription>> response =
                new ResponseStructure<>();

        response.setStatuscode(200);
        response.setMessage("Patient Prescriptions");
        response.setData(list);

        when(prescriptionService.getPrescriptionsForLoggedInPatient())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/prescriptions/patient/view-prescriptions"))
                .andExpect(status().isOk());
    }


}
