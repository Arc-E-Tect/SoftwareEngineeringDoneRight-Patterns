package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("A header allow list")
class HeaderAllowListTest {

    private static final List<String> JSON = List.of("application/json");

    private final HeaderAllowList allowList = new HeaderAllowList(List.of("Content-Type", "Accept"));

    @Test
    @DisplayName("keeps a header it admits")
    void keepsAnAdmittedHeader() {
        assertEquals(Map.of("Accept", JSON), allowList.keep(Map.of("Accept", JSON)));
    }

    @Test
    @DisplayName("drops a header it does not admit")
    void dropsAnotherHeader() {
        assertEquals(Map.of("Accept", JSON), allowList.keep(Map.of("Accept", JSON, "X-Session-Id", List.of("4b7e"))));
    }

    @Test
    @DisplayName("matches a header's name in any case, and keeps it under its own spelling")
    void matchesInAnyCase() {
        assertEquals(Map.of("Content-Type", JSON), allowList.keep(Map.of("content-type", JSON)));
    }

    @Test
    @DisplayName("joins the values of a header that comes in two spellings")
    void joinsTwoSpellings() {
        assertEquals(List.of("application/json", "application/problem+json"),
                allowList.keep(Map.of("Accept", JSON, "ACCEPT", List.of("application/problem+json"))).get("Accept").stream().sorted().toList());
    }

    @Test
    @DisplayName("drops a header without a value")
    void dropsAHeaderWithoutAValue() {
        assertEquals(Map.of(), allowList.keep(Map.of("Accept", List.of())));
    }

    @Test
    @DisplayName("keeps the names it was given when they change")
    void keepsItsNames() {
        List<String> names = new ArrayList<>(List.of("Accept"));
        HeaderAllowList copied = new HeaderAllowList(names);
        names.add("X-Session-Id");

        assertEquals(List.of("Accept"), copied.names());
    }

    @Nested
    @DisplayName("of the adapter")
    class OfTheAdapter {

        @Test
        @DisplayName("lets a request carry its content type and what it accepts")
        void forARequest() {
            assertEquals(List.of("Content-Type", "Accept"), HeaderAllowList.REQUEST.names());
        }

        @Test
        @DisplayName("lets a response carry its content type")
        void forAResponse() {
            assertEquals(List.of("Content-Type"), HeaderAllowList.RESPONSE.names());
        }
    }
}
