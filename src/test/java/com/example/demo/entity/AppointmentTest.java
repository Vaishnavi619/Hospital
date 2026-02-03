package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;

import com.example.demo.ennums.AppointmentStatus;

import org.junit.jupiter.api.Test;

class AppointmentTest {

    @Test
    void defaultConstructor_shouldInitializeWithBookedStatus() {
        Appointment appointment = new Appointment();

        assertThat(appointment.getStatus())
                .isEqualTo(AppointmentStatus.BOOKED);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        Appointment appointment = new Appointment();

        LocalDate date = LocalDate.of(2026, 1, 23);
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(10, 30);

        Patient patient = new Patient();
        Doctor doctor = new Doctor();

        appointment.setAppointmentId(1);
        appointment.setAppointmentDate(date);
        appointment.setAppointmentTime(startTime);
        appointment.setReason("General Checkup");
        appointment.setStartTime(startTime);
        appointment.setEndTime(endTime);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setStatus(AppointmentStatus.CANCELLED);

        assertThat(appointment.getAppointmentId()).isEqualTo(1);
        assertThat(appointment.getAppointmentDate()).isEqualTo(date);
        assertThat(appointment.getAppointmentTime()).isEqualTo(startTime);
        assertThat(appointment.getReason()).isEqualTo("General Checkup");
        assertThat(appointment.getStartTime()).isEqualTo(startTime);
        assertThat(appointment.getEndTime()).isEqualTo(endTime);
        assertThat(appointment.getPatient()).isEqualTo(patient);
        assertThat(appointment.getDoctor()).isEqualTo(doctor);
        assertThat(appointment.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
    }
}
