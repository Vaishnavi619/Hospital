package com.example.demo.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.entity.PatientIndex;
import com.example.demo.service.PatientSearchService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class PatientSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientSearchService searchService;

    // =================================================
    // ================= SEARCH BY NAME ================
    // =================================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testSearchByName() throws Exception {

        List<PatientIndex> list = new ArrayList<>();

        when(searchService.searchByName("john"))
                .thenReturn(list);

        mockMvc.perform(get("/api/patients/search/name/john"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= SEARCH BY ADDRESS =============
    // =================================================

    @Test
    @WithMockUser(roles = "RECEPTIONIST")
    void testSearchByAddress() throws Exception {

        List<PatientIndex> list = new ArrayList<>();

        when(searchService.searchByAddress("Bangalore"))
                .thenReturn(list);

        mockMvc.perform(get("/api/patients/search/address/Bangalore"))
                .andExpect(status().isOk());
    }

}
