package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MedicineEventTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        MedicineEvent event = new MedicineEvent();

        assertThat(event).isNotNull();
        assertThat(event.getName()).isNull();
        assertThat(event.getPrice()).isEqualTo(0.0);
        assertThat(event.isDiscontinued()).isFalse();
        assertThat(event.getManufacturerName()).isNull();
        assertThat(event.getType()).isNull();
        assertThat(event.getPackSizeLabel()).isNull();
        assertThat(event.getShortComposition1()).isNull();
        assertThat(event.getShortComposition2()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        MedicineEvent event = new MedicineEvent();

        event.setName("Paracetamol");
        event.setPrice(25.5);
        event.setDiscontinued(true);
        event.setManufacturerName("ABC Pharma");
        event.setType("Tablet");
        event.setPackSizeLabel("10 tablets");
        event.setShortComposition1("Paracetamol 500mg");
        event.setShortComposition2("None");

        assertThat(event.getName()).isEqualTo("Paracetamol");
        assertThat(event.getPrice()).isEqualTo(25.5);
        assertThat(event.isDiscontinued()).isTrue();
        assertThat(event.getManufacturerName()).isEqualTo("ABC Pharma");
        assertThat(event.getType()).isEqualTo("Tablet");
        assertThat(event.getPackSizeLabel()).isEqualTo("10 tablets");
        assertThat(event.getShortComposition1()).isEqualTo("Paracetamol 500mg");
        assertThat(event.getShortComposition2()).isEqualTo("None");
    }
}
