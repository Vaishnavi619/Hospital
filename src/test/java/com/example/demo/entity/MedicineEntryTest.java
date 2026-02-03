package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MedicineEntryTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        MedicineEntry entry = new MedicineEntry();

        assertThat(entry).isNotNull();
        assertThat(entry.getId()).isZero();
        assertThat(entry.getPrescription()).isNull();
        assertThat(entry.getMedicine()).isNull();
        assertThat(entry.getDosage()).isNull();
        assertThat(entry.isMorning()).isFalse();
        assertThat(entry.isAfternoon()).isFalse();
        assertThat(entry.isNight()).isFalse();
        assertThat(entry.getNotes()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        Prescription prescription = new Prescription();
        Medicine medicine = new Medicine();

        MedicineEntry entry = new MedicineEntry(
                prescription,
                medicine,
                "1 tablet",
                true,
                false,
                true,
                "After food"
        );

        assertThat(entry.getPrescription()).isEqualTo(prescription);
        assertThat(entry.getMedicine()).isEqualTo(medicine);
        assertThat(entry.getDosage()).isEqualTo("1 tablet");
        assertThat(entry.isMorning()).isTrue();
        assertThat(entry.isAfternoon()).isFalse();
        assertThat(entry.isNight()).isTrue();
        assertThat(entry.getNotes()).isEqualTo("After food");
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        MedicineEntry entry = new MedicineEntry();
        Prescription prescription = new Prescription();
        Medicine medicine = new Medicine();

        entry.setId(1);
        entry.setPrescription(prescription);
        entry.setMedicine(medicine);
        entry.setDosage("2 tablets");
        entry.setMorning(false);
        entry.setAfternoon(true);
        entry.setNight(false);
        entry.setNotes("Before sleep");

        assertThat(entry.getId()).isEqualTo(1);
        assertThat(entry.getPrescription()).isEqualTo(prescription);
        assertThat(entry.getMedicine()).isEqualTo(medicine);
        assertThat(entry.getDosage()).isEqualTo("2 tablets");
        assertThat(entry.isMorning()).isFalse();
        assertThat(entry.isAfternoon()).isTrue();
        assertThat(entry.isNight()).isFalse();
        assertThat(entry.getNotes()).isEqualTo("Before sleep");
    }
}
