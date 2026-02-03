package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class QrCodeServiceImplTest {

    private QrCodeServiceImpl qrCodeService;

    @BeforeEach
    void setUp() {
        qrCodeService = new QrCodeServiceImpl();
    }

    // ====================================================
    // generateBase64QrCode - Success
    // ====================================================

    @Test
    void generateBase64QrCode_shouldReturnBase64String_whenInputIsValid() {

        // Arrange
        String text = "Hospital-QR-Test-123";

        // Act
        String result = qrCodeService.generateBase64QrCode(text);

        // Assert (Single chain → Sonar safe)
        assertThat(result)
                .isNotNull()
                .isNotBlank()
                .matches("^[A-Za-z0-9+/=]+$"); // Valid Base64 pattern
    }

    // ====================================================
    // generateBase64QrCode - Failure
    // ====================================================
    @Test
    void generateBase64QrCode_shouldThrowException_whenInputIsNull() {

        Throwable thrown =
                catchThrowable(() ->
                        qrCodeService.generateBase64QrCode(null));

        assertThat(thrown)
                .isNotNull()
                .isInstanceOf(NullPointerException.class);
    }


}
