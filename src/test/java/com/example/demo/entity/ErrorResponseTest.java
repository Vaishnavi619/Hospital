package com.example.demo.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class ErrorResponseTest {

    @Test
    void constructor_shouldInitializeFieldsAndTimestamp() {
        String message = "Error occurred";
        String details = "Invalid request";

        ErrorResponse errorResponse = new ErrorResponse(message, details);

        assertThat(errorResponse.getMessage()).isEqualTo(message);
        assertThat(errorResponse.getDetails()).isEqualTo(details);
        assertThat(errorResponse.getTimestamp()).isNotNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        ErrorResponse errorResponse = new ErrorResponse("initial", "initial");

        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 23, 10, 30);

        errorResponse.setMessage("Updated message");
        errorResponse.setDetails("Updated details");
        errorResponse.setTimestamp(timestamp);

        assertThat(errorResponse.getMessage()).isEqualTo("Updated message");
        assertThat(errorResponse.getDetails()).isEqualTo("Updated details");
        assertThat(errorResponse.getTimestamp()).isEqualTo(timestamp);
    }
}
