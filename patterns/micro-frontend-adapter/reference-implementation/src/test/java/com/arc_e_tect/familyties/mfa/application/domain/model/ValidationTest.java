package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("An invalid request")
class ValidationTest {

    @Test
    @DisplayName("cannot take another violation")
    void cannotTakeAnotherViolation() {
        Validation.Invalid invalid = new Validation.Invalid("The request does not match the contract.", new ArrayList<>());

        assertThrows(UnsupportedOperationException.class, () -> invalid.violations().add(new Violation("must not be null", "/voornaam")));
    }
}
