package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class OtpVerificationTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        OtpVerification otpVerification = new OtpVerification();

        assertThat(otpVerification).isNotNull();
        assertThat(otpVerification.getId()).isZero();
        assertThat(otpVerification.getEmail()).isNull();
        assertThat(otpVerification.getOtp()).isNull();
        assertThat(otpVerification.getTimestamp()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 23, 11, 30);

        OtpVerification otpVerification =
                new OtpVerification("test@example.com", "123456", timestamp);

        assertThat(otpVerification.getEmail()).isEqualTo("test@example.com");
        assertThat(otpVerification.getOtp()).isEqualTo("123456");
        assertThat(otpVerification.getTimestamp()).isEqualTo(timestamp);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        OtpVerification otpVerification = new OtpVerification();
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 23, 12, 0);

        otpVerification.setId(1);
        otpVerification.setEmail("user@example.com");
        otpVerification.setOtp("654321");
        otpVerification.setTimestamp(timestamp);

        assertThat(otpVerification.getId()).isEqualTo(1);
        assertThat(otpVerification.getEmail()).isEqualTo("user@example.com");
        assertThat(otpVerification.getOtp()).isEqualTo("654321");
        assertThat(otpVerification.getTimestamp()).isEqualTo(timestamp);
    }
}
