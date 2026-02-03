package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import com.example.demo.ennums.AppointmentStatus;
import com.example.demo.ennums.Role;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.Patient;
import com.example.demo.entity.User;
import com.example.demo.exception.*;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.UserRepository;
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
class ApppointmentServiceImplTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ApppointmentServiceImpl service;

    private Doctor doctor;
    private Patient patient;
    private Appointment appointment;
    private User user;

    @BeforeEach
    void setUp() {

        doctor = new Doctor();
        doctor.setDoctorId(1);
        doctor.setDoctorName("Dr Smith");

        user = new User();
        user.setUserId(10);
        user.setRole(Role.PATIENT);

        patient = new Patient();
        patient.setPatientId(1);
        patient.setUser(user);

        appointment = new Appointment();
        appointment.setAppointmentId(100);
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentDate(LocalDate.of(2026, 1, 25));
        appointment.setStartTime(LocalTime.of(9, 0));
        appointment.setEndTime(LocalTime.of(9, 30));
        appointment.setStatus(AppointmentStatus.BOOKED);
    }

    // ------------------------------------------------
    // saveAppointment
    // ------------------------------------------------

    @Test
    void saveAppointment_shouldSaveSuccessfully() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        when(appointmentRepository
                .existsOverlappingAppointment(
                        anyInt(), any(), any(), any()))
                .thenReturn(false);

        when(appointmentRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<Appointment>> response =
                service.saveAppointment(appointment);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData().getStatus())
                .isEqualTo(AppointmentStatus.APPROVED);
    }

    @Test
    void saveAppointment_shouldFail_whenDoctorIdMissing() {

        appointment.setDoctor(null);

        Throwable thrown = catchThrowable(() ->
                service.saveAppointment(appointment));

        assertThat(thrown)
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void saveAppointment_shouldFail_whenOverlappingExists() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        when(appointmentRepository
                .existsOverlappingAppointment(
                        anyInt(), any(), any(), any()))
                .thenReturn(true);

        Throwable thrown = catchThrowable(() ->
                service.saveAppointment(appointment));

        assertThat(thrown)
                .isInstanceOf(IllegalStateException.class);
    }

    // ------------------------------------------------
    // getAppointmentById
    // ------------------------------------------------

    @Test
    void getAppointmentById_shouldReturnAppointment() {

        when(appointmentRepository.findById(100))
                .thenReturn(Optional.of(appointment));

        ResponseEntity<ResponseStructure<Appointment>> response =
                service.getAppointmentById(100);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getData().getAppointmentId())
                .isEqualTo(100);
    }

    @Test
    void getAppointmentById_shouldFail_whenNotFound() {

        when(appointmentRepository.findById(99))
                .thenReturn(Optional.empty());

        Throwable thrown = catchThrowable(() ->
                service.getAppointmentById(99));

        assertThat(thrown)
                .isInstanceOf(NoDataFoundInDatabaseException.class);
    }

    // ------------------------------------------------
    // getAllAppointments
    // ------------------------------------------------

    @Test
    void getAllAppointments_shouldReturnList() {

        when(appointmentRepository.findAllAppointmentsWithDetails())
                .thenReturn(List.of(appointment));

        ResponseEntity<ResponseStructure<List<Appointment>>> response =
                service.getAllAppointments();

        assertThat(response.getBody().getData())
                .hasSize(1);
    }

    @Test
    void getAllAppointments_shouldFail_whenEmpty() {

        when(appointmentRepository.findAllAppointmentsWithDetails())
                .thenReturn(List.of());

        Throwable thrown = catchThrowable(() ->
                service.getAllAppointments());

        assertThat(thrown)
                .isInstanceOf(NoDataFoundInDatabaseException.class);
    }

    // ------------------------------------------------
    // deleteAppointmentById
    // ------------------------------------------------

    @Test
    void deleteAppointment_shouldDeleteSuccessfully() {

        when(appointmentRepository.findById(100))
                .thenReturn(Optional.of(appointment));

        ResponseEntity<ResponseStructure<Appointment>> response =
                service.deleteAppointmentById(100);

        verify(appointmentRepository).delete(appointment);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    // ------------------------------------------------
    // updateAppointment
    // ------------------------------------------------

    @Test
    void updateAppointment_shouldUpdateSuccessfully() {

        Appointment updated = new Appointment();
        updated.setReason("Updated reason");

        when(appointmentRepository.findById(100))
                .thenReturn(Optional.of(appointment));

        when(appointmentRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<Appointment>> response =
                service.updateAppointment(100, updated);

        assertThat(response.getBody().getData().getReason())
                .isEqualTo("Updated reason");
    }

    // ------------------------------------------------
    // updateAppointmentStatus
    // ------------------------------------------------

    @Test
    void updateAppointmentStatus_shouldUpdate() {

        when(appointmentRepository.findById(100))
                .thenReturn(Optional.of(appointment));

        when(appointmentRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<Appointment>> response =
                service.updateAppointmentStatus(
                        100, AppointmentStatus.APPROVED);

        assertThat(response.getBody().getData().getStatus())
                .isEqualTo(AppointmentStatus.APPROVED);
    }

    // ------------------------------------------------
    // cancelAppointment
    // ------------------------------------------------

    @Test
    void cancelAppointment_shouldAllowPatientOwner() {

        appointment.setStatus(AppointmentStatus.BOOKED);

        when(appointmentRepository.findById(100))
                .thenReturn(Optional.of(appointment));

        when(userRepository.findById(10))
                .thenReturn(Optional.of(user));

        when(appointmentRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        Appointment cancelled =
                service.cancelAppointment(100, 10);

        assertThat(cancelled.getStatus())
                .isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    void cancelAppointment_shouldAllowAdmin() {

        user.setRole(Role.ADMIN);

        when(appointmentRepository.findById(100))
                .thenReturn(Optional.of(appointment));

        when(userRepository.findById(10))
                .thenReturn(Optional.of(user));

        when(appointmentRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        Appointment cancelled =
                service.cancelAppointment(100, 10);

        assertThat(cancelled.getStatus())
                .isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    void cancelAppointment_shouldFail_whenUnauthorized() {

        user.setRole(Role.DOCTOR);

        when(appointmentRepository.findById(100))
                .thenReturn(Optional.of(appointment));

        when(userRepository.findById(10))
                .thenReturn(Optional.of(user));

        Throwable thrown = catchThrowable(() ->
                service.cancelAppointment(100, 10));

        assertThat(thrown)
                .isInstanceOf(UnauthorizedActionException.class);
    }

    @Test
    void cancelAppointment_shouldFail_whenAlreadyCancelled() {

        appointment.setStatus(AppointmentStatus.CANCELLED);

        when(appointmentRepository.findById(100))
                .thenReturn(Optional.of(appointment));

        when(userRepository.findById(10))
                .thenReturn(Optional.of(user));

        Throwable thrown = catchThrowable(() ->
                service.cancelAppointment(100, 10));

        assertThat(thrown)
                .isInstanceOf(AppointmentAlreadyCancelledException.class);
    }
}
