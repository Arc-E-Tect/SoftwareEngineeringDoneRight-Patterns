package com.arc_e_tect.familyties.mfa.adapter.inbound.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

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

    @Nested
    @DisplayName("for a path the contract does not have")
    class NotFound {

        private final ProblemDetail problem = AdapterProblems.notFound().getBody();

        @Test
        @DisplayName("are of the contract's not-found type")
        void type() {
            assertEquals(URI.create("https://api.example.com/problems/not-found"), problem.getType());
        }

        @Test
        @DisplayName("carry status 404")
        void status() {
            assertEquals(404, problem.getStatus());
        }

        @Test
        @DisplayName("say that the API has no operation at the path")
        void detail() {
            assertEquals("This API has no operation at this path.", problem.getDetail());
        }

        @Test
        @DisplayName("answer with status 404")
        void answer() {
            assertEquals(404, AdapterProblems.notFound().getStatusCode().value());
        }
    }

    @Nested
    @DisplayName("for a method the path does not offer")
    class MethodNotAllowed {

        private final ErrorResponseException answer = AdapterProblems.methodNotAllowed("PUT", List.of("GET", "DELETE"));

        @Test
        @DisplayName("are of the contract's method-not-allowed type")
        void type() {
            assertEquals(URI.create("https://api.example.com/problems/method-not-allowed"), answer.getBody().getType());
        }

        @Test
        @DisplayName("carry status 405")
        void status() {
            assertEquals(405, answer.getBody().getStatus());
        }

        @Test
        @DisplayName("say which method the path does not offer")
        void detail() {
            assertEquals("This path does not offer PUT.", answer.getBody().getDetail());
        }

        @Test
        @DisplayName("answer with status 405")
        void answer() {
            assertEquals(405, answer.getStatusCode().value());
        }

        @Test
        @DisplayName("name the methods the path offers, in Allow")
        void allow() {
            assertEquals("GET, DELETE", answer.getHeaders().getFirst("Allow"));
        }
    }
}
