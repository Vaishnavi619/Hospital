package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class PaymentTest {

    @Test
    void defaultConstructor_shouldCreateEmptyPaymentObject() {
        Payment payment = new Payment();

        assertThat(payment).isNotNull();
        assertThat(payment.getId()).isZero();
        assertThat(payment.getRazorpayOrderId()).isNull();
        assertThat(payment.getPaymentId()).isNull();
        assertThat(payment.getStatus()).isNull();
        assertThat(payment.getAmount()).isEqualTo(0.0);
        assertThat(payment.getCreatedAt()).isNull();
        assertThat(payment.getPatient()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        Patient patient = new Patient();
        LocalDateTime createdAt = LocalDateTime.of(2026, 1, 23, 14, 0);

        Payment payment = new Payment(
                "order_123",
                "pay_456",
                "SUCCESS",
                1500.0,
                createdAt,
                patient
        );

        assertThat(payment.getRazorpayOrderId()).isEqualTo("order_123");
        assertThat(payment.getPaymentId()).isEqualTo("pay_456");
        assertThat(payment.getStatus()).isEqualTo("SUCCESS");
        assertThat(payment.getAmount()).isEqualTo(1500.0);
        assertThat(payment.getCreatedAt()).isEqualTo(createdAt);
        assertThat(payment.getPatient()).isEqualTo(patient);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        Payment payment = new Payment();
        Patient patient = new Patient();
        LocalDateTime createdAt = LocalDateTime.of(2026, 1, 24, 10, 30);

        payment.setId(1);
        payment.setRazorpayOrderId("order_789");
        payment.setPaymentId("pay_999");
        payment.setStatus("FAILED");
        payment.setAmount(750.5);
        payment.setCreatedAt(createdAt);
        payment.setPatient(patient);

        assertThat(payment.getId()).isEqualTo(1);
        assertThat(payment.getRazorpayOrderId()).isEqualTo("order_789");
        assertThat(payment.getPaymentId()).isEqualTo("pay_999");
        assertThat(payment.getStatus()).isEqualTo("FAILED");
        assertThat(payment.getAmount()).isEqualTo(750.5);
        assertThat(payment.getCreatedAt()).isEqualTo(createdAt);
        assertThat(payment.getPatient()).isEqualTo(patient);
    }
}
