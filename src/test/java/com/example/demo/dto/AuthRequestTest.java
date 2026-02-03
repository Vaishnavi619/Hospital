package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AuthRequestTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        AuthRequest authRequest = new AuthRequest();

        assertThat(authRequest).isNotNull();
        assertThat(authRequest.getUsername()).isNull();
        assertThat(authRequest.getPassword()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetValuesCorrectly() {
        AuthRequest authRequest = new AuthRequest("user1", "password123");

        assertThat(authRequest.getUsername()).isEqualTo("user1");
        assertThat(authRequest.getPassword()).isEqualTo("password123");
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        AuthRequest authRequest = new AuthRequest();

        authRequest.setUsername("admin");
        authRequest.setPassword("adminPass");

        assertThat(authRequest.getUsername()).isEqualTo("admin");
        assertThat(authRequest.getPassword()).isEqualTo("adminPass");
    }
}
