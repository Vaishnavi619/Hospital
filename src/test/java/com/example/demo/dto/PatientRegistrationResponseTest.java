package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.demo.entity.Patient;

import org.junit.jupiter.api.Test;

class PatientRegistrationResponseTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        PatientRegistrationResponse response = new PatientRegistrationResponse();

        assertThat(response).isNotNull();
        assertThat(response.getPatient()).isNull();
        assertThat(response.getUsername()).isNull();
        assertThat(response.getPassword()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        PatientRegistrationResponse response = new PatientRegistrationResponse();
        Patient patient = new Patient();

        response.setPatient(patient);
        response.setUsername("patient123");
        response.setPassword("password123");

        assertThat(response.getPatient()).isEqualTo(patient);
        assertThat(response.getUsername()).isEqualTo("patient123");
        assertThat(response.getPassword()).isEqualTo("password123");
    }
}
