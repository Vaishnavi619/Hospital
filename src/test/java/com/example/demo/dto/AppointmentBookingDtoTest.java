package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AppointmentBookingDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        AppointmentBookingDto dto = new AppointmentBookingDto();

        assertThat(dto).isNotNull();
        assertThat(dto.getPatientId()).isZero();
        assertThat(dto.getDoctorId()).isZero();
        assertThat(dto.getAppointmentDate()).isNull();
        assertThat(dto.getAppointmentTime()).isNull();
        assertThat(dto.getReason()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        AppointmentBookingDto dto = new AppointmentBookingDto();

        dto.setPatientId(1);
        dto.setDoctorId(10);
        dto.setAppointmentDate("2026-01-25");
        dto.setAppointmentTime("10:30");
        dto.setReason("General checkup");

        assertThat(dto.getPatientId()).isEqualTo(1);
        assertThat(dto.getDoctorId()).isEqualTo(10);
        assertThat(dto.getAppointmentDate()).isEqualTo("2026-01-25");
        assertThat(dto.getAppointmentTime()).isEqualTo("10:30");
        assertThat(dto.getReason()).isEqualTo("General checkup");
    }
}
