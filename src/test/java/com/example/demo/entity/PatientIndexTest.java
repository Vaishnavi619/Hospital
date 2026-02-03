package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PatientIndexTest {

    @Test
    void noArgsConstructor_shouldCreateEmptyObject() {
        PatientIndex patientIndex = new PatientIndex();

        assertThat(patientIndex).isNotNull();
        assertThat(patientIndex.getId()).isNull();
        assertThat(patientIndex.getFullName()).isNull();
        assertThat(patientIndex.getAge()).isZero();
        assertThat(patientIndex.getGender()).isNull();
        assertThat(patientIndex.getPhone()).isZero();
        assertThat(patientIndex.getAddress()).isNull();
        assertThat(patientIndex.getRegisteredDate()).isNull();
        assertThat(patientIndex.getEmail()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        PatientIndex patientIndex = new PatientIndex();

        patientIndex.setId("1");
        patientIndex.setFullName("Vaishnavi");
        patientIndex.setAge(22);
        patientIndex.setGender("Female");
        patientIndex.setPhone(9876543210L);
        patientIndex.setAddress("Bangalore");
        patientIndex.setRegisteredDate("2026-01-23");
        patientIndex.setEmail("vaishnavi@example.com");

        assertThat(patientIndex.getId()).isEqualTo("1");
        assertThat(patientIndex.getFullName()).isEqualTo("Vaishnavi");
        assertThat(patientIndex.getAge()).isEqualTo(22);
        assertThat(patientIndex.getGender()).isEqualTo("Female");
        assertThat(patientIndex.getPhone()).isEqualTo(9876543210L);
        assertThat(patientIndex.getAddress()).isEqualTo("Bangalore");
        assertThat(patientIndex.getRegisteredDate()).isEqualTo("2026-01-23");
        assertThat(patientIndex.getEmail()).isEqualTo("vaishnavi@example.com");
    }
}
