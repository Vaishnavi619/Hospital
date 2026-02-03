package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.MedicineEvent;
import com.example.demo.entity.Medicine;
import com.example.demo.exception.NoDataFoundInDatabaseException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.kafka.MedicineProducer;
import com.example.demo.repository.MedicineRepository;
import com.example.demo.utility.ResponseStructure;

@ExtendWith(MockitoExtension.class)
class MedicineServiceImplTest {

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private MedicineProducer medicineProducer;

    @InjectMocks
    private MedicineServiceImpl medicineService;

    private Medicine medicine;

    @BeforeEach
    void setUp() {

        medicine = new Medicine();
        medicine.setMedicineId(1);
        medicine.setName("Paracetamol");
        medicine.setPrice(50);
        medicine.setType("Tablet");
    }

    // =====================================================
    // saveMedicine
    // =====================================================

    @Test
    void saveMedicine_shouldSaveSuccessfully() {

        when(medicineRepository.save(any()))
                .thenReturn(medicine);

        ResponseEntity<ResponseStructure<Medicine>> response =
                medicineService.saveMedicine(medicine);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {
                    assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(r.getBody())
                            .isNotNull()
                            .satisfies(body -> {
                                assertThat(body.getData()).isEqualTo(medicine);
                                assertThat(body.getMessage())
                                        .isEqualTo("Medicine Added Successfully");
                            });
                });
    }

    // =====================================================
    // getMedicineById
    // =====================================================

    @Test
    void getMedicineById_shouldReturnMedicine() {

        when(medicineRepository.findById(1))
                .thenReturn(Optional.of(medicine));

        ResponseEntity<ResponseStructure<Medicine>> response =
                medicineService.getMedicineById(1);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {
                    assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(r.getBody().getData()).isEqualTo(medicine);
                });
    }

    @Test
    void getMedicineById_shouldThrowException_whenNotFound() {

        when(medicineRepository.findById(99))
                .thenReturn(Optional.empty());

        Throwable thrown = catchThrowable(() ->
                medicineService.getMedicineById(99));

        assertThat(thrown)
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("Medicine Not Found");
    }

    // =====================================================
    // getAllMedicine
    // =====================================================

    @Test
    void getAllMedicine_shouldReturnList() {

        when(medicineRepository.findAll())
                .thenReturn(List.of(medicine));

        ResponseEntity<ResponseStructure<List<Medicine>>> response =
                medicineService.getAllMedicine();

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {
                    assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody().getData())
                            .isNotEmpty()
                            .hasSize(1)
                            .contains(medicine);
                });
    }

    @Test
    void getAllMedicine_shouldThrowException_whenEmpty() {

        when(medicineRepository.findAll())
                .thenReturn(List.of());

        Throwable thrown = catchThrowable(() ->
                medicineService.getAllMedicine());

        assertThat(thrown)
                .isInstanceOf(NoDataFoundInDatabaseException.class)
                .hasMessage("No Medicine data Found");
    }

    // =====================================================
    // deleteMedicineById
    // =====================================================

    @Test
    void deleteMedicineById_shouldDeleteSuccessfully() {

        when(medicineRepository.findById(1))
                .thenReturn(Optional.of(medicine));

        ResponseEntity<ResponseStructure<Medicine>> response =
                medicineService.deleteMedicineById(1);

        verify(medicineRepository).delete(medicine);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {
                    assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(r.getBody().getData()).isEqualTo(medicine);
                });
    }

    // =====================================================
    // updateMedicine
    // =====================================================

    @Test
    void updateMedicine_shouldUpdateSuccessfully() {

        Medicine updated = new Medicine();
        updated.setName("NewName");
        updated.setPrice(100);

        when(medicineRepository.findById(1))
                .thenReturn(Optional.of(medicine));

        when(medicineRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<Medicine>> response =
                medicineService.updateMedicine(1, updated);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    Medicine result = r.getBody().getData();

                    assertThat(result)
                            .extracting(
                                    Medicine::getName,
                                    Medicine::getPrice
                            )
                            .containsExactly("NewName", 100.0);
                });
    }

    // =====================================================
    // CSV Upload - Success
    // =====================================================

    @Test
    void saveMedicinesFromCsv_shouldProcessValidCsv() {

        String csv =
                "name,price,discontinued,manufacturer,type,pack,comp1,comp2\n" +
                        "Paracetamol,50,false,ABC,Tablet,10,Para,Ace";

        MultipartFile file =
                new MockMultipartFile(
                        "file",
                        "medicines.csv",
                        "text/csv",
                        csv.getBytes(StandardCharsets.UTF_8)
                );

        when(medicineRepository.findByName(anyString()))
                .thenReturn(Optional.empty());

        doNothing()
                .when(medicineProducer)
                .sendMedicine(any(MedicineEvent.class));

        ResponseEntity<ResponseStructure<String>> response =
                medicineService.saveMedicinesFromCsv(file);

        verify(medicineProducer, times(1))
                .sendMedicine(any(MedicineEvent.class));

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody().getData())
                            .contains("1 medicine(s) sent");
                });
    }

    // =====================================================
    // CSV Upload - Duplicates
    // =====================================================

    @Test
    void saveMedicinesFromCsv_shouldSkipDuplicates() {

        String csv =
                "name,price,discontinued,manufacturer,type,pack,comp1,comp2\n" +
                        "Paracetamol,50,false,ABC,Tablet,10,Para,Ace";

        MultipartFile file =
                new MockMultipartFile(
                        "file",
                        "medicines.csv",
                        "text/csv",
                        csv.getBytes(StandardCharsets.UTF_8)
                );

        when(medicineRepository.findByName("Paracetamol"))
                .thenReturn(Optional.of(medicine));

        ResponseEntity<ResponseStructure<String>> response =
                medicineService.saveMedicinesFromCsv(file);

        verify(medicineProducer, never())
                .sendMedicine(any());

        assertThat(response)
                .isNotNull()
                .satisfies(r ->
                        assertThat(r.getBody().getData())
                                .contains("duplicate")
                );
    }

    // =====================================================
    // CSV Upload - Malformed Rows
    // =====================================================

    @Test
    void saveMedicinesFromCsv_shouldSkipMalformedRows() {

        String csv =
                "name,price\n" +
                        "InvalidRow";

        MultipartFile file =
                new MockMultipartFile(
                        "file",
                        "medicines.csv",
                        "text/csv",
                        csv.getBytes(StandardCharsets.UTF_8)
                );

        ResponseEntity<ResponseStructure<String>> response =
                medicineService.saveMedicinesFromCsv(file);

        assertThat(response)
                .isNotNull()
                .satisfies(r ->
                        assertThat(r.getBody().getData())
                                .contains("malformed")
                );
    }
}
