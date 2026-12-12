package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Content negotiation")
class ContentNegotiationTest {

    private static final String PERSON = "{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";

    private static Validation accepting(String accept) {
        return ContentNegotiation.check(Map.of("Accept", List.of(accept)), "");
    }

    private static Validation sending(String contentType) {
        return ContentNegotiation.check(Map.of("Content-Type", List.of(contentType)), PERSON);
    }

    @Nested
    @DisplayName("accepts a request that accepts")
    class Accepts {

        @Test
        @DisplayName("JSON")
        void json() {
            assertEquals(new Validation.Valid(), accepting("application/json"));
        }

        @Test
        @DisplayName("Problem Details")
        void problemDetails() {
            assertEquals(new Validation.Valid(), accepting("application/problem+json"));
        }

        @Test
        @DisplayName("any application media type")
        void anyApplicationType() {
            assertEquals(new Validation.Valid(), accepting("application/*"));
        }

        @Test
        @DisplayName("anything")
        void anything() {
            assertEquals(new Validation.Valid(), accepting("*/*"));
        }

        @Test
        @DisplayName("JSON among others, with parameters and in any case")
        void jsonAmongOthers() {
            assertEquals(new Validation.Valid(), accepting("text/html;q=0.9, Application/JSON;q=0.8"));
        }

        @Test
        @DisplayName("JSON in a second Accept header")
        void jsonInASecondHeader() {
            assertEquals(new Validation.Valid(), ContentNegotiation.check(Map.of("Accept", List.of("text/html", "application/json")), ""));
        }

        @Test
        @DisplayName("nothing in particular, without an Accept header")
        void withoutAnAcceptHeader() {
            assertEquals(new Validation.Valid(), ContentNegotiation.check(Map.of(), ""));
        }
    }

    @Test
    @DisplayName("finds a request not acceptable that accepts neither JSON nor Problem Details")
    void notAcceptable() {
        assertEquals(new Validation.NotAcceptable(), accepting("text/html, application/xml"));
    }

    @Nested
    @DisplayName("for a request with a body")
    class WithABody {

        @Test
        @DisplayName("accepts JSON")
        void acceptsJson() {
            assertEquals(new Validation.Valid(), sending("application/json"));
        }

        @Test
        @DisplayName("accepts JSON with a charset, in any case")
        void acceptsJsonWithACharset() {
            assertEquals(new Validation.Valid(), sending("Application/Json; charset=UTF-8"));
        }

        @Test
        @DisplayName("finds another media type unsupported")
        void findsAnotherTypeUnsupported() {
            assertEquals(new Validation.UnsupportedMediaType(), sending("text/plain"));
        }

        @Test
        @DisplayName("finds a missing Content-Type unsupported")
        void findsNoContentTypeUnsupported() {
            assertEquals(new Validation.UnsupportedMediaType(), ContentNegotiation.check(Map.of(), PERSON));
        }

        @Test
        @DisplayName("finds its media type unsupported before it finds it not acceptable")
        void mediaTypeFirst() {
            assertEquals(new Validation.UnsupportedMediaType(),
                    ContentNegotiation.check(Map.of("Content-Type", List.of("text/plain"), "Accept", List.of("text/html")), PERSON));
        }
    }

    @Test
    @DisplayName("ignores the Content-Type of a request without a body")
    void ignoresTheContentTypeWithoutABody() {
        assertEquals(new Validation.Valid(), ContentNegotiation.check(Map.of("Content-Type", List.of("text/plain")), ""));
    }
}
