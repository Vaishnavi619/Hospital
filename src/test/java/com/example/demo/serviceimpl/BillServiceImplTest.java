package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;

import java.util.Optional;

import com.example.demo.ennums.PaymentStatus;
import com.example.demo.entity.Bill;
import com.example.demo.entity.Patient;
import com.example.demo.entity.Prescription;
import com.example.demo.exception.InvalidJsonException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.BillRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.PrescriptionRepository;
import com.example.demo.service.PatientService;
import com.example.demo.utility.ResponseStructure;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class BillServiceImplTest {

    @Mock
    private BillRepository billRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private PatientService patientService;

    @InjectMocks
    private BillServiceImpl service;

    private Patient patient;
    private Prescription prescription;
    private Bill bill;

    @BeforeEach
    void setUp() {

        patient = new Patient();
        patient.setPatientId(1);

        prescription = new Prescription();
        prescription.setId(10);

        bill = new Bill();
        bill.setBillId(100);
        bill.setPatient(patient);
        bill.setPrescription(prescription);
    }

    // ------------------------------------------------
    // saveBill
    // ------------------------------------------------

    @Test
    void saveBill_shouldCreateBillSuccessfully() {

        String json =
                """
                [
                  {"price": 50},
                  {"price": 100}
                ]
                """;

        prescription.setMedicinesJson(json);

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        when(prescriptionRepository.findById(10))
                .thenReturn(Optional.of(prescription));

        when(billRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<Bill>> response =
                service.saveBill(1, 10, 200);

        Bill result = response.getBody().getData();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getMedicineCharges()).isEqualTo(150);
        assertThat(result.getTotalAmount()).isEqualTo(350);
        assertThat(result.getPaymentStatus()).isEqualTo(PaymentStatus.UNPAID);
        assertThat(result.getBillDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void saveBill_shouldFail_whenPatientNotFound() {

        when(patientRepository.findById(1))
                .thenReturn(Optional.empty());

        Throwable thrown = catchThrowable(() ->
                service.saveBill(1, 10, 100));

        assertThat(thrown)
                .isInstanceOf(UserNotFoundException.class);
    }

    // ------------------------------------------------
    // getBillById
    // ------------------------------------------------

    @Test
    void getBillById_shouldReturnBill() {

        when(billRepository.findById(100))
                .thenReturn(Optional.of(bill));

        ResponseEntity<ResponseStructure<Bill>> response =
                service.getBillById(100);

        assertThat(response.getBody().getData().getBillId())
                .isEqualTo(100);
    }

    @Test
    void getBillById_shouldFail_whenNotFound() {

        when(billRepository.findById(100))
                .thenReturn(Optional.empty());

        Throwable thrown = catchThrowable(() ->
                service.getBillById(100));

        assertThat(thrown)
                .isInstanceOf(UserNotFoundException.class);
    }

    // ------------------------------------------------
    // getAllBills
    // ------------------------------------------------

    @Test
    void getAllBills_shouldReturnList() {

        when(billRepository.findAll())
                .thenReturn(List.of(bill));

        ResponseEntity<ResponseStructure<List<Bill>>> response =
                service.getAllBills();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getData()).hasSize(1);
    }

    @Test
    void getAllBills_shouldReturnNotFound_whenEmpty() {

        when(billRepository.findAll())
                .thenReturn(List.of());

        ResponseEntity<ResponseStructure<List<Bill>>> response =
                service.getAllBills();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getData()).isEmpty();
    }

    // ------------------------------------------------
    // deleteBillById
    // ------------------------------------------------

    @Test
    void deleteBillById_shouldDeleteSuccessfully() {

        when(billRepository.findById(100))
                .thenReturn(Optional.of(bill));

        ResponseEntity<ResponseStructure<Bill>> response =
                service.deleteBillById(100);

        verify(billRepository).delete(bill);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    // ------------------------------------------------
    // updateBill
    // ------------------------------------------------

    @Test
    void updateBill_shouldUpdateSuccessfully() {

        prescription.setMedicinesJson("[{\"price\":50}]");

        bill.setPrescription(prescription);

        Bill updated = new Bill();
        updated.setConsultationFee(200);

        when(billRepository.findById(100))
                .thenReturn(Optional.of(bill));

        when(billRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<Bill>> response =
                service.updateBill(100, updated);

        Bill result = response.getBody().getData();

        assertThat(result.getConsultationFee()).isEqualTo(200);
        assertThat(result.getTotalAmount()).isEqualTo(250);
    }

    // ------------------------------------------------
    // getBillsForLoggedInPatient
    // ------------------------------------------------

    @Test
    void getBillsForLoggedInPatient_shouldReturnBills() {

        ResponseStructure<Patient> structure = new ResponseStructure<>();
        structure.setData(patient);

        ResponseEntity<ResponseStructure<Patient>> patientResponse =
                ResponseEntity.ok(structure);

        when(patientService.getLoggedInPatient())
                .thenReturn(patientResponse);

        when(billRepository.findByPatient(patient))
                .thenReturn(List.of(bill));

        ResponseEntity<ResponseStructure<List<Bill>>> response =
                service.getBillsForLoggedInPatient();

        assertThat(response.getBody().getData()).hasSize(1);
    }

    @Test
    void getBillsForLoggedInPatient_shouldFail_whenNoPatient() {

        ResponseStructure<Patient> structure = new ResponseStructure<>();

        ResponseEntity<ResponseStructure<Patient>> patientResponse =
                ResponseEntity.ok(structure);

        when(patientService.getLoggedInPatient())
                .thenReturn(patientResponse);

        Throwable thrown = catchThrowable(() ->
                service.getBillsForLoggedInPatient());

        assertThat(thrown)
                .isInstanceOf(UserNotFoundException.class);
    }

    // ------------------------------------------------
    // calculateMedicineCharges (invalid json)
    // ------------------------------------------------

    @Test
    void saveBill_shouldFail_whenInvalidJson() {

        prescription.setMedicinesJson("invalid-json");

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        when(prescriptionRepository.findById(10))
                .thenReturn(Optional.of(prescription));

        Throwable thrown = catchThrowable(() ->
                service.saveBill(1, 10, 100));

        assertThat(thrown)
                .isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void saveBill_shouldHandleMissingPriceGracefully() {

        prescription.setMedicinesJson(
                "[{\"price\":\"abc\"},{\"price\":null}]"
        );

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        when(prescriptionRepository.findById(10))
                .thenReturn(Optional.of(prescription));

        when(billRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<Bill>> response =
                service.saveBill(1, 10, 100);

        Bill result = response.getBody().getData();

        assertThat(result.getMedicineCharges()).isZero();
        assertThat(result.getTotalAmount()).isEqualTo(100);
    }
}
