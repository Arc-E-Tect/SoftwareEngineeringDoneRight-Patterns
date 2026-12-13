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
import com.arc_e_tect.familyties.mfa.application.port.outbound.Translator;

@DisplayName("Handling a request")
class HandleRequestServiceTest {

    private static final String BODY = "{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";
    private static final List<String> JSON = List.of("application/json");
    private static final Map<String, List<String>> ADMITTED = Map.of("Content-Type", JSON, "Accept", JSON);
    private static final HandleRequestCommand COMMAND = new HandleRequestCommand("POST", "/v1/familiebanden", Optional.of("bron=web"),
            Map.of("Content-Type", JSON, "Accept", JSON, "X-Session-Id", List.of("4b7e")), BODY);
    private static final Routing.Routed ROUTED = new Routing.Routed("voegPersoonToe", Map.of("achternaam", "Smit"), "/v1/familyties", Optional.of("bron=api"));
    private static final String PERSON = "{\"firstName\": \"Jan\", \"lastName\": \"Smit\"}";
    private static final String CREATED_PERSON = "{\"id\": \"3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41\", \"firstName\": \"Jan\", \"lastName\": \"Smit\"}";
    private static final String CREATED_PERSOON = "{\"id\": \"3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41\", \"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";
    private static final MicroserviceAnswer CREATED = new MicroserviceAnswer.Answered(
            new ProxiedResponse(201, Map.of("Content-Type", JSON, "X-Trace-Id", List.of("a1b2")), CREATED_PERSON));
    private static final String CONFLICT_BODY = "{\"message\": \"Person already exists: Jan Smit\"}";
    private static final Validation.Invalid INVALID =
            new Validation.Invalid("The request does not match the contract.", List.of(new Violation("must not be null", "/voornaam")));

    private final List<ProxiedRequest> forwarded = new ArrayList<>();
    private final List<String> routed = new ArrayList<>();
    private final List<String> validated = new ArrayList<>();
    private final List<String> translated = new ArrayList<>();

    /** Translates by table, and notes what it was asked; a response it has no translation for is untranslatable. */
    private final Translator translator = new Translator() {

        @Override
        public String request(String operation, String body) {
            translated.add("request " + operation + " " + body);
            return BODY.equals(body) ? PERSON : body;
        }

        @Override
        public Optional<String> response(String operation, String body) {
            translated.add("response " + operation + " " + body);
            return CREATED_PERSON.equals(body) ? Optional.of(CREATED_PERSOON) : Optional.empty();
        }

        @Override
        public Optional<String> messageOf(String body) {
            translated.add("message " + body);
            return CONFLICT_BODY.equals(body) ? Optional.of("Person already exists: Jan Smit") : Optional.empty();
        }
    };

    private static MicroserviceAnswer answering(int status, String body) {
        return new MicroserviceAnswer.Answered(new ProxiedResponse(status, Map.of("Content-Type", JSON), body));
    }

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
        }, strategy, validators, translator).handle(command);
    }

    @Nested
    @DisplayName("when a route has its method and path, and the request keeps the contract")
    class WhenRoutedAndValid {

        private final HandleRequestResult result = handle(ROUTED, List.of(validator("first", new Validation.Valid())), CREATED);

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
        @DisplayName("forwards the request to the route's path and query, with its method, its body translated and the headers the request allow list admits")
        void forwardsTheRequest() {
            assertEquals(List.of(new ProxiedRequest("POST", "/v1/familyties", Optional.of("bron=api"), ADMITTED, PERSON)), forwarded);
        }

        @Test
        @DisplayName("translates the request's body and the microservice's, for the route's operation")
        void translatesForTheOperation() {
            assertEquals(List.of("request voegPersoonToe " + BODY, "response voegPersoonToe " + CREATED_PERSON), translated);
        }

        @Test
        @DisplayName("answers with the microservice's status, its body translated, with the headers the response allow list admits")
        void answersWithTheMicroservicesAnswer() {
            assertEquals(new HandleRequestResult.Answered(201, Map.of("Content-Type", JSON), CREATED_PERSOON), result);
        }
    }

    @Test
    @DisplayName("answers that the microservice's answer is untranslatable when it cannot be translated")
    void whenTheAnswerCannotBeTranslated() {
        assertEquals(new HandleRequestResult.Untranslatable(), handle(ROUTED, List.of(), answering(200, "[{}]")));
    }

    @Nested
    @DisplayName("when the microservice answers with an error")
    class WhenTheMicroserviceFails {

        @Test
        @DisplayName("answers that it failed, with its status and its message as the detail, for a status from 400")
        void answersFailed() {
            assertEquals(new HandleRequestResult.Failed(400, "Person already exists: Jan Smit"), handle(ROUTED, List.of(), answering(400, CONFLICT_BODY)));
        }

        @Test
        @DisplayName("answers that it failed, without its message, for a status from 500")
        void hidesAServerError() {
            assertEquals(new HandleRequestResult.Failed(500, "An unexpected error occurred while processing the request."),
                    handle(ROUTED, List.of(), answering(500, CONFLICT_BODY)));
        }

        @Test
        @DisplayName("does not translate its body as an answer")
        void doesNotTranslateTheBody() {
            handle(ROUTED, List.of(), answering(409, CONFLICT_BODY));

            assertEquals(List.of("request voegPersoonToe " + BODY, "message " + CONFLICT_BODY), translated);
        }
    }

    @Test
    @DisplayName("answers that the microservice did not answer in time when it timed out")
    void whenTheMicroserviceTimesOut() {
        assertEquals(new HandleRequestResult.TimedOut(), handle(ROUTED, List.of(), new MicroserviceAnswer.TimedOut()));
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
                List.of(validator("first", new Validation.Valid()), validator("second", INVALID), validator("third", new Validation.Valid())), CREATED);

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
            assertEquals(new HandleRequestResult.NotAcceptable(), handle(html, ROUTED, List.of(), CREATED));
        }

        @Test
        @DisplayName("answers that a body that is not JSON has an unsupported media type")
        void unsupportedMediaType() {
            assertEquals(new HandleRequestResult.UnsupportedMediaType(), handle(
                    new HandleRequestCommand("POST", "/v1/familiebanden", Optional.empty(), Map.of("Content-Type", List.of("text/plain")), BODY),
                    ROUTED, List.of(), CREATED));
        }

        @Test
        @DisplayName("asks no validator")
        void asksNoValidator() {
            handle(html, ROUTED, List.of(validator("first", new Validation.Valid())), CREATED);

            assertEquals(List.of(), validated);
        }
    }

    @Nested
    @DisplayName("when no route has its path")
    class WhenNotFound {

        private final HandleRequestResult result = handle(new Routing.NotFound(), List.of(validator("first", new Validation.Valid())), CREATED);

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

        private final HandleRequestResult result = handle(new Routing.MethodNotAllowed(List.of("GET", "DELETE")), List.of(), CREATED);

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
