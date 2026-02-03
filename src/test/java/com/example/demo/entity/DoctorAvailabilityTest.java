package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class DoctorAvailabilityTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        DoctorAvailability availability = new DoctorAvailability();

        assertThat(availability).isNotNull();
        assertThat(availability.getDoctorAvailibilityId()).isZero();
        assertThat(availability.getDoctor()).isNull();
        assertThat(availability.getDayOfWeek()).isNull();
        assertThat(availability.getStartTime()).isNull();
        assertThat(availability.getEndTime()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        Doctor doctor = new Doctor();
        DayOfWeek day = DayOfWeek.MONDAY;
        LocalTime startTime = LocalTime.of(9, 0);
        LocalTime endTime = LocalTime.of(12, 0);

        DoctorAvailability availability =
                new DoctorAvailability(doctor, day, startTime, endTime);

        assertThat(availability.getDoctor()).isEqualTo(doctor);
        assertThat(availability.getDayOfWeek()).isEqualTo(day);
        assertThat(availability.getStartTime()).isEqualTo(startTime);
        assertThat(availability.getEndTime()).isEqualTo(endTime);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        DoctorAvailability availability = new DoctorAvailability();
        Doctor doctor = new Doctor();

        availability.setDoctorAvailibilityId(1);
        availability.setDoctor(doctor);
        availability.setDayOfWeek(DayOfWeek.FRIDAY);
        availability.setStartTime(LocalTime.of(14, 0));
        availability.setEndTime(LocalTime.of(18, 0));

        assertThat(availability.getDoctorAvailibilityId()).isEqualTo(1);
        assertThat(availability.getDoctor()).isEqualTo(doctor);
        assertThat(availability.getDayOfWeek()).isEqualTo(DayOfWeek.FRIDAY);
        assertThat(availability.getStartTime()).isEqualTo(LocalTime.of(14, 0));
        assertThat(availability.getEndTime()).isEqualTo(LocalTime.of(18, 0));
    }
}
