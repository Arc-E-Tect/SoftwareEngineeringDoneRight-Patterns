package com.arc_e_tect.familyties.mfa.adapter.outbound.microservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.arc_e_tect.familyties.mfa.application.domain.model.MicroserviceAnswer;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedRequest;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedResponse;

@DisplayName("The microservice's REST client")
class MicroserviceRestClientTest {

    private static final URI BASE_URL = URI.create("http://familyties.test");
    private static final String PATH = "/v1/familiebanden/achternamen/Smit";
    private static final List<String> JSON = List.of("application/json");
    private static final String PERSON = "{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";
    private static final ProxiedRequest FIND = new ProxiedRequest("GET", PATH, Optional.of("pagina=0"), Map.of("Accept", JSON), "");
    private static final ProxiedRequest ADD =
            new ProxiedRequest("POST", "/v1/familiebanden", Optional.empty(), Map.of("Content-Type", JSON, "Accept", JSON), PERSON);

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer microservice = MockRestServiceServer.bindTo(builder).build();
    private final MicroserviceRestClient client = new MicroserviceRestClient(builder.baseUrl(BASE_URL).build());

    @Nested
    @DisplayName("sends")
    class Sends {

        @Test
        @DisplayName("the request's method to its target, under the client's base URL")
        void theMethodToTheTarget() {
            microservice.expect(requestTo(BASE_URL + PATH + "?pagina=0")).andExpect(method(HttpMethod.GET)).andRespond(withSuccess());
            client.forward(FIND);

            microservice.verify();
        }

        @Test
        @DisplayName("the request's headers")
        void theHeaders() {
            microservice.expect(header("Accept", "application/json")).andRespond(withSuccess());
            client.forward(FIND);

            microservice.verify();
        }

        @Test
        @DisplayName("the request's body")
        void theBody() {
            microservice.expect(content().string(PERSON)).andRespond(withSuccess());
            client.forward(ADD);

            microservice.verify();
        }

        @Test
        @DisplayName("no content type for a request without a body")
        void noContentTypeWithoutABody() {
            microservice.expect(headerDoesNotExist("Content-Type")).andRespond(withSuccess());
            client.forward(FIND);

            microservice.verify();
        }
    }

    @Test
    @DisplayName("answers with the microservice's status, headers and body, whatever the status")
    void answersWithTheMicroservicesAnswer() {
        microservice.expect(requestTo(BASE_URL + "/v1/familiebanden"))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON).body("{}"));

        assertEquals(new MicroserviceAnswer.Answered(new ProxiedResponse(409, Map.of("Content-Type", JSON), "{}")), client.forward(ADD));
    }

    @Test
    @DisplayName("answers that the microservice is unreachable when it cannot be reached")
    void answersUnreachable() {
        microservice.expect(requestTo(BASE_URL + PATH + "?pagina=0")).andRespond(withException(new ConnectException("Connection refused")));

        assertEquals(new MicroserviceAnswer.Unreachable(), client.forward(FIND));
    }

    @Test
    @DisplayName("answers that the microservice did not answer in time when it timed out")
    void answersTimedOut() {
        microservice.expect(requestTo(BASE_URL + PATH + "?pagina=0")).andRespond(withException(new HttpTimeoutException("Request cancelled")));

        assertEquals(new MicroserviceAnswer.TimedOut(), client.forward(FIND));
    }

    @Test
    @DisplayName("answers that the microservice is unreachable when no connection was made in time")
    void answersUnreachableWhenConnectingTimesOut() {
        microservice.expect(requestTo(BASE_URL + PATH + "?pagina=0"))
                .andRespond(withException(new HttpConnectTimeoutException("HTTP connect timed out")));

        assertEquals(new MicroserviceAnswer.Unreachable(), client.forward(FIND));
    }
}
