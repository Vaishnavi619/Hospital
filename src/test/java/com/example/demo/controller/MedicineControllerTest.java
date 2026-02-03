package com.example.demo.controller;


import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.entity.Medicine;
import com.example.demo.service.MedicineService;
import com.example.demo.utility.ResponseStructure;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.http.MediaType;

import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

@SuppressWarnings("java:S5738") // Allow @MockBean in test class
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class MedicineControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MedicineService medicineService;



    @Test
    @WithMockUser(roles = "DOCTOR")
    void testGetMedicineById() throws Exception {

        Medicine medicine = new Medicine();

        ResponseStructure<Medicine> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Found");
        response.setData(medicine);

        when(medicineService.getMedicineById(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/medicines/1"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= GET ALL =======================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllMedicines() throws Exception {

        List<Medicine> list = new ArrayList<>();

        ResponseStructure<List<Medicine>> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("All Medicines");
        response.setData(list);

        when(medicineService.getAllMedicine())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/medicines"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= UPDATE ========================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateMedicine() throws Exception {

        Medicine medicine = new Medicine();

        ResponseStructure<Medicine> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Updated");
        response.setData(medicine);

        when(medicineService.updateMedicine(1, medicine))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(put("/api/medicines/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(medicine)))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= DELETE ========================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteMedicine() throws Exception {

        Medicine medicine = new Medicine();

        ResponseStructure<Medicine> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Deleted");
        response.setData(medicine);

        when(medicineService.deleteMedicineById(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(delete("/api/medicines/1")
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= CSV UPLOAD ====================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUploadMedicinesCsv() throws Exception {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "medicines.csv",
                "text/csv",
                "name,price\nParacetamol,10".getBytes()
        );

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Uploaded");
        response.setData("Success");

        when(medicineService.saveMedicinesFromCsv(file))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(multipart("/api/medicines/upload-medicines")
                        .file(file)
                        .with(csrf()))
                .andExpect(status().isOk());
    }

}
