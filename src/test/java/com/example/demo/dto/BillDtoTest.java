package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BillDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        BillDto billDto = new BillDto();

        assertThat(billDto).isNotNull();
        assertThat(billDto.getBillId()).isZero();
        assertThat(billDto.getPatient()).isNull();
        assertThat(billDto.getPrescriptionId()).isZero();
        assertThat(billDto.getDiagnosis()).isNull();
        assertThat(billDto.getConsultationFee()).isEqualTo(0.0);
        assertThat(billDto.getMedicineCharges()).isEqualTo(0.0);
        assertThat(billDto.getTotalAmount()).isEqualTo(0.0);
        assertThat(billDto.getBillDate()).isNull();
        assertThat(billDto.getPaymentStatus()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        BillDto billDto = new BillDto();
        PatientDto patientDto = new PatientDto();

        billDto.setBillId(1);
        billDto.setPatient(patientDto);
        billDto.setPrescriptionId(101);
        billDto.setDiagnosis("Fever");
        billDto.setConsultationFee(500.0);
        billDto.setMedicineCharges(250.0);
        billDto.setTotalAmount(750.0);
        billDto.setBillDate("2026-01-25");
        billDto.setPaymentStatus("PAID");

        assertThat(billDto.getBillId()).isEqualTo(1);
        assertThat(billDto.getPatient()).isEqualTo(patientDto);
        assertThat(billDto.getPrescriptionId()).isEqualTo(101);
        assertThat(billDto.getDiagnosis()).isEqualTo("Fever");
        assertThat(billDto.getConsultationFee()).isEqualTo(500.0);
        assertThat(billDto.getMedicineCharges()).isEqualTo(250.0);
        assertThat(billDto.getTotalAmount()).isEqualTo(750.0);
        assertThat(billDto.getBillDate()).isEqualTo("2026-01-25");
        assertThat(billDto.getPaymentStatus()).isEqualTo("PAID");
    }
}
