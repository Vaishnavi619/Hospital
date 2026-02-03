package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InvoiceRequestDTOTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        InvoiceRequestDTO dto = new InvoiceRequestDTO();

        assertThat(dto).isNotNull();
        assertThat(dto.getBillId()).isZero();
    }

    @Test
    void setterAndGetter_shouldWorkCorrectly() {
        InvoiceRequestDTO dto = new InvoiceRequestDTO();

        dto.setBillId(123);

        assertThat(dto.getBillId()).isEqualTo(123);
    }
}
