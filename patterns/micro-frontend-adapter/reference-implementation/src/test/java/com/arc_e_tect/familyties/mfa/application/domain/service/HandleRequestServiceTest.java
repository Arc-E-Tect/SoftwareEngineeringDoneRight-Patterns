package com.arc_e_tect.familyties.mfa.application.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.arc_e_tect.familyties.mfa.application.domain.model.MicroserviceAnswer;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedRequest;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedResponse;
import com.arc_e_tect.familyties.mfa.application.domain.model.Routing;
import com.arc_e_tect.familyties.mfa.application.domain.model.RoutingStrategy;
import com.arc_e_tect.familyties.mfa.application.domain.model.Validation;
import com.arc_e_tect.familyties.mfa.application.domain.model.Violation;
import com.arc_e_tect.familyties.mfa.application.port.inbound.command.HandleRequestCommand;
import com.arc_e_tect.familyties.mfa.application.port.inbound.result.HandleRequestResult;
import com.arc_e_tect.familyties.mfa.application.port.outbound.RequestValidator;

@DisplayName("Handling a request")
class HandleRequestServiceTest {

    private static final String BODY = "{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";
    private static final List<String> JSON = List.of("application/json");
    private static final Map<String, List<String>> ADMITTED = Map.of("Content-Type", JSON, "Accept", JSON);
    private static final HandleRequestCommand COMMAND = new HandleRequestCommand("POST", "/v1/familiebanden", Optional.of("bron=web"),
            Map.of("Content-Type", JSON, "Accept", JSON, "X-Session-Id", List.of("4b7e")), BODY);
    private static final Routing.Routed ROUTED = new Routing.Routed("voegPersoonToe", Map.of("achternaam", "Smit"), "/v1/familyties", Optional.of("bron=api"));
    private static final MicroserviceAnswer CONFLICT = new MicroserviceAnswer.Answered(
            new ProxiedResponse(409, Map.of("Content-Type", JSON, "X-Trace-Id", List.of("a1b2")), "{}"));
    private static final Validation.Invalid INVALID =
            new Validation.Invalid("The request does not match the contract.", List.of(new Violation("must not be null", "/voornaam")));

    private final List<ProxiedRequest> forwarded = new ArrayList<>();
    private final List<String> routed = new ArrayList<>();
    private final List<String> validated = new ArrayList<>();

    private RequestValidator validator(String name, Validation validation) {
        return (operation, values, request) -> {
            validated.add(name + " " + operation + " " + values + " " + request);
            return validation;
        };
    }

    private HandleRequestResult handle(Routing routing, List<RequestValidator> validators, MicroserviceAnswer answer) {
        return handle(COMMAND, routing, validators, answer);
    }

    private HandleRequestResult handle(HandleRequestCommand command, Routing routing, List<RequestValidator> validators, MicroserviceAnswer answer) {
        RoutingStrategy strategy = (method, path, query) -> {
            routed.add(method + " " + path + " " + query.orElse(""));
            return routing;
        };
        return new HandleRequestService(request -> {
            forwarded.add(request);
            return answer;
        }, strategy, validators).handle(command);
    }

    @Nested
    @DisplayName("when a route has its method and path, and the request keeps the contract")
    class WhenRoutedAndValid {

        private final HandleRequestResult result = handle(ROUTED, List.of(validator("first", new Validation.Valid())), CONFLICT);

        @Test
        @DisplayName("routes by the request's method, path and query")
        void routesByTheRequest() {
            assertEquals(List.of("POST /v1/familiebanden bron=web"), routed);
        }

        @Test
        @DisplayName("validates the micro-frontend's request, with the headers the request allow list admits, for the route's operation and the path's values")
        void validatesTheRequest() {
            assertEquals(List.of("first voegPersoonToe {achternaam=Smit} "
                            + new ProxiedRequest("POST", "/v1/familiebanden", Optional.of("bron=web"), ADMITTED, BODY)),
                    validated);
        }

        @Test
        @DisplayName("forwards the request to the route's path and query, with its method and body and the headers the request allow list admits")
        void forwardsTheRequest() {
            assertEquals(List.of(new ProxiedRequest("POST", "/v1/familyties", Optional.of("bron=api"), ADMITTED, BODY)), forwarded);
        }

