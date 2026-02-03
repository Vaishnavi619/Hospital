package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import com.example.demo.dto.SlotDTO;
import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.DoctorAvailability;
import com.example.demo.exception.DoctorNotFoundException;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorAvailabilityRepository;
import com.example.demo.repository.DoctorRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DoctorAvailabilityServiceImplTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private DoctorAvailabilityRepository availabilityRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private DoctorAvailabilityServiceImpl service;

    private Doctor doctor;
    private DoctorAvailability availability;

    @BeforeEach
    void setUp() {

        doctor = new Doctor();
        doctor.setDoctorId(1);
        doctor.setDoctorName("Dr Smith");

        availability = new DoctorAvailability();
        availability.setDoctor(doctor);
        availability.setDayOfWeek(DayOfWeek.MONDAY);
        availability.setStartTime(LocalTime.of(9, 0));
        availability.setEndTime(LocalTime.of(11, 0));
    }

    // --------------------------------------------------
    // addAvailability
    // --------------------------------------------------

    @Test
    void addAvailability_shouldSaveSuccessfully() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(availabilityRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        DoctorAvailability result =
                service.addAvailability(1, availability);

        assertThat(result)
                .isNotNull()
                .satisfies(a ->
                        assertThat(a.getDoctor()).isEqualTo(doctor));
    }

    @Test
    void addAvailability_shouldFail_whenDoctorNotFound() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.empty());

        Throwable thrown =
                catchThrowable(() -> service.addAvailability(1, availability));

        assertThat(thrown)
                .isInstanceOf(DoctorNotFoundException.class);
    }

    // --------------------------------------------------
    // getAvailabilityByDoctor
    // --------------------------------------------------

    @Test
    void getAvailabilityByDoctor_shouldReturnList() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(availabilityRepository.findByDoctor(doctor))
                .thenReturn(List.of(availability));

        List<DoctorAvailability> result =
                service.getAvailabilityByDoctor(1);

        assertThat(result)
                .isNotNull()
                .hasSize(1)
                .containsExactly(availability);
    }

    // --------------------------------------------------
    // updateAvailability
    // --------------------------------------------------

    @Test
    void updateAvailability_shouldUpdateSuccessfully() {

        DoctorAvailability updated = new DoctorAvailability();
        updated.setDayOfWeek(DayOfWeek.TUESDAY);
        updated.setStartTime(LocalTime.of(10, 0));
        updated.setEndTime(LocalTime.of(12, 0));

        when(availabilityRepository.findById(10))
                .thenReturn(Optional.of(availability));

        when(availabilityRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        DoctorAvailability result =
                service.updateAvailability(10, updated);

        assertThat(result)
                .isNotNull()
                .satisfies(a -> {
                    assertThat(a.getDayOfWeek()).isEqualTo(DayOfWeek.TUESDAY);
                    assertThat(a.getStartTime()).isEqualTo(LocalTime.of(10, 0));
                    assertThat(a.getEndTime()).isEqualTo(LocalTime.of(12, 0));
                });
    }

    @Test
    void updateAvailability_shouldFail_whenNotFound() {

        when(availabilityRepository.findById(10))
                .thenReturn(Optional.empty());

        Throwable thrown =
                catchThrowable(() -> service.updateAvailability(10, availability));

        assertThat(thrown)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Availability not found");
    }

    // --------------------------------------------------
    // deleteAvailability
    // --------------------------------------------------

    @Test
    void deleteAvailability_shouldDeleteSuccessfully() {

        when(availabilityRepository.existsById(10))
                .thenReturn(true);

        service.deleteAvailability(10);

        verify(availabilityRepository)
                .deleteById(10);
    }

    @Test
    void deleteAvailability_shouldFail_whenNotFound() {

        when(availabilityRepository.existsById(10))
                .thenReturn(false);

        Throwable thrown =
                catchThrowable(() -> service.deleteAvailability(10));

        assertThat(thrown)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Availability not found");
    }

    // --------------------------------------------------
    // getAvailableSlots
    // --------------------------------------------------

    @Test
    void getAvailableSlots_shouldReturnFreeSlots() {

        LocalDate date = LocalDate.now().plusDays(1);

        Appointment appointment = new Appointment();
        appointment.setStartTime(LocalTime.of(9, 0));
        appointment.setEndTime(LocalTime.of(9, 30));

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(availabilityRepository
                .findByDoctorAndDayOfWeek(eq(doctor), any()))
                .thenReturn(List.of(availability));

        when(appointmentRepository
                .findByDoctorDoctorIdAndAppointmentDateAndStatusIn(
                        eq(1), eq(date), any()))
                .thenReturn(List.of(appointment));

        List<SlotDTO> slots =
                service.getAvailableSlots(1, date);

        assertThat(slots)
                .isNotNull()
                .isNotEmpty();
    }

    @Test
    void getAvailableSlots_shouldFail_whenDoctorNotFound() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.empty());

        Throwable thrown =
                catchThrowable(() -> service.getAvailableSlots(1, LocalDate.now()));

        assertThat(thrown)
                .isInstanceOf(DoctorNotFoundException.class);
    }

    // --------------------------------------------------
    // overlap handling
    // --------------------------------------------------

    @Test
    void getAvailableSlots_shouldExcludeOverlappingSlots() {

        LocalDate date = LocalDate.now().plusDays(1);

        Appointment appointment = new Appointment();
        appointment.setAppointmentTime(LocalTime.of(10, 0));

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(availabilityRepository
                .findByDoctorAndDayOfWeek(eq(doctor), any()))
                .thenReturn(List.of(availability));

        when(appointmentRepository
                .findByDoctorDoctorIdAndAppointmentDateAndStatusIn(
                        eq(1), eq(date), any()))
                .thenReturn(List.of(appointment));

        List<SlotDTO> slots =
                service.getAvailableSlots(1, date);

        assertThat(slots)
                .isNotNull()
                .isNotEmpty()
                .allMatch(slot ->
                        !slot.getStartTime().equals(LocalTime.of(10, 0)));
    }
}
