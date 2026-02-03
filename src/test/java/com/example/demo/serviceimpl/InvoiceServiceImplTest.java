package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import com.example.demo.entity.*;
import com.example.demo.repository.BillRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceImplTest {

    @Mock
    private BillRepository billRepository;

    @InjectMocks
    private InvoiceServiceImpl invoiceService;

    private Bill bill;

    @BeforeEach
    void setUp() {

        // -------- Doctor --------
        Doctor doctor = new Doctor();
        doctor.setDoctorId(1);
        doctor.setDoctorName("Dr Smith");
        doctor.setSpecialization("Cardiology");

        // -------- Patient --------
        Patient patient = new Patient();
        patient.setPatientId(1);
        patient.setFullName("John");
        patient.setAge(28);
        patient.setPhone(9876543210L);

        // -------- Appointment --------
        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(LocalDate.now());
        appointment.setStartTime(LocalTime.of(9, 0));
        appointment.setEndTime(LocalTime.of(9, 30));

        // -------- Prescription --------
        Prescription prescription = new Prescription();
        prescription.setAppointment(appointment);

        // -------- Bill --------
        bill = new Bill();
        bill.setBillId(1);
        bill.setPatient(patient);
        bill.setPrescription(prescription);
        bill.setConsultationFee(500.0);
        bill.setMedicineCharges(250.0);
        bill.setTotalAmount(750.0);
        bill.setBillDate(LocalDate.now());
    }

    // ==================================================
    // SUCCESS CASE
    // ==================================================

    @Test
    void generateInvoice_shouldReturnPdfStream_whenBillExists() {

        // Arrange
        when(billRepository.findById(1))
                .thenReturn(Optional.of(bill));

        // Act
        ByteArrayInputStream result =
                invoiceService.generateInvoice(1);

        // Assert (Single assertion chain → Sonar Safe)
        assertThat(result)
                .isNotNull()
                .satisfies(stream ->
                        assertThat(stream.available()).isGreaterThan(100)
                );
    }


    // ==================================================
    // BILL NOT FOUND
    // ==================================================

    @Test
    void generateInvoice_shouldThrowException_whenBillNotFound() {

        // Arrange
        when(billRepository.findById(99))
                .thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() ->
                invoiceService.generateInvoice(99));

        // Assert
        assertThat(thrown)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Bill not found");
    }

    // ==================================================
    // PDF CONTENT VALIDATION
    // ==================================================

    @Test
    void generateInvoice_shouldGenerateNonEmptyPdf() {

        // Arrange
        when(billRepository.findById(1))
                .thenReturn(Optional.of(bill));

        // Act
        ByteArrayInputStream stream =
                invoiceService.generateInvoice(1);

        // Assert (Sonar safe)
        assertThat(stream)
                .isNotNull()
                .satisfies(s ->
                        assertThat(s.available()).isGreaterThan(100)
                );
    }


}
