package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import com.example.demo.dto.DoctorDto;
import com.example.demo.dto.DoctorRegistrationResponse;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.User;
import com.example.demo.exception.DoctorDeletionException;
import com.example.demo.exception.NoDataFoundInDatabaseException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.utility.ResponseStructure;
import com.example.demo.utility.UserDoctorLinker;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@ExtendWith(MockitoExtension.class)
class DoctorServiceImplTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserDoctorLinker userDoctorLinker;

    @InjectMocks
    private DoctorServiceImpl service;

    private Doctor doctor;
    private User user;

    @BeforeEach
    void setUp() {

        doctor = new Doctor();
        doctor.setDoctorId(1);
        doctor.setDoctorName("Dr Smith");
        doctor.setEmail("dr@test.com");

        user = new User();
        user.setUserId(10);
        user.setUsername("drsmith");
        user.setEmail("dr@test.com");
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // --------------------------------------------------
    // saveDoctor
    // --------------------------------------------------

    @Test
    void saveDoctor_shouldRegisterDoctorSuccessfully() {

        DoctorDto dto = new DoctorDto();
        dto.setDoctorName("Dr Smith");
        dto.setEmail("dr@test.com");

        when(userDoctorLinker.generateAndLinkUserForDoctor(any(), any()))
                .thenReturn(user);

        when(doctorRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<ResponseStructure<DoctorRegistrationResponse>> response =
                service.saveDoctor(dto);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody())
                            .isNotNull()
                            .satisfies(body -> {

                                assertThat(body.getData()).isNotNull();
                                assertThat(body.getData().getDoctor()).isNotNull();
                                assertThat(body.getData().getUsername()).isEqualTo(user.getUsername());
                            });
                });
    }

    // --------------------------------------------------
    // getAllDoctors
    // --------------------------------------------------

    @Test
    void getAllDoctors_shouldReturnList() {

        when(doctorRepository.findAll())
                .thenReturn(List.of(doctor));

        ResponseEntity<ResponseStructure<List<Doctor>>> response =
                service.getAllDoctors();

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody())
                            .isNotNull()
                            .satisfies(body -> {

                                assertThat(body.getData())
                                        .isNotEmpty()
                                        .containsExactly(doctor);
                            });
                });
    }

    @Test
    void getAllDoctors_shouldFail_whenEmpty() {

        when(doctorRepository.findAll())
                .thenReturn(List.of());

        Throwable thrown =
                catchThrowable(() -> service.getAllDoctors());

        assertThat(thrown)
                .isInstanceOf(NoDataFoundInDatabaseException.class)
                .hasMessage("No data Found");
    }

    // --------------------------------------------------
    // getDoctorById
    // --------------------------------------------------

    @Test
    void getDoctorById_shouldReturnDoctor() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        ResponseEntity<ResponseStructure<Doctor>> response =
                service.getDoctorById(1);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody())
                            .isNotNull()
                            .satisfies(body ->
                                    assertThat(body.getData()).isEqualTo(doctor));
                });
    }

    @Test
    void getDoctorById_shouldFail_whenNotFound() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.empty());

        Throwable thrown =
                catchThrowable(() -> service.getDoctorById(1));

        assertThat(thrown)
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("Doctor Not Found");
    }

    // --------------------------------------------------
    // deleteDoctorById
    // --------------------------------------------------

    @Test
    void deleteDoctorById_shouldDeleteSuccessfully() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(appointmentRepository.existsByDoctorDoctorId(1))
                .thenReturn(false);

        ResponseEntity<ResponseStructure<Doctor>> response =
                service.deleteDoctorById(1);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody())
                            .isNotNull()
                            .satisfies(body ->
                                    assertThat(body.getData()).isEqualTo(doctor));
                });

        verify(doctorRepository).delete(doctor);
    }

    @Test
    void deleteDoctorById_shouldFail_whenHasAppointments() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(appointmentRepository.existsByDoctorDoctorId(1))
                .thenReturn(true);

        Throwable thrown =
                catchThrowable(() -> service.deleteDoctorById(1));

        assertThat(thrown)
                .isInstanceOf(DoctorDeletionException.class);
    }

    // --------------------------------------------------
    // updateDoctor
    // --------------------------------------------------

    @Test
    void updateDoctor_shouldUpdateSuccessfully() {

        when(doctorRepository.findById(1))
                .thenReturn(Optional.of(doctor));

        when(doctorRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        Doctor updated = new Doctor();
        updated.setDoctorName("Updated");

        ResponseEntity<ResponseStructure<Doctor>> response =
                service.updateDoctor(1, updated);

        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody())
                            .isNotNull()
                            .satisfies(body ->
                                    assertThat(body.getData().getDoctorName())
                                            .isEqualTo("Updated"));
                });
    }

    // --------------------------------------------------
    // getLoggedInDoctor
    // --------------------------------------------------

    @Test
    void getLoggedInDoctor_shouldReturnDoctor() {

        Authentication auth = mock(Authentication.class);
        SecurityContext context = mock(SecurityContext.class);

        when(auth.getName()).thenReturn("drsmith");
        when(context.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(context);

        when(userRepository.findByUsername("drsmith"))
                .thenReturn(Optional.of(user));

        when(doctorRepository.findByUser(user))
                .thenReturn(Optional.of(doctor));

        Doctor result = service.getLoggedInDoctor();

        assertThat(result)
                .isNotNull()
                .isEqualTo(doctor);
    }

    @Test
    void getLoggedInDoctor_shouldFail_whenUserNotFound() {

        Authentication auth = mock(Authentication.class);
        SecurityContext context = mock(SecurityContext.class);

        when(auth.getName()).thenReturn("unknown");
        when(context.getAuthentication()).thenReturn(auth);

        SecurityContextHolder.setContext(context);

        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        Throwable thrown =
                catchThrowable(() -> service.getLoggedInDoctor());

        assertThat(thrown)
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
