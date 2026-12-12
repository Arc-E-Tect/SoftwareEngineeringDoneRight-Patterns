package com.arc_e_tect.familyties.mfa.application.port.inbound.result;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("The answer to a handled request")
class HandleRequestResultTest {

    @Test
    @DisplayName("cannot take another header")
    void cannotTakeAnotherHeader() {
        HandleRequestResult.Answered answered = new HandleRequestResult.Answered(200, new HashMap<>(), "[]");

        assertThrows(UnsupportedOperationException.class, () -> answered.headers().put("Content-Type", List.of("application/json")));
    }
}
