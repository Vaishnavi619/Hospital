package com.example.demo.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.demo.service.ReportService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService reportService;


    // =================================================
    // =============== BILL STATUS =====================
    // =================================================

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void testGetBillStatusReport() throws Exception {

        List<Map<String, Object>> report = new ArrayList<>();

        Map<String, Object> row = new HashMap<>();
        row.put("status", "PAID");
        row.put("count", 15);

        report.add(row);

        when(reportService.getBillStatusCounts())
                .thenReturn(report);

        mockMvc.perform(get("/api/reports/bills-status"))
                .andExpect(status().isOk());
    }

}
