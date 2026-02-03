package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RefreshTokenRequestTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        RefreshTokenRequest request = new RefreshTokenRequest();

        assertThat(request).isNotNull();
        assertThat(request.getRefreshToken()).isNull();
    }

    @Test
    void parameterizedConstructor_shouldSetRefreshTokenCorrectly() {
        RefreshTokenRequest request = new RefreshTokenRequest("refresh-token-123");

        assertThat(request.getRefreshToken()).isEqualTo("refresh-token-123");
    }

    @Test
    void setterAndGetter_shouldWorkCorrectly() {
        RefreshTokenRequest request = new RefreshTokenRequest();

        request.setRefreshToken("new-refresh-token");

        assertThat(request.getRefreshToken()).isEqualTo("new-refresh-token");
    }
}
