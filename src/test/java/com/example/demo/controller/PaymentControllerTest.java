package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import com.example.demo.dto.PaymentDto;
import com.example.demo.dto.PaymentResponseDto;
import com.example.demo.ennums.PaymentStatus;
import com.example.demo.entity.Bill;
import com.example.demo.repository.BillRepository;
import com.example.demo.service.PaymentService;

import com.razorpay.Order;


import org.json.JSONObject;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.http.MediaType;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

   @MockitoBean
    private PaymentService paymentService;

    @MockitoBean
    private BillRepository billRepository;

    // =================================================
    // ================= CREATE ORDER ==================
    // =================================================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testCreateOrder_Success() throws Exception {

        PaymentDto dto = new PaymentDto();

        JSONObject json = new JSONObject();
        json.put("id", "order_123");

        Order order = new Order(json);

        when(paymentService.createOrder(any(PaymentDto.class)))
                .thenReturn(order);

        mockMvc.perform(post("/api/payments/create-order")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= CONFIRM PAYMENT ===============
    // =================================================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testConfirmPayment() throws Exception {

        when(paymentService.savePayment(
                "pay_123",
                "order_123",
                "success"))
                .thenReturn("Payment Saved");

        mockMvc.perform(post("/api/payments/confirm")
                        .with(csrf())
                        .param("razorpayPaymentId", "pay_123")
                        .param("razorpayOrderId", "order_123")
                        .param("status", "success"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= SAVE PAYMENT ==================
    // =================================================

    @Test
    @WithMockUser(roles = "PATIENT")
    void testSavePaymentStatus_Success() throws Exception {

        PaymentResponseDto dto = new PaymentResponseDto();
        dto.setBillId(1);
        dto.setRazorpayPaymentId("pay_999");

        Bill bill = new Bill();
        bill.setBillId(1);
        bill.setPaymentStatus(PaymentStatus.UNPAID);

        when(billRepository.findById(1))
                .thenReturn(Optional.of(bill));

        when(billRepository.save(any(Bill.class)))
                .thenReturn(bill);

        mockMvc.perform(post("/api/payments/save")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

}
