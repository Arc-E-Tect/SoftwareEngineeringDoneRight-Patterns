package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Routing")
class RoutingTest {

    @Test
    @DisplayName("to an operation, cannot take another value")
    void cannotTakeAnotherValue() {
        Routing.Routed routed = new Routing.Routed("voegPersoonToe", new HashMap<>(), "/v1/familyties", Optional.empty());

        assertThrows(UnsupportedOperationException.class, () -> routed.values().put("achternaam", "Smit"));
    }

    @Test
    @DisplayName("to a method that is not allowed, cannot take another allowed method")
    void cannotTakeAnotherMethod() {
        Routing.MethodNotAllowed notAllowed = new Routing.MethodNotAllowed(new ArrayList<>(List.of("GET")));

        assertThrows(UnsupportedOperationException.class, () -> notAllowed.allowed().add("PUT"));
    }
}
