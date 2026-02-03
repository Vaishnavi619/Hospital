package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class PrescriptionDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        PrescriptionDto dto = new PrescriptionDto();

        assertThat(dto).isNotNull();
        assertThat(dto.getDiagnosis()).isNull();
        assertThat(dto.getDate()).isNull();
        assertThat(dto.getMedicines()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        PrescriptionDto dto = new PrescriptionDto();
        LocalDate date = LocalDate.of(2026, 1, 23);

        MedicineLineDto medicineLine = new MedicineLineDto();
        medicineLine.setMedicineName("Paracetamol");
        medicineLine.setDosage("1 tablet");

        List<MedicineLineDto> medicines = List.of(medicineLine);

        dto.setDiagnosis("Fever");
        dto.setDate(date);
        dto.setMedicines(medicines);

        assertThat(dto.getDiagnosis()).isEqualTo("Fever");
        assertThat(dto.getDate()).isEqualTo(date);
        assertThat(dto.getMedicines()).isEqualTo(medicines);
        assertThat(dto.getMedicines()).hasSize(1);
        assertThat(dto.getMedicines().get(0).getMedicineName()).isEqualTo("Paracetamol");
    }
}
