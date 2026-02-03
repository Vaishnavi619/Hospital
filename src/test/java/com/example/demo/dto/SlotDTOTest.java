package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class SlotDTOTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {

        SlotDTO slot = new SlotDTO();

        assertThat(slot).isNotNull();
        assertThat(slot.getStartTime()).isNull();
        assertThat(slot.getEndTime()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetTimesCorrectly() {

        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(9, 15);

        SlotDTO slot = new SlotDTO(start, end);

        assertThat(slot.getStartTime()).isEqualTo(start);
        assertThat(slot.getEndTime()).isEqualTo(end);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {

        SlotDTO slot = new SlotDTO();

        LocalTime start = LocalTime.of(14, 30);
        LocalTime end = LocalTime.of(14, 45);

        slot.setStartTime(start);
        slot.setEndTime(end);

        assertThat(slot.getStartTime()).isEqualTo(start);
        assertThat(slot.getEndTime()).isEqualTo(end);
    }

    @Test
    void getDisplay_shouldReturnFormattedTimeRange() {

        LocalTime start = LocalTime.of(16, 0);
        LocalTime end = LocalTime.of(16, 15);

        SlotDTO slot = new SlotDTO(start, end);

        assertThat(slot.getDisplay())
                .isEqualTo("16:00 - 16:15");
    }

    @Test
    void toString_shouldReturnSameAsDisplay() {

        LocalTime start = LocalTime.of(10, 0);
        LocalTime end = LocalTime.of(10, 30);

        SlotDTO slot = new SlotDTO(start, end);

        // ✅ Sonar-compliant assertion
        assertThat(slot)
                .hasToString("10:00 - 10:30");
    }
}
