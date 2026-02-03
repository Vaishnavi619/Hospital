package com.example.demo.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayInputStream;


import com.example.demo.service.InvoiceService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SuppressWarnings("java:S5738") // Allow MockBean in tests
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class InvoiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InvoiceService invoiceService;

    // =================================================
    // ============ DOWNLOAD SUCCESS ===================
    // =================================================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testDownloadInvoice_Success() throws Exception {

        byte[] pdfData = "test-pdf".getBytes();

        ByteArrayInputStream stream =
                new ByteArrayInputStream(pdfData);

        when(invoiceService.generateInvoice(1))
                .thenReturn(stream);

        mockMvc.perform(get("/api/invoices/1/download"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Disposition",
                        "attachment; filename=invoice_1.pdf"
                ));
    }





}
