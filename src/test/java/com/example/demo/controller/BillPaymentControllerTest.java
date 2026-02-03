package com.example.demo.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.example.demo.entity.Bill;
import com.example.demo.ennums.PaymentStatus;
import com.example.demo.entity.Patient;
import com.example.demo.entity.User;
import com.example.demo.repository.BillRepository;
import com.example.demo.service.QrService;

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
class BillPaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ================= MOCKS =================

    @MockitoBean
    private BillRepository billRepository;

    @MockitoBean
    private QrService qrService;

    // =================================================
    // =============== GENERATE UPI QR =================
    // =================================================

    @Test
    @WithMockUser(username = "testuser", roles = "ADMIN")
    void testGenerateUpiQr_Success() throws Exception {

        // -------- User / Patient / Bill --------

        User user = new User();
        user.setUsername("testuser");

        Patient patient = new Patient();
        patient.setUser(user);

        Bill bill = new Bill();
        bill.setBillId(1);
        bill.setPatient(patient);
        bill.setTotalAmount(500.0);

        // -------- Mock Repo --------

        when(billRepository.findById(1))
                .thenReturn(Optional.of(bill));

        when(qrService.generateUpiQrForBill(bill))
                .thenReturn(bill);

        when(qrService.buildUpiUri(
                "hospital@upi",
                "Hospital",
                500.0,
                1))
                .thenReturn("upi://pay?test");

        when(billRepository.save(bill))
                .thenReturn(bill);

        // -------- Call API --------

        mockMvc.perform(get("/api/bills/1/upi-qr"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ============ CONFIRM MANUAL PAYMENT =============
    // =================================================

    @Test
    @WithMockUser(username = "testuser", roles = "ADMIN")
    void testConfirmManualPayment_Success() throws Exception {

        // -------- User / Patient / Bill --------

        User user = new User();
        user.setUsername("testuser");

        Patient patient = new Patient();
        patient.setUser(user);

        Bill bill = new Bill();
        bill.setBillId(1);
        bill.setPatient(patient);
        bill.setPaymentStatus(PaymentStatus.UNPAID);

        // -------- Mock Repo --------

        when(billRepository.findById(1))
                .thenReturn(Optional.of(bill));

        when(billRepository.save(bill))
                .thenReturn(bill);

        // -------- Request --------

        Map<String, String> request = new HashMap<>();
        request.put("txnRef", "TXN12345");

        // -------- Call API --------

        mockMvc.perform(post("/api/bills/1/confirm-manual")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

}
