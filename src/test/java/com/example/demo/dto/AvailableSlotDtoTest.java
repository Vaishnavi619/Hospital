package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AvailableSlotDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        AvailableSlotDto dto = new AvailableSlotDto();

        assertThat(dto).isNotNull();
        assertThat(dto.getStartTime()).isNull();
        assertThat(dto.getEndTime()).isNull();
        assertThat(dto.getSlot()).isNull();
        assertThat(dto.getSlotTime()).isNull();
        assertThat(dto.getDisplay()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        AvailableSlotDto dto = new AvailableSlotDto();

        dto.setStartTime("16:00:00");
        dto.setEndTime("16:15:00");
        dto.setSlot("16:00 - 16:15");
        dto.setSlotTime("16:00:00");
        dto.setDisplay("4:00 PM – 4:15 PM");

        assertThat(dto.getStartTime()).isEqualTo("16:00:00");
        assertThat(dto.getEndTime()).isEqualTo("16:15:00");
        assertThat(dto.getSlot()).isEqualTo("16:00 - 16:15");
        assertThat(dto.getSlotTime()).isEqualTo("16:00:00");
        assertThat(dto.getDisplay()).isEqualTo("4:00 PM – 4:15 PM");
    }
}
