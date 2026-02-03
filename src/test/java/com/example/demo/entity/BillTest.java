package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.example.demo.ennums.PaymentMethod;
import com.example.demo.ennums.PaymentStatus;

import org.junit.jupiter.api.Test;

class BillTest {

    @Test
    void defaultConstructor_shouldInitializeWithUnpaidStatus() {
        Bill bill = new Bill();

        assertThat(bill.getPaymentStatus())
                .isEqualTo(PaymentStatus.UNPAID);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        Bill bill = new Bill();

        LocalDate billDate = LocalDate.of(2026, 1, 23);
        LocalDateTime expiresAt = LocalDateTime.of(2026, 1, 23, 12, 0);

        Patient patient = new Patient();
        Prescription prescription = new Prescription();

        bill.setBillId(1);
        bill.setBillDate(billDate);
        bill.setMedicineCharges(250.0);
        bill.setConsultationFee(500.0);
        bill.setTotalAmount(750.0);
        bill.setPaymentStatus(PaymentStatus.PAID);
        bill.setPaymentMethod(PaymentMethod. RAZORPAY_UPI);
        bill.setUpiId("test@upi");
        bill.setQrCodeUrl("http://qr-code-url");
        bill.setPaymentReference("PAY123");
        bill.setQrExpiresAt(expiresAt);
        bill.setPatient(patient);
        bill.setPrescription(prescription);

        assertThat(bill.getBillId()).isEqualTo(1);
        assertThat(bill.getBillDate()).isEqualTo(billDate);
        assertThat(bill.getMedicineCharges()).isEqualTo(250.0);
        assertThat(bill.getConsultationFee()).isEqualTo(500.0);
        assertThat(bill.getTotalAmount()).isEqualTo(750.0);
        assertThat(bill.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(bill.getPaymentMethod()).isEqualTo(PaymentMethod.RAZORPAY_UPI);
        assertThat(bill.getUpiId()).isEqualTo("test@upi");
        assertThat(bill.getQrCodeUrl()).isEqualTo("http://qr-code-url");
        assertThat(bill.getPaymentReference()).isEqualTo("PAY123");
        assertThat(bill.getQrExpiresAt()).isEqualTo(expiresAt);
        assertThat(bill.getPatient()).isEqualTo(patient);
        assertThat(bill.getPrescription()).isEqualTo(prescription);
    }
}
