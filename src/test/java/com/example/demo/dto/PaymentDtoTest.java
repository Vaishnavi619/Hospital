package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PaymentDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        PaymentDto dto = new PaymentDto();

        assertThat(dto).isNotNull();
        assertThat(dto.getAmount()).isEqualTo(0.0);
        assertThat(dto.getPatientId()).isZero();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        PaymentDto dto = new PaymentDto(1500.0, 42);

        assertThat(dto.getAmount()).isEqualTo(1500.0);
        assertThat(dto.getPatientId()).isEqualTo(42);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        PaymentDto dto = new PaymentDto();

        dto.setAmount(2000.0);
        dto.setPatientId(99);

        assertThat(dto.getAmount()).isEqualTo(2000.0);
        assertThat(dto.getPatientId()).isEqualTo(99);
    }
}
