package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class PatientDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        PatientDto dto = new PatientDto();

        assertThat(dto).isNotNull();
        assertThat(dto.getFullName()).isNull();
        assertThat(dto.getAge()).isZero();
        assertThat(dto.getGender()).isNull();
        assertThat(dto.getPhone()).isZero();
        assertThat(dto.getAddress()).isNull();
        assertThat(dto.getRegisteredDate()).isNull();
        assertThat(dto.getEmail()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        LocalDate date = LocalDate.of(2026, 1, 23);

        PatientDto dto = new PatientDto(
                "Vaishnavi",
                22,
                "Female",
                9876543210L,
                "Bangalore",
                date,
                "vaishnavi@example.com"
        );

        assertThat(dto.getFullName()).isEqualTo("Vaishnavi");
        assertThat(dto.getAge()).isEqualTo(22);
        assertThat(dto.getGender()).isEqualTo("Female");
        assertThat(dto.getPhone()).isEqualTo(9876543210L);
        assertThat(dto.getAddress()).isEqualTo("Bangalore");
        assertThat(dto.getRegisteredDate()).isEqualTo(date);
        assertThat(dto.getEmail()).isEqualTo("vaishnavi@example.com");
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        PatientDto dto = new PatientDto();
        LocalDate date = LocalDate.of(2025, 12, 1);

        dto.setFullName("Test User");
        dto.setAge(30);
        dto.setGender("Male");
        dto.setPhone(9123456789L);
        dto.setAddress("Chennai");
        dto.setRegisteredDate(date);
        dto.setEmail("test@example.com");

        assertThat(dto.getFullName()).isEqualTo("Test User");
        assertThat(dto.getAge()).isEqualTo(30);
        assertThat(dto.getGender()).isEqualTo("Male");
        assertThat(dto.getPhone()).isEqualTo(9123456789L);
        assertThat(dto.getAddress()).isEqualTo("Chennai");
        assertThat(dto.getRegisteredDate()).isEqualTo(date);
        assertThat(dto.getEmail()).isEqualTo("test@example.com");
    }
}
