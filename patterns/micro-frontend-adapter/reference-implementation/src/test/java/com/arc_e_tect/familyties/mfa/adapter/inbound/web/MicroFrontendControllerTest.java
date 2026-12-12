package com.arc_e_tect.familyties.mfa.adapter.inbound.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.ErrorResponseException;

import com.arc_e_tect.familyties.mfa.application.port.inbound.command.HandleRequestCommand;
import com.arc_e_tect.familyties.mfa.application.port.inbound.result.HandleRequestResult;

@DisplayName("The micro-frontend controller")
class MicroFrontendControllerTest {

    private static final String PATH = "/v1/familiebanden/achternamen/Smit";
    private static final List<String> JSON = List.of("application/json");
    private static final String PERSONS = "[{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}]";
    private static final HandleRequestResult.Answered ANSWERED = new HandleRequestResult.Answered(200, Map.of("Content-Type", JSON), PERSONS);

    private final List<HandleRequestCommand> commands = new ArrayList<>();

    private MicroFrontendController answering(HandleRequestResult result) {
        return new MicroFrontendController(command -> {
            commands.add(command);
            return result;
        });
    }

    private static MockHttpServletRequest request() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", PATH);
        request.addHeader("Accept", "application/json");
        return request;
    }

    /** The problem a call answers with; whether it answers with one at all is another test's concern. */
    private static ErrorResponseException refusal(Runnable call) {
        try {
            call.run();
        } catch (ErrorResponseException refused) {
            return refused;
        }
        throw new IllegalStateException("The call answered without a problem");
    }

    @Nested
    @DisplayName("asks the use case")
    class AsksTheUseCase {

        @Test
        @DisplayName("with the request's method, path, query, headers and body")
        void withTheRequest() {
            MockHttpServletRequest request = request();
            request.setQueryString("pagina=0");
            answering(ANSWERED).handle(request, "[]");

            assertEquals(List.of(new HandleRequestCommand("GET", PATH, Optional.of("pagina=0"), Map.of("Accept", JSON), "[]")), commands);
        }

        @Test
        @DisplayName("without a query, for a request without one")
        void withoutAQuery() {
            answering(ANSWERED).handle(request(), "");

            assertEquals(Optional.empty(), commands.getFirst().query());
        }

        @Test
        @DisplayName("with an empty body, for a request without one")
        void withAnEmptyBody() {
            answering(ANSWERED).handle(request(), null);

            assertEquals("", commands.getFirst().body());
        }
    }

    @Nested
    @DisplayName("when the microservice answers")
    class WhenTheMicroserviceAnswers {

        private final ResponseEntity<String> response = answering(ANSWERED).handle(request(), null);

        @Test
        @DisplayName("answers with its status")
        void withItsStatus() {
            assertEquals(200, response.getStatusCode().value());
        }

        @Test
        @DisplayName("answers with its headers")
        void withItsHeaders() {
            assertEquals(JSON, response.getHeaders().get("Content-Type"));
        }

        @Test
        @DisplayName("answers with its body")
        void withItsBody() {
            assertEquals(PERSONS, response.getBody());
        }
    }

    @Test
    @DisplayName("answers with the bad-gateway problem when the microservice cannot be reached")
    void whenTheMicroserviceCannotBeReached() {
        MicroFrontendController controller = answering(new HandleRequestResult.Unreachable());

        assertEquals(AdapterProblems.badGateway().getBody(), refusal(() -> controller.handle(request(), null)).getBody());
    }

    @Test
    @DisplayName("answers with the not-found problem when the contract has no operation at the path")
    void whenNotFound() {
        MicroFrontendController controller = answering(new HandleRequestResult.NotFound());

        assertEquals(AdapterProblems.notFound().getBody(), refusal(() -> controller.handle(request(), null)).getBody());
    }

    @Test
    @DisplayName("answers with the method-not-allowed problem, naming the request's method, when the path does not offer it")
    void whenMethodNotAllowed() {
        MicroFrontendController controller = answering(new HandleRequestResult.MethodNotAllowed(List.of("POST")));

        assertEquals(AdapterProblems.methodNotAllowed("GET", List.of("POST")).getBody(), refusal(() -> controller.handle(request(), null)).getBody());
    }

    @Test
    @DisplayName("names the methods the path offers, in Allow, when it does not offer the request's")
    void allowsTheOfferedMethods() {
        MicroFrontendController controller = answering(new HandleRequestResult.MethodNotAllowed(List.of("POST")));

        assertEquals("POST", refusal(() -> controller.handle(request(), null)).getHeaders().getFirst("Allow"));
    }

    @Test
    @DisplayName("answers with the invalid-request problem, naming each way in which the request breaks the contract, when it does")
    void whenInvalid() {
        MicroFrontendController controller = answering(new HandleRequestResult.Invalid("The request does not match the contract.",
                List.of(new HandleRequestResult.Invalid.Error("must not be null", "/voornaam"))));

        assertEquals(AdapterProblems.invalidRequest("The request does not match the contract.", List.of(new AdapterProblems.Error("must not be null", "/voornaam")))
                .getBody(), refusal(() -> controller.handle(request(), null)).getBody());
    }

    @Test
    @DisplayName("answers with the not-acceptable problem when the request accepts no media type the adapter answers with")
    void whenNotAcceptable() {
        MicroFrontendController controller = answering(new HandleRequestResult.NotAcceptable());

        assertEquals(AdapterProblems.notAcceptable().getBody(), refusal(() -> controller.handle(request(), null)).getBody());
    }

    @Test
    @DisplayName("answers with the unsupported-media-type problem when the request body is not JSON")
    void whenUnsupportedMediaType() {
        MicroFrontendController controller = answering(new HandleRequestResult.UnsupportedMediaType());

        assertEquals(AdapterProblems.unsupportedMediaType().getBody(), refusal(() -> controller.handle(request(), null)).getBody());
    }

    @Test
    @DisplayName("answers with the problem for the microservice's error when it failed")
    void whenFailed() {
        MicroFrontendController controller = answering(new HandleRequestResult.Failed(409, "Person already exists: Jan Smit"));

        assertEquals(AdapterProblems.failed(409, "Person already exists: Jan Smit").getBody(), refusal(() -> controller.handle(request(), null)).getBody());
    }

    @Test
    @DisplayName("answers with the untranslatable problem when the microservice's answer cannot be translated")
    void whenUntranslatable() {
        MicroFrontendController controller = answering(new HandleRequestResult.Untranslatable());

        assertEquals(AdapterProblems.untranslatable().getBody(), refusal(() -> controller.handle(request(), null)).getBody());
    }

    @Test
    @DisplayName("answers with the gateway-timeout problem when the microservice did not answer in time")
    void whenTimedOut() {
        MicroFrontendController controller = answering(new HandleRequestResult.TimedOut());

        assertEquals(AdapterProblems.gatewayTimeout().getBody(), refusal(() -> controller.handle(request(), null)).getBody());
    }
}
