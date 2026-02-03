package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class PrescriptionTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        Prescription prescription = new Prescription();

        assertThat(prescription).isNotNull();
        assertThat(prescription.getId()).isZero();        // ✅ FIXED
        assertThat(prescription.getDiagnosis()).isNull();
        assertThat(prescription.getDate()).isNull();
        assertThat(prescription.getAppointment()).isNull();
        assertThat(prescription.getDoctor()).isNull();
        assertThat(prescription.getPatient()).isNull();
        assertThat(prescription.getMedicinesJson()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        Appointment appointment = new Appointment();
        Doctor doctor = new Doctor();
        Patient patient = new Patient();
        LocalDate date = LocalDate.of(2026, 1, 23);

        Prescription prescription = new Prescription(
                "Fever",
                date,
                appointment,
                doctor,
                patient,
                "[{\"medicine\":\"Paracetamol\",\"dosage\":\"1 tablet\"}]"
        );

        assertThat(prescription.getDiagnosis()).isEqualTo("Fever");
        assertThat(prescription.getDate()).isEqualTo(date);
        assertThat(prescription.getAppointment()).isEqualTo(appointment);
        assertThat(prescription.getDoctor()).isEqualTo(doctor);
        assertThat(prescription.getPatient()).isEqualTo(patient);
        assertThat(prescription.getMedicinesJson())
                .isEqualTo("[{\"medicine\":\"Paracetamol\",\"dosage\":\"1 tablet\"}]");
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        Prescription prescription = new Prescription();
        Appointment appointment = new Appointment();
        Doctor doctor = new Doctor();
        Patient patient = new Patient();
        LocalDate date = LocalDate.of(2026, 1, 24);

        prescription.setId(1);
        prescription.setDiagnosis("Cold");
        prescription.setDate(date);
        prescription.setAppointment(appointment);
        prescription.setDoctor(doctor);
        prescription.setPatient(patient);
        prescription.setMedicinesJson("[{\"medicine\":\"Cetirizine\",\"dosage\":\"1 tablet\"}]");

        assertThat(prescription.getId()).isEqualTo(1);
        assertThat(prescription.getDiagnosis()).isEqualTo("Cold");
        assertThat(prescription.getDate()).isEqualTo(date);
        assertThat(prescription.getAppointment()).isEqualTo(appointment);
        assertThat(prescription.getDoctor()).isEqualTo(doctor);
        assertThat(prescription.getPatient()).isEqualTo(patient);
        assertThat(prescription.getMedicinesJson())
                .isEqualTo("[{\"medicine\":\"Cetirizine\",\"dosage\":\"1 tablet\"}]");
    }
}
