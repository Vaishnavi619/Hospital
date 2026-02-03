package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class DoctorTest {

    @Test
    void defaultConstructor_shouldCreateEmptyDoctorObject() {
        Doctor doctor = new Doctor();

        assertThat(doctor).isNotNull();
        assertThat(doctor.getDoctorId()).isZero();
        assertThat(doctor.getDoctorName()).isNull();
        assertThat(doctor.getExperience()).isZero();
        assertThat(doctor.getTimings()).isNull();
        assertThat(doctor.getSpecialization()).isNull();
        assertThat(doctor.getEmail()).isNull();
        assertThat(doctor.getUser()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        User user = new User();
        LocalTime timings = LocalTime.of(9, 30);

        Doctor doctor = new Doctor(
                "Dr. Smith",
                10,
                timings,
                "Cardiology",
                "dr.smith@example.com",
                user
        );

        assertThat(doctor.getDoctorName()).isEqualTo("Dr. Smith");
        assertThat(doctor.getExperience()).isEqualTo(10);
        assertThat(doctor.getTimings()).isEqualTo(timings);
        assertThat(doctor.getSpecialization()).isEqualTo("Cardiology");
        assertThat(doctor.getEmail()).isEqualTo("dr.smith@example.com");
        assertThat(doctor.getUser()).isEqualTo(user);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        Doctor doctor = new Doctor();
        User user = new User();
        LocalTime timings = LocalTime.of(14, 0);

        doctor.setDoctorId(1);
        doctor.setDoctorName("Dr. John");
        doctor.setExperience(5);
        doctor.setTimings(timings);
        doctor.setSpecialization("Orthopedics");
        doctor.setEmail("dr.john@example.com");
        doctor.setUser(user);

        assertThat(doctor.getDoctorId()).isEqualTo(1);
        assertThat(doctor.getDoctorName()).isEqualTo("Dr. John");
        assertThat(doctor.getExperience()).isEqualTo(5);
        assertThat(doctor.getTimings()).isEqualTo(timings);
        assertThat(doctor.getSpecialization()).isEqualTo("Orthopedics");
        assertThat(doctor.getEmail()).isEqualTo("dr.john@example.com");
        assertThat(doctor.getUser()).isEqualTo(user);
    }
}
