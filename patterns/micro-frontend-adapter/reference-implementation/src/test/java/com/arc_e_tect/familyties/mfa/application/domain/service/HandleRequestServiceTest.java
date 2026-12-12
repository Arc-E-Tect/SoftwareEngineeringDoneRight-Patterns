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
import com.arc_e_tect.familyties.mfa.application.port.inbound.command.HandleRequestCommand;
import com.arc_e_tect.familyties.mfa.application.port.inbound.result.HandleRequestResult;

@DisplayName("Handling a request")
class HandleRequestServiceTest {

    private static final String PATH = "/v1/familiebanden";
    private static final String BODY = "{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";
    private static final List<String> JSON = List.of("application/json");
    private static final HandleRequestCommand COMMAND = new HandleRequestCommand("POST", PATH, Optional.of("bron=web"),
            Map.of("Content-Type", JSON, "Accept", JSON, "X-Session-Id", List.of("4b7e")), BODY);

    private final List<ProxiedRequest> forwarded = new ArrayList<>();

    private HandleRequestResult handle(MicroserviceAnswer answer) {
        return new HandleRequestService(request -> {
            forwarded.add(request);
            return answer;
        }).handle(COMMAND);
    }

    @Nested
    @DisplayName("when the microservice answers")
    class WhenTheMicroserviceAnswers {

        private final HandleRequestResult result = handle(new MicroserviceAnswer.Answered(
                new ProxiedResponse(409, Map.of("Content-Type", JSON, "X-Trace-Id", List.of("a1b2")), "{}")));

        @Test
        @DisplayName("forwards the request's method, path, query and body, with the headers the request allow list admits")
        void forwardsTheRequest() {
            assertEquals(List.of(new ProxiedRequest("POST", PATH, Optional.of("bron=web"), Map.of("Content-Type", JSON, "Accept", JSON), BODY)),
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
        assertEquals(new HandleRequestResult.Unreachable(), handle(new MicroserviceAnswer.Unreachable()));
    }
}
