package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

class PatientTest {

    @Test
    void defaultConstructor_shouldCreateEmptyPatientObject() {
        Patient patient = new Patient();

        assertThat(patient).isNotNull();
        assertThat(patient.getPatientId()).isZero();
        assertThat(patient.getFullName()).isNull();
        assertThat(patient.getAge()).isZero();
        assertThat(patient.getGender()).isNull();
        assertThat(patient.getPhone()).isZero();
        assertThat(patient.getAddress()).isNull();
        assertThat(patient.getRegisteredDate()).isNull();
        assertThat(patient.getEmail()).isNull();
        assertThat(patient.getDoctor()).isNull();
        assertThat(patient.getAppointments()).isNull();
        assertThat(patient.getUser()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        Patient patient = new Patient();

        Doctor doctor = new Doctor();
        User user = new User();
        Appointment appointment = new Appointment();

        LocalDate registeredDate = LocalDate.of(2026, 1, 23);
        List<Appointment> appointments = Collections.singletonList(appointment);

        patient.setPatientId(1);
        patient.setFullName("Vaishnavi");
        patient.setAge(22);
        patient.setGender("Female");
        patient.setPhone(9876543210L);
        patient.setAddress("Bangalore");
        patient.setRegisteredDate(registeredDate);
        patient.setEmail("vaishnavi@example.com");
        patient.setDoctor(doctor);
        patient.setAppointments(appointments);
        patient.setUser(user);

        assertThat(patient.getPatientId()).isEqualTo(1);
        assertThat(patient.getFullName()).isEqualTo("Vaishnavi");
        assertThat(patient.getAge()).isEqualTo(22);
        assertThat(patient.getGender()).isEqualTo("Female");
        assertThat(patient.getPhone()).isEqualTo(9876543210L);
        assertThat(patient.getAddress()).isEqualTo("Bangalore");
        assertThat(patient.getRegisteredDate()).isEqualTo(registeredDate);
        assertThat(patient.getEmail()).isEqualTo("vaishnavi@example.com");
        assertThat(patient.getDoctor()).isEqualTo(doctor);
        assertThat(patient.getAppointments()).isEqualTo(appointments);
        assertThat(patient.getUser()).isEqualTo(user);
    }
}
