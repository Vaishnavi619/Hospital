package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import com.example.demo.dto.AppointmentBookingDto;
import com.example.demo.dto.AvailableSlotDto;
import com.example.demo.dto.SomeDoctorSummaryDto;
import com.example.demo.ennums.AppointmentStatus;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.DoctorAvailability;
import com.example.demo.entity.Patient;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorAvailabilityRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.PatientRepository;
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
class AppointmentBookingServiceImplTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private DoctorAvailabilityRepository availabilityRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private AppointmentBookingServiceImpl service;

    private Doctor doctor;
    private Patient patient;

    @BeforeEach
    void setUp() {
        doctor = new Doctor();
        doctor.setDoctorId(1);
        doctor.setDoctorName("Dr Smith");
        doctor.setSpecialization("Cardiology");

        patient = new Patient();
        patient.setPatientId(1);
        patient.setFullName("John");
    }

    // --------------------------------------------------
    // getAvailableSlots
    // --------------------------------------------------

    @Test
    void getAvailableSlots_shouldReturnSlots_whenDoctorAndAvailabilityExist() {

        LocalDate date = LocalDate.of(2026, 1, 23);
        DayOfWeek day = date.getDayOfWeek();

        DoctorAvailability availability =
                new DoctorAvailability(doctor, day,
                        LocalTime.of(9, 0),
                        LocalTime.of(10, 0));

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(availabilityRepository
                .findByDoctorDoctorIdAndDayOfWeek(1, day))
                .thenReturn(List.of(availability));

        when(appointmentRepository
                .findByDoctorDoctorIdAndAppointmentDate(1, date))
                .thenReturn(List.of());

        ResponseEntity<ResponseStructure<List<AvailableSlotDto>>> response =
                service.getAvailableSlots(1, date);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isNotEmpty();
    }

    @Test
    void getAvailableSlots_shouldThrowException_whenDoctorNotFound() {

        when(doctorRepository.findById(99))
                .thenReturn(Optional.empty());

        LocalDate date = LocalDate.now(); // moved outside

        Throwable thrown = catchThrowable(() ->
                service.getAvailableSlots(99, date));

        assertThat(thrown)
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Doctor not found");
    }


    // --------------------------------------------------
    // getDoctorsWithSlots
    // --------------------------------------------------

    @Test
    void getDoctorsWithSlots_shouldReturnDoctorSummaries() {

        DoctorAvailability availability =
                new DoctorAvailability(
                        doctor,
                        LocalDate.now().getDayOfWeek(),
                        LocalTime.of(9, 0),
                        LocalTime.of(10, 0));

        when(doctorRepository.findAll())
                .thenReturn(List.of(doctor));

        when(availabilityRepository
                .findByDoctorDoctorId(doctor.getDoctorId()))
                .thenReturn(List.of(availability));

        ResponseEntity<ResponseStructure<List<SomeDoctorSummaryDto>>> response =
                service.getDoctorsWithSlots();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).hasSize(1);
        assertThat(response.getBody().getData().get(0).getDoctorName())
                .isEqualTo("Dr Smith");
    }

    // --------------------------------------------------
    // bookAppointment
    // --------------------------------------------------

    @Test
    void bookAppointment_shouldBookSuccessfully_whenSlotIsAvailable() {

        AppointmentBookingDto dto = new AppointmentBookingDto();
        dto.setPatientId(1);
        dto.setDoctorId(1);
        dto.setAppointmentDate("2026-01-23");
        dto.setAppointmentTime("09:00");
        dto.setReason("Checkup");

        DoctorAvailability availability =
                new DoctorAvailability(
                        doctor,
                        LocalDate.parse(dto.getAppointmentDate()).getDayOfWeek(),
                        LocalTime.of(9, 0),
                        LocalTime.of(12, 0));

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(availabilityRepository
                .findByDoctorDoctorIdAndDayOfWeek(eq(1), any()))
                .thenReturn(List.of(availability));

        when(appointmentRepository
                .existsByDoctorDoctorIdAndAppointmentDateAndAppointmentTime(
                        anyInt(), any(), any()))
                .thenReturn(false);

        when(appointmentRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<Appointment>> response =
                service.bookAppointment(dto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData().getStatus())
                .isEqualTo(AppointmentStatus.APPROVED);
    }

    @Test
    void bookAppointment_shouldThrowException_whenPatientNotFound() {

        AppointmentBookingDto dto = new AppointmentBookingDto();
        dto.setPatientId(99);

        when(patientRepository.findById(99))
                .thenReturn(Optional.empty());

        Throwable thrown = catchThrowable(() -> service.bookAppointment(dto));

        assertThat(thrown)
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("Patient not found");
    }

    @Test
    void bookAppointment_shouldThrowException_whenSlotAlreadyBooked() {

        AppointmentBookingDto dto = new AppointmentBookingDto();
        dto.setPatientId(1);
        dto.setDoctorId(1);
        dto.setAppointmentDate("2026-01-23");
        dto.setAppointmentTime("09:00");

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(availabilityRepository
                .findByDoctorDoctorIdAndDayOfWeek(eq(1), any()))
                .thenReturn(List.of(
                        new DoctorAvailability(
                                doctor,
                                LocalDate.parse(dto.getAppointmentDate()).getDayOfWeek(),
                                LocalTime.of(9, 0),
                                LocalTime.of(12, 0))
                ));

        when(appointmentRepository
                .existsByDoctorDoctorIdAndAppointmentDateAndAppointmentTime(
                        anyInt(), any(), any()))
                .thenReturn(true);

        Throwable thrown = catchThrowable(() -> service.bookAppointment(dto));

        assertThat(thrown)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Slot already booked");
    }

}
