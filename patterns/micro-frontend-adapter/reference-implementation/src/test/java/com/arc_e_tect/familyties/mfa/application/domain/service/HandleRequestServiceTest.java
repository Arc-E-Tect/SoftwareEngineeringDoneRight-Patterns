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
import com.arc_e_tect.familyties.mfa.application.port.inbound.command.HandleRequestCommand;
import com.arc_e_tect.familyties.mfa.application.port.inbound.result.HandleRequestResult;

@DisplayName("Handling a request")
class HandleRequestServiceTest {

    private static final String BODY = "{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";
    private static final List<String> JSON = List.of("application/json");
    private static final HandleRequestCommand COMMAND = new HandleRequestCommand("POST", "/v1/familiebanden", Optional.of("bron=web"),
            Map.of("Content-Type", JSON, "Accept", JSON, "X-Session-Id", List.of("4b7e")), BODY);
    private static final MicroserviceAnswer CONFLICT = new MicroserviceAnswer.Answered(
            new ProxiedResponse(409, Map.of("Content-Type", JSON, "X-Trace-Id", List.of("a1b2")), "{}"));

    private final List<ProxiedRequest> forwarded = new ArrayList<>();
    private final List<String> routed = new ArrayList<>();

    private HandleRequestResult handle(Routing routing, MicroserviceAnswer answer) {
        RoutingStrategy strategy = (method, path, query) -> {
            routed.add(method + " " + path + " " + query.orElse(""));
            return routing;
        };
        return new HandleRequestService(request -> {
            forwarded.add(request);
            return answer;
        }, strategy).handle(COMMAND);
    }

    @Nested
    @DisplayName("when a route has its method and path")
    class WhenRouted {

        private final HandleRequestResult result = handle(new Routing.Routed("/v1/familyties", Optional.of("bron=api")), CONFLICT);

        @Test
        @DisplayName("routes by the request's method, path and query")
        void routesByTheRequest() {
            assertEquals(List.of("POST /v1/familiebanden bron=web"), routed);
        }

        @Test
        @DisplayName("forwards the request to the route's path and query, with its method and body and the headers the request allow list admits")
        void forwardsTheRequest() {
            assertEquals(List.of(new ProxiedRequest("POST", "/v1/familyties", Optional.of("bron=api"), Map.of("Content-Type", JSON, "Accept", JSON), BODY)),
                    forwarded);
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
        assertEquals(new HandleRequestResult.Unreachable(),
                handle(new Routing.Routed("/v1/familyties", Optional.empty()), new MicroserviceAnswer.Unreachable()));
    }

    @Nested
    @DisplayName("when no route has its path")
    class WhenNotFound {

        private final HandleRequestResult result = handle(new Routing.NotFound(), CONFLICT);

        @Test
        @DisplayName("answers that there is no such operation")
        void answersNotFound() {
            assertEquals(new HandleRequestResult.NotFound(), result);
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

        private final HandleRequestResult result = handle(new Routing.MethodNotAllowed(List.of("GET", "DELETE")), CONFLICT);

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
