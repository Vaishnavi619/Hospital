package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {

        emailService = new EmailServiceImpl();

        // Inject @Value fields manually
        ReflectionTestUtils.setField(
                emailService,
                "mailtrapApiUrl",
                "http://dummy-url.com"
        );

        ReflectionTestUtils.setField(
                emailService,
                "mailtrapApiToken",
                "dummy-token"
        );

        ReflectionTestUtils.setField(
                emailService,
                "mailtrapFromEmail",
                "noreply@test.com"
        );

        ReflectionTestUtils.setField(
                emailService,
                "mailtrapFromName",
                "Hospital"
        );
    }

    // --------------------------------------------------
    // sendOtpEmail
    // --------------------------------------------------

    @Test
    void sendOtpEmail_shouldExecuteWithoutThrowingException() {

        assertThatCode(() ->
                emailService.sendOtpEmail(
                        "user@test.com",
                        "123456"
                ))
                .doesNotThrowAnyException();
    }

}
