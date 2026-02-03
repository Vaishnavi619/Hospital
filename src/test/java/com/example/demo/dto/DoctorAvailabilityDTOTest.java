package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DoctorAvailabilityDTOTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        DoctorAvailabilityDTO dto = new DoctorAvailabilityDTO();

        assertThat(dto).isNotNull();
        assertThat(dto.getDayOfWeek()).isNull();
        assertThat(dto.getStartTime()).isNull();
        assertThat(dto.getEndTime()).isNull();
        assertThat(dto.getSlotDuration()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        DoctorAvailabilityDTO dto = new DoctorAvailabilityDTO(
                "MONDAY",
                "09:00",
                "12:00",
                15
        );

        assertThat(dto.getDayOfWeek()).isEqualTo("MONDAY");
        assertThat(dto.getStartTime()).isEqualTo("09:00");
        assertThat(dto.getEndTime()).isEqualTo("12:00");
        assertThat(dto.getSlotDuration()).isEqualTo(15);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        DoctorAvailabilityDTO dto = new DoctorAvailabilityDTO();

        dto.setDayOfWeek("FRIDAY");
        dto.setStartTime("14:00");
        dto.setEndTime("18:00");
        dto.setSlotDuration(20);

        assertThat(dto.getDayOfWeek()).isEqualTo("FRIDAY");
        assertThat(dto.getStartTime()).isEqualTo("14:00");
        assertThat(dto.getEndTime()).isEqualTo("18:00");
        assertThat(dto.getSlotDuration()).isEqualTo(20);
    }
}
