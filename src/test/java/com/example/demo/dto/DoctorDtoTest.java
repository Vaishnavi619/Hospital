package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class DoctorDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        DoctorDto dto = new DoctorDto();

        assertThat(dto).isNotNull();
        assertThat(dto.getDoctorName()).isNull();
        assertThat(dto.getExperience()).isZero();
        assertThat(dto.getSpecialization()).isNull();
        assertThat(dto.getTimings()).isNull();
        assertThat(dto.getEmail()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        LocalTime timings = LocalTime.of(9, 30);

        DoctorDto dto = new DoctorDto(
                "Dr. Smith",
                10,
                "Cardiology",
                timings,
                "dr.smith@example.com"
        );

        assertThat(dto.getDoctorName()).isEqualTo("Dr. Smith");
        assertThat(dto.getExperience()).isEqualTo(10);
        assertThat(dto.getSpecialization()).isEqualTo("Cardiology");
        assertThat(dto.getTimings()).isEqualTo(timings);
        assertThat(dto.getEmail()).isEqualTo("dr.smith@example.com");
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        DoctorDto dto = new DoctorDto();
        LocalTime timings = LocalTime.of(14, 0);

        dto.setDoctorName("Dr. John");
        dto.setExperience(5);
        dto.setSpecialization("Orthopedics");
        dto.setTimings(timings);
        dto.setEmail("dr.john@example.com");

        assertThat(dto.getDoctorName()).isEqualTo("Dr. John");
        assertThat(dto.getExperience()).isEqualTo(5);
        assertThat(dto.getSpecialization()).isEqualTo("Orthopedics");
        assertThat(dto.getTimings()).isEqualTo(timings);
        assertThat(dto.getEmail()).isEqualTo("dr.john@example.com");
    }
}
