package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.example.demo.dto.MedicineLineDto;
import com.example.demo.dto.PrescriptionDto;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.service.DoctorService;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class PrescriptionServiceImplTest {

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DoctorService doctorService;

    @Mock
    private PatientService patientService;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PrescriptionServiceImpl prescriptionService;

    private Patient patient;
    private Doctor doctor;
    private User user;
    private Appointment appointment;
    private Prescription prescription;

    @BeforeEach
    void setUp() {

        // ================= USER =================
        user = new User();
        user.setUsername("doctor1");

        // ================= DOCTOR =================
        doctor = new Doctor();
        doctor.setDoctorId(1);
        doctor.setUser(user);

        // ================= PATIENT =================
        patient = new Patient();
        patient.setPatientId(1);

        // ================= APPOINTMENT =================
        appointment = new Appointment();
        appointment.setAppointmentId(1);
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);

        // ================= PRESCRIPTION =================
        prescription = new Prescription();
        prescription.setDiagnosis("Fever");
        prescription.setDate(LocalDate.now());
        prescription.setDoctor(doctor);
        prescription.setPatient(patient);

        // ================= SECURITY CONTEXT =================
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        "doctor1", "password");

        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    // ==================================================
    // savePrescription
    // ==================================================

    @Test
    void savePrescription_shouldSaveSuccessfully()  {

        // Arrange
        MedicineLineDto med = new MedicineLineDto();
        med.setMedicineId(1);

        PrescriptionDto dto = new PrescriptionDto();
        dto.setDiagnosis("Cold");
        dto.setDate(LocalDate.now());
        dto.setMedicines(List.of(med));

        Medicine medicine = new Medicine();
        medicine.setMedicineId(1);
        medicine.setName("Paracetamol");
        medicine.setPrice(50);

        when(appointmentRepository.findById(1))
                .thenReturn(Optional.of(appointment));

        when(userRepository.findByUsername("doctor1"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUser(user))
                .thenReturn(Optional.of(doctor));

        when(medicineRepository.findById(1))
                .thenReturn(Optional.of(medicine));

        when(prescriptionRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        ResponseEntity<ResponseStructure<Prescription>> response =
                prescriptionService.savePrescription(1, dto);

        // Assert (Sonar safe chain)
        assertThat(response)
                .isNotNull()
                .satisfies(r -> {
                    assertThat(r.getStatusCode())
                            .isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody().getData().getDiagnosis())
                            .isEqualTo("Cold");
                });
    }

    // ==================================================
    // getAllPrescriptions
    // ==================================================

    @Test
    void getAllPrescriptions_shouldReturnList() {

        when(prescriptionRepository.findAll())
                .thenReturn(List.of(prescription));

        ResponseEntity<ResponseStructure<List<Prescription>>> response =
                prescriptionService.getAllPrescriptions();

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {
                    assertThat(r.getStatusCode())
                            .isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody().getData())
                            .hasSize(1);
                });
    }

    // ==================================================
    // getPrescriptionById
    // ==================================================

    @Test
    void getPrescriptionById_shouldReturnPrescription() {

        when(prescriptionRepository.findById(1))
                .thenReturn(Optional.of(prescription));

        ResponseEntity<ResponseStructure<Prescription>> response =
                prescriptionService.getPrescriptionById(1);

        assertThat(response)
                .isNotNull()
                .satisfies(r ->
                        assertThat(r.getBody().getData())
                                .isEqualTo(prescription)
                );
    }

    // ==================================================
    // deletePrescription
    // ==================================================

    @Test
    void deletePrescription_shouldDeleteSuccessfully() {

        when(prescriptionRepository.findById(1))
                .thenReturn(Optional.of(prescription));

        ResponseEntity<ResponseStructure<Prescription>> response =
                prescriptionService.deletePrescription(1);

        verify(prescriptionRepository)
                .delete(prescription);

        assertThat(response)
                .isNotNull()
                .satisfies(r ->
                        assertThat(r.getStatusCode())
                                .isEqualTo(HttpStatus.OK)
                );
    }

    // ==================================================
    // updatePrescription
    // ==================================================

    @Test
    void updatePrescription_shouldUpdateSuccessfully() {

        Prescription updated = new Prescription();
        updated.setDiagnosis("Updated");

        when(prescriptionRepository.findById(1))
                .thenReturn(Optional.of(prescription));

        when(prescriptionRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<Prescription>> response =
                prescriptionService.updatePrescription(1, updated);

        assertThat(response)
                .isNotNull()
                .satisfies(r ->
                        assertThat(r.getBody().getData().getDiagnosis())
                                .isEqualTo("Updated")
                );
    }

    // ==================================================
    // getPrescriptionsForLoggedInDoctor
    // ==================================================

    @Test
    void getPrescriptionsForLoggedInDoctor_shouldReturnList() {

        when(doctorService.getLoggedInDoctor())
                .thenReturn(doctor);

        when(prescriptionRepository
                .findByAppointmentDoctor(doctor))
                .thenReturn(List.of(prescription));

        ResponseEntity<ResponseStructure<List<Prescription>>> response =
                prescriptionService.getPrescriptionsForLoggedInDoctor();

        assertThat(response)
                .isNotNull()
                .satisfies(r ->
                        assertThat(r.getBody().getData())
                                .hasSize(1)
                );
    }

    // ==================================================
    // getPrescriptionsForLoggedInPatient
    // ==================================================

    @Test
    void getPrescriptionsForLoggedInPatient_shouldReturnList() {

        ResponseStructure<Patient> structure =
                new ResponseStructure<>();

        structure.setData(patient);

        ResponseEntity<ResponseStructure<Patient>> patientResponse =
                new ResponseEntity<>(structure, HttpStatus.OK);

        when(patientService.getLoggedInPatient())
                .thenReturn(patientResponse);

        when(prescriptionRepository
                .findByAppointmentPatient(patient))
                .thenReturn(List.of(prescription));

        ResponseEntity<ResponseStructure<List<Prescription>>> response =
                prescriptionService.getPrescriptionsForLoggedInPatient();

        assertThat(response)
                .isNotNull()
                .satisfies(r ->
                        assertThat(r.getBody().getData())
                                .hasSize(1)
                );
    }

    // ==================================================
    // getPrescriptionsByPatient
    // ==================================================

    @Test
    void getPrescriptionsByPatient_shouldReturnList() {

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        when(prescriptionRepository.findByPatient(patient))
                .thenReturn(List.of(prescription));

        ResponseEntity<ResponseStructure<List<Prescription>>> response =
                prescriptionService.getPrescriptionsByPatient(1);

        assertThat(response)
                .isNotNull()
                .satisfies(r ->
                        assertThat(r.getBody().getData())
                                .hasSize(1)
                );
    }
}
