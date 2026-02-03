package com.example.demo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UserDtoTest {

    @Test
    void defaultConstructor_shouldCreateEmptyObject() {
        UserDto dto = new UserDto();

        assertThat(dto).isNotNull();
        assertThat(dto.getUsername()).isNull();
        assertThat(dto.getPassword()).isNull();
    }

    @Test
    void settersAndGetters_shouldWorkCorrectly() {
        UserDto dto = new UserDto();

        dto.setUsername("testuser");
        dto.setPassword("secret123");

        assertThat(dto.getUsername()).isEqualTo("testuser");
        assertThat(dto.getPassword()).isEqualTo("secret123");
    }
}
