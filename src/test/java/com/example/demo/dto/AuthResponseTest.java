package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AuthResponseTest {

    @Test
    void parameterizedConstructor_shouldSetValuesCorrectly() {
        AuthResponse response = new AuthResponse("jwt-token-123", "ADMIN");

        assertThat(response.getToken()).isEqualTo("jwt-token-123");
        assertThat(response.getRole()).isEqualTo("ADMIN");
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        AuthResponse response = new AuthResponse("initial-token", "USER");

        response.setToken("updated-token");
        response.setRole("SUPER_ADMIN");

        assertThat(response.getToken()).isEqualTo("updated-token");
        assertThat(response.getRole()).isEqualTo("SUPER_ADMIN");
    }
}
