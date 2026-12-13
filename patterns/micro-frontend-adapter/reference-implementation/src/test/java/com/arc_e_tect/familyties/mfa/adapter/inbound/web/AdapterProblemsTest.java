package com.arc_e_tect.familyties.mfa.adapter.inbound.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.util.List;
import java.util.Map;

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

    @Nested
    @DisplayName("for a request that breaks the contract")
    class InvalidRequest {

        private final ErrorResponseException answer = AdapterProblems.invalidRequest("The request does not match the contract.",
                List.of(new AdapterProblems.Error("must not be null", "/voornaam")));

        @Test
        @DisplayName("are of the contract's invalid-request type")
        void type() {
            assertEquals(URI.create("https://api.example.com/problems/invalid-request"), answer.getBody().getType());
        }

        @Test
        @DisplayName("carry the contract's title, which is not the status's reason phrase")
        void title() {
            assertEquals("Invalid Request", answer.getBody().getTitle());
        }

        @Test
        @DisplayName("carry status 400")
        void status() {
            assertEquals(400, answer.getBody().getStatus());
        }

        @Test
        @DisplayName("say how the request breaks the contract")
        void detail() {
            assertEquals("The request does not match the contract.", answer.getBody().getDetail());
        }

        @Test
        @DisplayName("name each way in which it breaks the contract, in errors")
        void errors() {
            assertEquals(Map.of("errors", List.of(new AdapterProblems.Error("must not be null", "/voornaam"))), answer.getBody().getProperties());
        }

        @Test
        @DisplayName("answer with status 400")
        void answer() {
            assertEquals(400, answer.getStatusCode().value());
        }
    }

    @Nested
    @DisplayName("for a request that accepts no media type the adapter answers with")
    class NotAcceptable {

        private final ErrorResponseException answer = AdapterProblems.notAcceptable();

        @Test
        @DisplayName("are of the contract's not-acceptable type")
        void type() {
            assertEquals(URI.create("https://api.example.com/problems/not-acceptable"), answer.getBody().getType());
        }

        @Test
        @DisplayName("carry status 406")
        void status() {
            assertEquals(406, answer.getBody().getStatus());
        }

        @Test
        @DisplayName("name the representations the adapter answers with")
        void detail() {
            assertEquals("Acceptable representations: [application/json, application/problem+json].", answer.getBody().getDetail());
        }

        @Test
        @DisplayName("answer with status 406")
        void answer() {
            assertEquals(406, answer.getStatusCode().value());
        }

        @Test
        @DisplayName("name the media types the adapter answers with, in Accept")
        void accept() {
            assertEquals("application/json, application/problem+json", answer.getHeaders().getFirst("Accept"));
        }
    }

    @Nested
    @DisplayName("for a request body of a media type the contract does not accept")
    class UnsupportedMediaType {

        private final ErrorResponseException answer = AdapterProblems.unsupportedMediaType();

        @Test
        @DisplayName("are of the contract's unsupported-media-type type")
        void type() {
            assertEquals(URI.create("https://api.example.com/problems/unsupported-media-type"), answer.getBody().getType());
        }

        @Test
        @DisplayName("carry status 415")
        void status() {
            assertEquals(415, answer.getBody().getStatus());
        }

        @Test
        @DisplayName("say that the body is not JSON")
        void detail() {
            assertEquals("The request body is not application/json.", answer.getBody().getDetail());
        }

        @Test
        @DisplayName("answer with status 415")
        void answer() {
            assertEquals(415, answer.getStatusCode().value());
        }

        @Test
        @DisplayName("name the media type the contract accepts, in Accept")
        void accept() {
            assertEquals("application/json", answer.getHeaders().getFirst("Accept"));
        }
    }

    @Nested
    @DisplayName("for a microservice's answer that cannot be translated")
    class Untranslatable {

        private final ProblemDetail problem = AdapterProblems.untranslatable().getBody();

        @Test
        @DisplayName("are of the contract's bad-gateway type")
        void type() {
            assertEquals(URI.create("https://api.example.com/problems/bad-gateway"), problem.getType());
        }

        @Test
        @DisplayName("carry status 502")
        void status() {
            assertEquals(502, problem.getStatus());
        }

        @Test
        @DisplayName("say that the service's answer could not be translated")
        void detail() {
            assertEquals("The service behind this API answered in a way this API cannot translate.", problem.getDetail());
        }

        @Test
        @DisplayName("answer with status 502")
        void answer() {
            assertEquals(502, AdapterProblems.untranslatable().getStatusCode().value());
        }
    }

    @Nested
    @DisplayName("for a microservice's error")
    class Failed {

        private static URI typeFor(int status) {
            return AdapterProblems.failed(status, "The detail.").getBody().getType();
        }

        @Test
        @DisplayName("are of the contract's invalid-request type for 400")
        void invalidRequest() {
            assertEquals(URI.create("https://api.example.com/problems/invalid-request"), typeFor(400));
        }

        @Test
        @DisplayName("carry the contract's invalid-request title for 400")
        void invalidRequestTitle() {
            assertEquals("Invalid Request", AdapterProblems.failed(400, "The detail.").getBody().getTitle());
        }

        @Test
        @DisplayName("carry the status's reason phrase as the title otherwise")
        void reasonPhraseTitle() {
            assertEquals("Conflict", AdapterProblems.failed(409, "The detail.").getBody().getTitle());
        }

        @Test
        @DisplayName("are of the contract's not-found type for 404")
        void notFound() {
            assertEquals(URI.create("https://api.example.com/problems/not-found"), typeFor(404));
        }

        @Test
        @DisplayName("are of the contract's conflict type for 409")
        void conflict() {
            assertEquals(URI.create("https://api.example.com/problems/conflict"), typeFor(409));
        }

        @Test
        @DisplayName("are of the contract's unsupported-media-type type for 415")
        void unsupportedMediaType() {
            assertEquals(URI.create("https://api.example.com/problems/unsupported-media-type"), typeFor(415));
        }

        @Test
        @DisplayName("are of the contract's internal-server-error type for 500")
        void internalServerError() {
            assertEquals(URI.create("https://api.example.com/problems/internal-server-error"), typeFor(500));
        }

        @Test
        @DisplayName("are of no particular type for a status the contract has no type for")
        void aboutBlank() {
            assertEquals(URI.create("about:blank"), typeFor(503));
        }

        @Test
        @DisplayName("carry the microservice's status")
        void status() {
            assertEquals(503, AdapterProblems.failed(503, "The detail.").getBody().getStatus());
        }

        @Test
        @DisplayName("carry the detail")
        void detail() {
            assertEquals("Person already exists: Jan Smit", AdapterProblems.failed(409, "Person already exists: Jan Smit").getBody().getDetail());
        }

        @Test
        @DisplayName("answer with the microservice's status")
        void answer() {
            assertEquals(409, AdapterProblems.failed(409, "The detail.").getStatusCode().value());
        }
    }

    @Nested
    @DisplayName("for a microservice that does not answer in time")
    class GatewayTimeout {

        private final ProblemDetail problem = AdapterProblems.gatewayTimeout().getBody();

        @Test
        @DisplayName("are of the contract's gateway-timeout type")
        void type() {
            assertEquals(URI.create("https://api.example.com/problems/gateway-timeout"), problem.getType());
        }

        @Test
        @DisplayName("carry status 504")
        void status() {
            assertEquals(504, problem.getStatus());
        }

        @Test
        @DisplayName("say that the service behind the API did not answer in time")
        void detail() {
            assertEquals("The service behind this API did not answer in time.", problem.getDetail());
        }

        @Test
        @DisplayName("answer with status 504")
        void answer() {
            assertEquals(504, AdapterProblems.gatewayTimeout().getStatusCode().value());
        }
    }

    @Nested
    @DisplayName("for what fails unexpectedly")
    class InternalServerError {

        private final ProblemDetail problem = AdapterProblems.internalServerError().getBody();

        @Test
        @DisplayName("are of the contract's internal-server-error type")
        void type() {
            assertEquals(URI.create("https://api.example.com/problems/internal-server-error"), problem.getType());
        }

        @Test
        @DisplayName("carry status 500")
        void status() {
            assertEquals(500, problem.getStatus());
        }

        @Test
        @DisplayName("say nothing of what failed")
        void detail() {
            assertEquals("An unexpected error occurred while processing the request.", problem.getDetail());
        }

        @Test
        @DisplayName("answer with status 500")
        void answer() {
            assertEquals(500, AdapterProblems.internalServerError().getStatusCode().value());
        }
    }
}
