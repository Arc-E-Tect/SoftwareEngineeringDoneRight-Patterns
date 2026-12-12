package com.arc_e_tect.familyties.mfa.adapter.inbound.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

@DisplayName("The adapter's problems")
class AdapterProblemsTest {

    @Nested
    @DisplayName("for a microservice that cannot be reached")
    class BadGateway {

        private final ProblemDetail problem = AdapterProblems.badGateway().getBody();

        @Test
        @DisplayName("are of the contract's bad-gateway type")
        void type() {
            assertEquals(URI.create("https://api.example.com/problems/bad-gateway"), problem.getType());
        }

        @Test
        @DisplayName("carry the contract's title")
        void title() {
            assertEquals("Bad Gateway", problem.getTitle());
        }

        @Test
        @DisplayName("carry status 502")
        void status() {
            assertEquals(502, problem.getStatus());
        }

        @Test
        @DisplayName("say that the service behind the API could not be reached")
        void detail() {
            assertEquals("The service behind this API could not be reached.", problem.getDetail());
        }

        @Test
        @DisplayName("answer with status 502")
        void answer() {
            assertEquals(502, AdapterProblems.badGateway().getStatusCode().value());
        }
    }
}
