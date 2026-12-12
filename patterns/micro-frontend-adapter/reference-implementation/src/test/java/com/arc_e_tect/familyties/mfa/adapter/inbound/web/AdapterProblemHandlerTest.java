package com.arc_e_tect.familyties.mfa.adapter.inbound.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

@DisplayName("The adapter's problem handler")
class AdapterProblemHandlerTest {

    private final AdapterProblemHandler handler = new AdapterProblemHandler();
    private final WebRequest request = new ServletWebRequest(new MockHttpServletRequest("GET", "/v1/familiebanden"), new MockHttpServletResponse());

    /** What the handler answers for an exception Spring hands it; whether it throws instead is not these tests' concern. */
    private ResponseEntity<Object> handled(Exception exception) {
        try {
            return handler.handleException(exception, request);
        } catch (Exception thrown) {
            throw new IllegalStateException(thrown);
        }
    }

    @Nested
    @DisplayName("answers what fails unexpectedly")
    class Unexpected {

        private final ResponseEntity<Object> response = handler.handleUnexpected(new IllegalStateException("a defect"), request);

        @Test
        @DisplayName("with status 500")
        void status() {
            assertEquals(500, response.getStatusCode().value());
        }

        @Test
        @DisplayName("with the internal-server-error problem")
        void problem() {
            assertEquals(AdapterProblems.internalServerError().getBody(), response.getBody());
        }

        @Test
        @DisplayName("without storing it")
        void notStored() {
            assertEquals("no-store", response.getHeaders().getCacheControl());
        }
    }

    @Nested
    @DisplayName("answers a problem of the adapter's")
    class AnAdaptersProblem {

        private final ResponseEntity<Object> response = handled(AdapterProblems.methodNotAllowed("PUT", List.of("GET")));

        @Test
        @DisplayName("with the problem")
        void problem() {
            assertEquals(AdapterProblems.methodNotAllowed("PUT", List.of("GET")).getBody(), response.getBody());
        }

        @Test
        @DisplayName("with its headers")
        void headers() {
            assertEquals("GET", response.getHeaders().getFirst("Allow"));
        }

        @Test
        @DisplayName("without storing it")
        void notStored() {
            assertEquals("no-store", response.getHeaders().getCacheControl());
        }
    }
}
