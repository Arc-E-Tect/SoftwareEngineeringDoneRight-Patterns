package com.arc_e_tect.familyties.mfa.application.port.inbound.result;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("The result of handling a request")
class HandleRequestResultTest {

    @Test
    @DisplayName("as an answer, cannot take another header")
    void cannotTakeAnotherHeader() {
        HandleRequestResult.Answered answered = new HandleRequestResult.Answered(200, new HashMap<>(), "[]");

        assertThrows(UnsupportedOperationException.class, () -> answered.headers().put("Content-Type", List.of("application/json")));
    }

    @Test
    @DisplayName("as a method that is not allowed, cannot take another allowed method")
    void cannotTakeAnotherMethod() {
        HandleRequestResult.MethodNotAllowed notAllowed = new HandleRequestResult.MethodNotAllowed(new ArrayList<>(List.of("GET")));

        assertThrows(UnsupportedOperationException.class, () -> notAllowed.allowed().add("PUT"));
    }

    @Test
    @DisplayName("as an invalid request, cannot take another error")
    void cannotTakeAnotherError() {
        HandleRequestResult.Invalid invalid = new HandleRequestResult.Invalid("The request does not match the contract.", new ArrayList<>());

        assertThrows(UnsupportedOperationException.class, () -> invalid.errors().add(new HandleRequestResult.Invalid.Error("must not be null", "/voornaam")));
    }
}
