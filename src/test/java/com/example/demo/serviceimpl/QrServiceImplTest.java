package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Base64;

import com.example.demo.entity.Bill;
import com.example.demo.service.QrService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class QrServiceImplTest {

    private QrService qrService;

    @BeforeEach
    void setUp() {
        qrService = new QrServiceImpl();
    }

    // ==================================================
    // buildUpiUri
    // ==================================================

    @Test
    void buildUpiUri_shouldGenerateValidUpiUri() {

        // Act
        String result =
                qrService.buildUpiUri(
                        "test@upi",
                        "Hospital",
                        250.456,
                        10
                );

        // Assert (Sonar-safe chain)
        assertThat(result)
                .isNotNull()
                .startsWith("upi://pay")
                .contains("pa=test@upi")
                .contains("pn=Hospital")
                .contains("am=250.46")
                .contains("cu=INR")
                .contains("tn=Bill10");
    }

    // ==================================================
    // generateQrBase64
    // ==================================================

    @Test
    void generateQrBase64_shouldReturnValidBase64Qr() {

        // Arrange
        String upiUri =
                "upi://pay?pa=test@upi&pn=Hospital&am=100.00&cu=INR&tn=Bill1";

        // Act
        String result =
                qrService.generateQrBase64(upiUri, 250);

        // Assert
        assertThat(result)
                .isNotNull()
                .isNotEmpty()
                .satisfies(base64 -> {

                    byte[] decoded =
                            Base64.getDecoder().decode(base64);

                    assertThat(decoded)
                            .isNotEmpty();
                });
    }
    @Test
    void generateQrBase64_shouldThrowException_whenInputIsNull() {

        // Act
        Throwable thrown =
                catchThrowable(() ->
                        qrService.generateQrBase64(null, 200));

        // Assert (matches real behavior)
        assertThat(thrown)
                .isInstanceOf(NullPointerException.class);
    }

    // ==================================================
    // generateUpiQrForBill
    // ==================================================

    @Test
    void generateUpiQrForBill_shouldGenerateQrAndUpdateBill() {

        // Arrange
        Bill bill = new Bill();
        bill.setBillId(5);
        bill.setTotalAmount(500.00);
        bill.setUpiId(null);

        // Act
        Bill result =
                qrService.generateUpiQrForBill(bill);

        // Assert (Single assertion chain)
        assertThat(result)
                .isNotNull()
                .satisfies(b -> {

                    assertThat(b.getQrCodeUrl())
                            .isNotNull()
                            .startsWith("data:image/png;base64,");

                    assertThat(b.getUpiId())
                            .isEqualTo("hospital@upi");

                    assertThat(b.getPaymentReference())
                            .startsWith("BILL-5-");

                    assertThat(b.getQrExpiresAt())
                            .isAfter(LocalDateTime.now());
                });
    }

    @Test
    void generateUpiQrForBill_shouldUseExistingUpiId() {

        // Arrange
        Bill bill = new Bill();
        bill.setBillId(7);
        bill.setTotalAmount(300);
        bill.setUpiId("custom@upi");

        // Act
        Bill result =
                qrService.generateUpiQrForBill(bill);

        // Assert
        assertThat(result)
                .satisfies(b -> {

                    assertThat(b.getUpiId())
                            .isEqualTo("custom@upi");

                    assertThat(b.getQrCodeUrl())
                            .isNotEmpty();
                });
    }
}
