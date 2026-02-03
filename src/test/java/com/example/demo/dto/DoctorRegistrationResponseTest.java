package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.demo.entity.Doctor;

import org.junit.jupiter.api.Test;

class DoctorRegistrationResponseTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        DoctorRegistrationResponse response = new DoctorRegistrationResponse();

        assertThat(response).isNotNull();
        assertThat(response.getDoctor()).isNull();
        assertThat(response.getUsername()).isNull();
        assertThat(response.getPassword()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        DoctorRegistrationResponse response = new DoctorRegistrationResponse();
        Doctor doctor = new Doctor();

        response.setDoctor(doctor);
        response.setUsername("doctor123");
        response.setPassword("password123");

        assertThat(response.getDoctor()).isEqualTo(doctor);
        assertThat(response.getUsername()).isEqualTo("doctor123");
        assertThat(response.getPassword()).isEqualTo("password123");
    }
}
