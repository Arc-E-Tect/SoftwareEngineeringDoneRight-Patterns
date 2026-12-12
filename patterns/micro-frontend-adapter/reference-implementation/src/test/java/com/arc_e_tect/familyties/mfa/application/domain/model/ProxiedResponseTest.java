package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("A proxied response")
class ProxiedResponseTest {

    @Test
    @DisplayName("cannot take another header")
    void cannotTakeAnotherHeader() {
        ProxiedResponse response = new ProxiedResponse(200, new HashMap<>(), "[]");

        assertThrows(UnsupportedOperationException.class, () -> response.headers().put("Content-Type", List.of("application/json")));
    }
}
