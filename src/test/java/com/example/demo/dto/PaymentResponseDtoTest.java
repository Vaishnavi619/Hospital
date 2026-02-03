package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PaymentResponseDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        PaymentResponseDto dto = new PaymentResponseDto();

        assertThat(dto).isNotNull();
        assertThat(dto.getRazorpayPaymentId()).isNull();
        assertThat(dto.getRazorpayOrderId()).isNull();
        assertThat(dto.getStatus()).isNull();
        assertThat(dto.getBillId()).isZero();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        PaymentResponseDto dto = new PaymentResponseDto(
                "pay_12345",
                "order_67890",
                "SUCCESS",
                101
        );

        assertThat(dto.getRazorpayPaymentId()).isEqualTo("pay_12345");
        assertThat(dto.getRazorpayOrderId()).isEqualTo("order_67890");
        assertThat(dto.getStatus()).isEqualTo("SUCCESS");
        assertThat(dto.getBillId()).isEqualTo(101);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        PaymentResponseDto dto = new PaymentResponseDto();

        dto.setRazorpayPaymentId("pay_999");
        dto.setRazorpayOrderId("order_888");
        dto.setStatus("FAILED");
        dto.setBillId(202);

        assertThat(dto.getRazorpayPaymentId()).isEqualTo("pay_999");
        assertThat(dto.getRazorpayOrderId()).isEqualTo("order_888");
        assertThat(dto.getStatus()).isEqualTo("FAILED");
        assertThat(dto.getBillId()).isEqualTo(202);
    }
}
