package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.example.demo.dto.PatientDto;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Patient;
import com.example.demo.entity.PatientIndex;
import com.example.demo.entity.User;
import com.example.demo.exception.NoDataFoundInDatabaseException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.PatientSearchRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.utility.CSVHelper;
import com.example.demo.utility.ResponseStructure;
import com.example.demo.utility.UserPatientLinker;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserPatientLinker userPatientLinker;

    @Mock
    private PatientSearchRepository patientSearchRepository;

    @Mock
    private KafkaTemplate<String, PatientDto> kafkaTemplate;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private PatientServiceImpl patientService;

    private Patient patient;
    private User user;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setUserId(1);
        user.setUsername("vaishnavi");

        patient = new Patient();
        patient.setPatientId(1);
        patient.setFullName("Vaishnavi");
        patient.setAge(22);
        patient.setGender("Female");
        patient.setPhone(9876543210L);
        patient.setAddress("Bangalore");
        patient.setRegisteredDate(LocalDate.now());
        patient.setEmail("vai@gmail.com");
        patient.setUser(user);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // =====================================================
    // savePatient
    // =====================================================

    @Test
    void savePatient_shouldSaveSuccessfully() {

        PatientDto dto = new PatientDto();
        dto.setFullName("Vaishnavi");
        dto.setAge(22);
        dto.setGender("Female");
        dto.setPhone(9876543210L);
        dto.setAddress("Bangalore");
        dto.setRegisteredDate(LocalDate.now());
        dto.setEmail("vai@gmail.com");

        when(userPatientLinker.generateAndLinkUserForPatient(any(), any()))
                .thenReturn(user);

        when(patientRepository.save(any()))
                .thenReturn(patient);

        ResponseEntity<ResponseStructure<Patient>> response =
                patientService.savePatient(dto);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode())
                            .isEqualTo(HttpStatus.CREATED);

                    assertThat(r.getBody())
                            .isNotNull()
                            .satisfies(body -> {

                                assertThat(body.getData())
                                        .isEqualTo(patient);

                                assertThat(body.getMessage())
                                        .contains("Patient registered");
                            });
                });

        verify(patientSearchRepository)
                .save(any(PatientIndex.class));
    }

    // =====================================================
    // getAllPatients
    // =====================================================

    @Test
    void getAllPatients_shouldReturnList() {

        when(patientRepository.findAll())
                .thenReturn(List.of(patient));

        ResponseEntity<ResponseStructure<List<Patient>>> response =
                patientService.getAllPatients();

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode())
                            .isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody().getData())
                            .isNotEmpty()
                            .contains(patient);
                });
    }

    @Test
    void getAllPatients_shouldThrow_whenEmpty() {

        when(patientRepository.findAll())
                .thenReturn(List.of());

        Throwable thrown =
                catchThrowable(() -> patientService.getAllPatients());

        assertThat(thrown)
                .isInstanceOf(NoDataFoundInDatabaseException.class)
                .hasMessage("No data Found");
    }

    // =====================================================
    // getPatientById
    // =====================================================

    @Test
    void getPatientById_shouldReturnPatient() {

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        ResponseEntity<ResponseStructure<Patient>> response =
                patientService.getPatientById(1);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode())
                            .isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody().getData())
                            .isEqualTo(patient);
                });
    }

    @Test
    void getPatientById_shouldThrow_whenNotFound() {

        when(patientRepository.findById(99))
                .thenReturn(Optional.empty());

        Throwable thrown =
                catchThrowable(() -> patientService.getPatientById(99));

        assertThat(thrown)
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("Patient Not Found");
    }

    // =====================================================
    // deletePatientById
    // =====================================================

    @Test
    void deletePatientById_shouldDeleteSuccessfully() {

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        ResponseEntity<ResponseStructure<Patient>> response =
                patientService.deletePatientById(1);

        verify(patientRepository)
                .delete(patient);

        assertThat(response)
                .isNotNull()
                .satisfies(r ->
                        assertThat(r.getBody().getData())
                                .isEqualTo(patient)
                );
    }

    // =====================================================
    // updatePatient
    // =====================================================

    @Test
    void updatePatient_shouldUpdateSuccessfully() {

        Patient updated = new Patient();
        updated.setFullName("NewName");
        updated.setAge(25);
        updated.setGender("Female");
        updated.setPhone(9999999999L);
        updated.setAddress("Delhi");

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        when(patientRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<Patient>> response =
                patientService.updatePatient(1, updated);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    Patient result = r.getBody().getData();

                    assertThat(result.getFullName())
                            .isEqualTo("NewName");

                    assertThat(result.getPhone())
                            .isEqualTo(9999999999L);
                });
    }

    // =====================================================
    // getLoggedInPatient
    // =====================================================

    @Test
    void getLoggedInPatient_shouldReturnPatient() {

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        "vaishnavi",
                        null
                );

        SecurityContextHolder.getContext()
                .setAuthentication(auth);

        when(userRepository.findByUsername("vaishnavi"))
                .thenReturn(Optional.of(user));

        when(patientRepository.findByUser(user))
                .thenReturn(Optional.of(patient));

        ResponseEntity<ResponseStructure<Patient>> response =
                patientService.getLoggedInPatient();

        assertThat(response)
                .isNotNull()
                .satisfies(r ->
                        assertThat(r.getBody().getData())
                                .isEqualTo(patient)
                );
    }

    // =====================================================
    // getLoggedInPatientAppointments
    // =====================================================

    @Test
    void getLoggedInPatientAppointments_shouldReturnList() {

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        "vaishnavi",
                        null
                );

        SecurityContextHolder.getContext()
                .setAuthentication(auth);

        when(userRepository.findByUsername("vaishnavi"))
                .thenReturn(Optional.of(user));

        when(patientRepository.findByUser(user))
                .thenReturn(Optional.of(patient));

        Appointment appointment = new Appointment();

        when(appointmentRepository.findByPatient(patient))
                .thenReturn(List.of(appointment));

        ResponseEntity<ResponseStructure<List<Appointment>>> response =
                patientService.getLoggedInPatientAppointments();

        assertThat(response)
                .isNotNull()
                .satisfies(r ->

                        assertThat(r.getBody().getData())
                                .isNotEmpty()
                                .hasSize(1)
                );
    }

    // =====================================================
    // saveBulkPatients
    // =====================================================

    @Test
    void saveBulkPatients_shouldSendKafkaMessages() {

        String csv =
                "fullName,age,gender,phone,address,registeredDate\n" +
                        "Test User,22,Male,9999999999,Bangalore,2025-01-01";

        MultipartFile file = new MockMultipartFile(
                "file",
                "patients.csv",
                "text/csv",
                csv.getBytes()
        );

        // ✅ Renamed to avoid shadowing
        Patient csvPatient = new Patient();

        csvPatient.setFullName("Test User");
        csvPatient.setAge(22);
        csvPatient.setGender("Male");
        csvPatient.setPhone(9999999999L);
        csvPatient.setAddress("Bangalore");
        csvPatient.setRegisteredDate(LocalDate.of(2025, 1, 1));
        csvPatient.setEmail("test@gmail.com");

        try (MockedStatic<CSVHelper> mockedCsv =
                     mockStatic(CSVHelper.class)) {

            mockedCsv.when(() -> CSVHelper.parseCSV(file))
                    .thenReturn(List.of(csvPatient));

            when(patientRepository.findByPhone(anyLong()))
                    .thenReturn(Optional.empty());

            ResponseEntity<ResponseStructure<String>> response =
                    patientService.saveBulkPatients(file);

            verify(kafkaTemplate, times(1))
                    .send(anyString(), any(PatientDto.class));

            assertThat(response)
                    .isNotNull()
                    .satisfies(r -> {

                        assertThat(r.getStatusCode())
                                .isEqualTo(HttpStatus.OK);

                        assertThat(r.getBody())
                                .isNotNull()
                                .satisfies(body ->

                                        assertThat(body.getData())
                                                .contains("patient(s) sent")
                                );
                    });
        }
    }


}
