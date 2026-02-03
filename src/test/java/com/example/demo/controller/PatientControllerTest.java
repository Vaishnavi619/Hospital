package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.dto.PatientDto;

import com.example.demo.entity.Patient;
import com.example.demo.service.PatientService;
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

@SuppressWarnings("java:S5738") // Allow @MockBean in tests
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PatientService patientService;

    // =================================================
    // ================= SAVE ==========================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testSavePatient() throws Exception {

        PatientDto dto = new PatientDto();

        Patient patient = new Patient();

        ResponseStructure<Patient> response = new ResponseStructure<>();
        response.setStatuscode(201);
        response.setMessage("Saved");
        response.setData(patient);

        when(patientService.savePatient(any(PatientDto.class)))
                .thenReturn(ResponseEntity.status(201).body(response));

        mockMvc.perform(post("/api/patients")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }

    // =================================================
    // ================= GET ALL =======================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllPatients() throws Exception {

        List<Patient> list = new ArrayList<>();

        ResponseStructure<List<Patient>> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("All");
        response.setData(list);

        when(patientService.getAllPatients())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= GET BY ID =====================
    // =================================================

    @Test
    @WithMockUser(roles = "RECEPTIONIST")
    void testGetPatientById() throws Exception {

        Patient patient = new Patient();

        ResponseStructure<Patient> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Found");
        response.setData(patient);

        when(patientService.getPatientById(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/patients/1"))
                .andExpect(status().isOk());
    }




    // =================================================
    // ================= DELETE ========================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeletePatient() throws Exception {

        Patient patient = new Patient();

        ResponseStructure<Patient> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Deleted");
        response.setData(patient);

        when(patientService.deletePatientById(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(delete("/api/patients/1")
                        .with(csrf()))
                .andExpect(status().isOk());
    }




    // =================================================
    // ================= CSV UPLOAD ====================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUploadCsv() throws Exception {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "patients.csv",
                "text/csv",
                "name,age\nJohn,25".getBytes()
        );

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Uploaded");
        response.setData("Success");

        when(patientService.saveBulkPatients(file))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(multipart("/api/patients/upload")
                        .file(file)
                        .with(csrf()))
                .andExpect(status().isOk());
    }

}
