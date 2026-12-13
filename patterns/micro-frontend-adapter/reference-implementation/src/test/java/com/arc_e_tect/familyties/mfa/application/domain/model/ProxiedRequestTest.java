package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("A proxied request")
class ProxiedRequestTest {

    private static final String PATH = "/v1/familiebanden/achternamen/Smit";

    @Test
    @DisplayName("targets its path and its query")
    void targetsItsPathAndQuery() {
        assertEquals(PATH + "?pagina=0",
                new ProxiedRequest("GET", PATH, Optional.of("pagina=0"), Map.of(), "").target());
    }

    @Test
    @DisplayName("without a query, targets its path alone")
    void targetsItsPath() {
        assertEquals(PATH, new ProxiedRequest("GET", PATH, Optional.empty(), Map.of(), "").target());
    }

    @Test
    @DisplayName("cannot take another header")
    void cannotTakeAnotherHeader() {
        ProxiedRequest request = new ProxiedRequest("GET", PATH, Optional.empty(), new HashMap<>(), "");

        assertThrows(UnsupportedOperationException.class, () -> request.headers().put("Accept", List.of("application/json")));
    }
}
