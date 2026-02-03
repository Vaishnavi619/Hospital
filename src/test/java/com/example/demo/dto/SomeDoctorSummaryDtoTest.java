package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class SomeDoctorSummaryDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        SomeDoctorSummaryDto dto = new SomeDoctorSummaryDto();

        assertThat(dto).isNotNull();
        assertThat(dto.getDoctorId()).isZero();
        assertThat(dto.getDoctorName()).isNull();
        assertThat(dto.getSpecialization()).isNull();
        assertThat(dto.getTodayAvailableSlots()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        AvailableSlotDto slot = new AvailableSlotDto();
        slot.setStartTime("09:30");
        slot.setEndTime("09:45");

        List<AvailableSlotDto> slots = List.of(slot);

        SomeDoctorSummaryDto dto = new SomeDoctorSummaryDto(
                10,
                "Dr. Mehta",
                "Dermatology",
                slots
        );

        assertThat(dto.getDoctorId()).isEqualTo(10);
        assertThat(dto.getDoctorName()).isEqualTo("Dr. Mehta");
        assertThat(dto.getSpecialization()).isEqualTo("Dermatology");
        assertThat(dto.getTodayAvailableSlots()).isEqualTo(slots);
        assertThat(dto.getTodayAvailableSlots()).hasSize(1);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        SomeDoctorSummaryDto dto = new SomeDoctorSummaryDto();

        AvailableSlotDto slot1 = new AvailableSlotDto();
        slot1.setSlot("09:00 - 09:15");

        AvailableSlotDto slot2 = new AvailableSlotDto();
        slot2.setSlot("09:15 - 09:30");

        List<AvailableSlotDto> slots = List.of(slot1, slot2);

        dto.setDoctorId(25);
        dto.setDoctorName("Dr. Rao");
        dto.setSpecialization("Neurology");
        dto.setTodayAvailableSlots(slots);

        assertThat(dto.getDoctorId()).isEqualTo(25);
        assertThat(dto.getDoctorName()).isEqualTo("Dr. Rao");
        assertThat(dto.getSpecialization()).isEqualTo("Neurology");
        assertThat(dto.getTodayAvailableSlots()).isEqualTo(slots);
        assertThat(dto.getTodayAvailableSlots()).hasSize(2);
    }
}