        @Test
        @DisplayName("answers with the microservice's status and body, with the headers the response allow list admits")
        void answersWithTheMicroservicesAnswer() {
            assertEquals(new HandleRequestResult.Answered(409, Map.of("Content-Type", JSON), "{}"), result);
        }
    }

    @Test
    @DisplayName("answers that the microservice is unreachable when it cannot be reached")
    void whenTheMicroserviceCannotBeReached() {
        assertEquals(new HandleRequestResult.Unreachable(), handle(ROUTED, List.of(), new MicroserviceAnswer.Unreachable()));
    }

    @Nested
    @DisplayName("when the request breaks the contract")
    class WhenInvalid {

        private final HandleRequestResult result = handle(ROUTED,
                List.of(validator("first", new Validation.Valid()), validator("second", INVALID), validator("third", new Validation.Valid())), CONFLICT);

        @Test
        @DisplayName("answers how it breaks the contract")
        void answersInvalid() {
            assertEquals(new HandleRequestResult.Invalid("The request does not match the contract.",
                    List.of(new HandleRequestResult.Invalid.Error("must not be null", "/voornaam"))), result);
        }

        @Test
        @DisplayName("asks no validator after the one that refused it")
        void stopsAtTheRefusal() {
            assertEquals(List.of("first", "second"), validated.stream().map(entry -> entry.split(" ")[0]).toList());
        }

        @Test
        @DisplayName("does not ask the microservice")
        void doesNotAskTheMicroservice() {
            assertEquals(List.of(), forwarded);
        }
    }

    @Nested
    @DisplayName("when the content does not negotiate")
    class WhenTheContentDoesNotNegotiate {

        private final HandleRequestCommand html = new HandleRequestCommand("GET", "/v1/familiebanden/achternamen/Smit", Optional.empty(),
                Map.of("Accept", List.of("text/html")), "");

        @Test
        @DisplayName("answers that a request whose Accept admits neither JSON nor Problem Details is not acceptable")
        void notAcceptable() {
            assertEquals(new HandleRequestResult.NotAcceptable(), handle(html, ROUTED, List.of(), CONFLICT));
        }

        @Test
        @DisplayName("answers that a body that is not JSON has an unsupported media type")
        void unsupportedMediaType() {
            assertEquals(new HandleRequestResult.UnsupportedMediaType(), handle(
                    new HandleRequestCommand("POST", "/v1/familiebanden", Optional.empty(), Map.of("Content-Type", List.of("text/plain")), BODY),
                    ROUTED, List.of(), CONFLICT));
        }

        @Test
        @DisplayName("asks no validator")
        void asksNoValidator() {
            handle(html, ROUTED, List.of(validator("first", new Validation.Valid())), CONFLICT);

            assertEquals(List.of(), validated);
        }
    }

    @Nested
    @DisplayName("when no route has its path")
    class WhenNotFound {

        private final HandleRequestResult result = handle(new Routing.NotFound(), List.of(validator("first", new Validation.Valid())), CONFLICT);

        @Test
        @DisplayName("answers that there is no such operation")
        void answersNotFound() {
            assertEquals(new HandleRequestResult.NotFound(), result);
        }

        @Test
        @DisplayName("validates nothing")
        void validatesNothing() {
            assertEquals(List.of(), validated);
        }

        @Test
        @DisplayName("does not ask the microservice")
        void doesNotAskTheMicroservice() {
            assertEquals(List.of(), forwarded);
        }
    }

    @Nested
    @DisplayName("when no route for its path has its method")
    class WhenMethodNotAllowed {

        private final HandleRequestResult result = handle(new Routing.MethodNotAllowed(List.of("GET", "DELETE")), List.of(), CONFLICT);

        @Test
        @DisplayName("answers with the methods the path offers")
        void answersWithTheAllowedMethods() {
            assertEquals(new HandleRequestResult.MethodNotAllowed(List.of("GET", "DELETE")), result);
        }

        @Test
        @DisplayName("does not ask the microservice")
        void doesNotAskTheMicroservice() {
            assertEquals(List.of(), forwarded);
        }
    }
}
