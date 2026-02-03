package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MedicineTest {

    @Test
    void defaultConstructor_shouldCreateEmptyMedicineObject() {
        Medicine medicine = new Medicine();

        assertThat(medicine).isNotNull();
        assertThat(medicine.getMedicineId()).isZero();
        assertThat(medicine.getName()).isNull();
        assertThat(medicine.getPrice()).isEqualTo(0.0);
        assertThat(medicine.isDiscontinued()).isFalse();
        assertThat(medicine.getManufacturerName()).isNull();
        assertThat(medicine.getType()).isNull();
        assertThat(medicine.getPackSizeLabel()).isNull();
        assertThat(medicine.getShortComposition1()).isNull();
        assertThat(medicine.getShortComposition2()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        Medicine medicine = new Medicine();

        medicine.setMedicineId(1);
        medicine.setName("Paracetamol");
        medicine.setPrice(25.5);
        medicine.setDiscontinued(true);
        medicine.setManufacturerName("ABC Pharma");
        medicine.setType("Tablet");
        medicine.setPackSizeLabel("10 tablets");
        medicine.setShortComposition1("Paracetamol 500mg");
        medicine.setShortComposition2("None");

        assertThat(medicine.getMedicineId()).isEqualTo(1);
        assertThat(medicine.getName()).isEqualTo("Paracetamol");
        assertThat(medicine.getPrice()).isEqualTo(25.5);
        assertThat(medicine.isDiscontinued()).isTrue();
        assertThat(medicine.getManufacturerName()).isEqualTo("ABC Pharma");
        assertThat(medicine.getType()).isEqualTo("Tablet");
        assertThat(medicine.getPackSizeLabel()).isEqualTo("10 tablets");
        assertThat(medicine.getShortComposition1()).isEqualTo("Paracetamol 500mg");
        assertThat(medicine.getShortComposition2()).isEqualTo("None");
    }
}
