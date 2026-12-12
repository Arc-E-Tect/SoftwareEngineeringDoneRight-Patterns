package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("The detail of a microservice's error")
class FailureDetailTest {

    @Test
    @DisplayName("is the microservice's message, for a status below 500")
    void isTheMessage() {
        assertEquals("Person already exists: Jan Smit", FailureDetail.of(499, Optional.of("Person already exists: Jan Smit")));
    }

    @Test
    @DisplayName("says that the service refused the request, for a status below 500 without a message")
    void withoutAMessage() {
        assertEquals("The service behind this API refused the request.", FailureDetail.of(404, Optional.empty()));
    }

    @Test
    @DisplayName("says that the service failed, for a status of 500 or above, whatever its message")
    void hidesAServerError() {
        assertEquals("An unexpected error occurred while processing the request.", FailureDetail.of(500, Optional.of("NullPointerException in PersonService")));
    }
}
