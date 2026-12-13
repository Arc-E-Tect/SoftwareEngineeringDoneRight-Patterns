package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("A copy of headers")
class HeadersTest {

    @Test
    @DisplayName("keeps the values the headers had when it was made")
    void keepsTheValues() {
        List<String> values = new ArrayList<>(List.of("application/json"));
        Map<String, List<String>> copy = Headers.copyOf(Map.of("Accept", values));
        values.add("application/problem+json");

        assertEquals(Map.of("Accept", List.of("application/json")), copy);
    }

    @Test
    @DisplayName("cannot take another header")
    void cannotTakeAnotherHeader() {
        Map<String, List<String>> copy = Headers.copyOf(new HashMap<>(Map.of("Accept", List.of("application/json"))));

        assertThrows(UnsupportedOperationException.class, () -> copy.put("Content-Type", List.of("application/json")));
    }

    @Test
    @DisplayName("cannot take another value")
    void cannotTakeAnotherValue() {
        Map<String, List<String>> copy = Headers.copyOf(Map.of("Accept", new ArrayList<>(List.of("application/json"))));

        assertThrows(UnsupportedOperationException.class, () -> copy.get("Accept").add("application/problem+json"));
    }
}
