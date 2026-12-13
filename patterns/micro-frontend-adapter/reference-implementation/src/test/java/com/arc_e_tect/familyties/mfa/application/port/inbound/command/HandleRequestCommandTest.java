package com.arc_e_tect.familyties.mfa.application.port.inbound.command;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("A command to handle a request")
class HandleRequestCommandTest {

    @Test
    @DisplayName("cannot take another header")
    void cannotTakeAnotherHeader() {
        HandleRequestCommand command = new HandleRequestCommand("GET", "/v1/familiebanden/achternamen/Smit", Optional.empty(), new HashMap<>(), "");

        assertThrows(UnsupportedOperationException.class, () -> command.headers().put("Accept", List.of("application/json")));
    }
}
