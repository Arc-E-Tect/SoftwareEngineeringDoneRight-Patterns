package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("A method that is not allowed")
class RoutingTest {

    @Test
    @DisplayName("cannot take another allowed method")
    void cannotTakeAnotherMethod() {
        Routing.MethodNotAllowed notAllowed = new Routing.MethodNotAllowed(new ArrayList<>(List.of("GET")));

        assertThrows(UnsupportedOperationException.class, () -> notAllowed.allowed().add("PUT"));
    }
}
