package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MedicineLineDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        MedicineLineDto dto = new MedicineLineDto();

        assertThat(dto).isNotNull();
        assertThat(dto.getMedicineId()).isNull();
        assertThat(dto.getMedicineName()).isNull();
        assertThat(dto.getDosage()).isNull();
        assertThat(dto.isMorning()).isFalse();
        assertThat(dto.isAfternoon()).isFalse();
        assertThat(dto.isNight()).isFalse();
        assertThat(dto.getPrice()).isNull();
        assertThat(dto.getSpecialInstructions()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        MedicineLineDto dto = new MedicineLineDto();

        dto.setMedicineId(101);
        dto.setMedicineName("Paracetamol");
        dto.setDosage("1 tablet");
        dto.setMorning(true);
        dto.setAfternoon(false);
        dto.setNight(true);
        dto.setPrice(25.0);
        dto.setSpecialInstructions("After food");

        assertThat(dto.getMedicineId()).isEqualTo(101);
        assertThat(dto.getMedicineName()).isEqualTo("Paracetamol");
        assertThat(dto.getDosage()).isEqualTo("1 tablet");
        assertThat(dto.isMorning()).isTrue();
        assertThat(dto.isAfternoon()).isFalse();
        assertThat(dto.isNight()).isTrue();
        assertThat(dto.getPrice()).isEqualTo(25.0);
        assertThat(dto.getSpecialInstructions()).isEqualTo("After food");
    }
}
