package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.demo.ennums.Role;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void defaultConstructor_shouldCreateEmptyUserObject() {
        User user = new User();

        assertThat(user).isNotNull();
        assertThat(user.getUserId()).isZero();
        assertThat(user.getUsername()).isNull();
        assertThat(user.getPassword()).isNull();
        assertThat(user.getEmail()).isNull();
        assertThat(user.getRole()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetAllFieldsCorrectly() {
        User user = new User(
                "vaishnavi",
                "password123",
                "vaishnavi@example.com",
                Role.PATIENT
        );

        assertThat(user.getUsername()).isEqualTo("vaishnavi");
        assertThat(user.getPassword()).isEqualTo("password123");
        assertThat(user.getEmail()).isEqualTo("vaishnavi@example.com");
        assertThat(user.getRole()).isEqualTo(Role.PATIENT);
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        User user = new User();

        user.setUserId(1);
        user.setUsername("admin");
        user.setPassword("admin123");
        user.setEmail("admin@example.com");
        user.setRole(Role.ADMIN);

        assertThat(user.getUserId()).isEqualTo(1);
        assertThat(user.getUsername()).isEqualTo("admin");
        assertThat(user.getPassword()).isEqualTo("admin123");
        assertThat(user.getEmail()).isEqualTo("admin@example.com");
        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
    }
}
