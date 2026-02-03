package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import com.example.demo.ennums.Role;
import com.example.demo.entity.User;
import com.example.demo.exception.NoDataFoundInDatabaseException;
import com.example.demo.exception.UserNotFoundException;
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
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setUserId(1);
        user.setUsername("vaishnavi");
        user.setPassword("12345");
        user.setRole(Role.PATIENT);
    }

    // =====================================================
    // saveUser
    // =====================================================

    @Test
    void saveUser_shouldEncodePasswordAndSaveUser() {

        when(passwordEncoder.encode("12345"))
                .thenReturn("encoded123");

        when(userRepository.save(any(User.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        ResponseEntity<ResponseStructure<User>> response =
                userService.saveUser(user);

        // Assert (Sonar-safe chain)
        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode())
                            .isEqualTo(HttpStatus.CREATED);

                    assertThat(r.getBody())
                            .isNotNull()
                            .satisfies(body -> {

                                assertThat(body.getData().getPassword())
                                        .isEqualTo("encoded123");

                                assertThat(body.getMessage())
                                        .isEqualTo("User Added Successfully");
                            });
                });

        verify(passwordEncoder, times(1))
                .encode("12345");

        verify(userRepository, times(1))
                .save(any(User.class));
    }

    // =====================================================
    // getAllUsers
    // =====================================================

    @Test
    void getAllUsers_shouldReturnUsers() {

        when(userRepository.findAll())
                .thenReturn(List.of(user));

        // Act
        ResponseEntity<ResponseStructure<List<User>>> response =
                userService.getAllUsers();

        // Assert
        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode())
                            .isEqualTo(HttpStatus.FOUND);

                    assertThat(r.getBody().getData())
                            .isNotEmpty()
                            .hasSize(1);
                });
    }

    @Test
    void getAllUsers_shouldThrowException_whenNoData() {

        when(userRepository.findAll())
                .thenReturn(List.of());

        // Act
        Throwable thrown =
                catchThrowable(() -> userService.getAllUsers());

        // Assert
        assertThat(thrown)
                .isInstanceOf(NoDataFoundInDatabaseException.class)
                .hasMessage("No data Found");
    }

    // =====================================================
    // getUserById
    // =====================================================

    @Test
    void getUserById_shouldReturnUser() {

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        // Act
        ResponseEntity<ResponseStructure<User>> response =
                userService.getUserById(1);

        // Assert
        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode())
                            .isEqualTo(HttpStatus.FOUND);

                    assertThat(r.getBody().getData())
                            .isEqualTo(user);
                });
    }

    @Test
    void getUserById_shouldThrowException_whenNotFound() {

        when(userRepository.findById(99))
                .thenReturn(Optional.empty());

        // Act
        Throwable thrown =
                catchThrowable(() -> userService.getUserById(99));

        // Assert
        assertThat(thrown)
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User Not Found");
    }

    // =====================================================
    // deleteUser
    // =====================================================

    @Test
    void deleteUser_shouldDeleteSuccessfully() {

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        // Act
        ResponseEntity<ResponseStructure<User>> response =
                userService.deleteUser(1);

        // Assert
        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    assertThat(r.getStatusCode())
                            .isEqualTo(HttpStatus.OK);

                    assertThat(r.getBody().getData())
                            .isEqualTo(user);
                });

        verify(userRepository, times(1))
                .delete(user);
    }

    // =====================================================
    // updateUser
    // =====================================================

    @Test
    void updateUser_shouldUpdateSuccessfully() {

        User updated = new User();
        updated.setUsername("newUser");
        updated.setPassword("newPass");
        updated.setRole(Role.ADMIN);

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        ResponseEntity<ResponseStructure<User>> response =
                userService.updateUser(1, updated);

        // Assert (Single chain → Sonar safe)
        assertThat(response)
                .isNotNull()
                .satisfies(r -> {

                    User result = r.getBody().getData();

                    assertThat(result.getUserId())
                            .isEqualTo(1);

                    assertThat(result.getUsername())
                            .isEqualTo("newUser");

                    assertThat(result.getRole())
                            .isEqualTo(Role.ADMIN); // ✅ FIX
                });
    }

}
