package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class VerifyOtpRequestTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        VerifyOtpRequest request = new VerifyOtpRequest();

        assertThat(request).isNotNull();
        assertThat(request.getUsername()).isNull();
        assertThat(request.getOtp()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        VerifyOtpRequest request = new VerifyOtpRequest("vaishnavi", "123456");

        assertThat(request.getUsername()).isEqualTo("vaishnavi");
        assertThat(request.getOtp()).isEqualTo("123456");
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        VerifyOtpRequest request = new VerifyOtpRequest();

        request.setUsername("testuser");
        request.setOtp("654321");

        assertThat(request.getUsername()).isEqualTo("testuser");
        assertThat(request.getOtp()).isEqualTo("654321");
    }
}
