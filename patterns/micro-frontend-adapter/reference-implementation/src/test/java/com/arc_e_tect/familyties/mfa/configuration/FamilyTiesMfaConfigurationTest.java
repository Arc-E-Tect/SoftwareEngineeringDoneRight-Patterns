package com.arc_e_tect.familyties.mfa.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.FamilyTiesTranslator;
import com.arc_e_tect.familyties.mfa.application.domain.model.MicroserviceAnswer;
import com.arc_e_tect.familyties.mfa.application.domain.service.HandleRequestService;
import com.sun.net.httpserver.HttpServer;

import tools.jackson.databind.json.JsonMapper;

@DisplayName("The adapter's configuration")
class FamilyTiesMfaConfigurationTest {

    private static final Duration CONNECT_TIMEOUT = Duration.ofMillis(100);
    private static final Duration TIMEOUT = Duration.ofMillis(300);

    private final FamilyTiesMfaConfiguration configuration = new FamilyTiesMfaConfiguration();

    @Test
    @DisplayName("handles requests with the domain service")
    void handlesRequestsWithTheDomainService() {
        assertInstanceOf(HandleRequestService.class, configuration.handleRequestUseCase(
                request -> new MicroserviceAnswer.Unreachable(), List.of(), new FamilyTiesTranslator(JsonMapper.builder().build())));
    }

    @Test
    @DisplayName("connects to the microservice within the configured time")
    void connectsWithinTheConfiguredTime() {
        assertEquals(Optional.of(CONNECT_TIMEOUT),
                FamilyTiesMfaConfiguration.httpClient(new MicroserviceProperties(URI.create("http://familyties.test"), CONNECT_TIMEOUT, TIMEOUT))
                        .connectTimeout());
    }

    @Nested
    @DisplayName("builds the microservice's RestClient, which, against a microservice on this machine,")
    class TheMicroservicesRestClient {

        /** What the microservice was asked: each request's path and query, as they arrived. */
        private final List<String> asked = new ArrayList<>();
        private HttpServer microservice;
        private RestClient client;
        /** How long the microservice takes to answer; set before the request, read on the server's thread. */
        private volatile long delay;

        @BeforeEach
        void startTheMicroservice() throws IOException {
            // On 127.0.0.1 only, and called there, so that no server of a test running beside it can answer in its place.
            microservice = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            microservice.createContext("/", exchange -> {
                asked.add(exchange.getRequestURI().getRawPath() + "?" + exchange.getRequestURI().getRawQuery());
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
            });
            microservice.start();
            URI baseUrl = URI.create("http://127.0.0.1:" + microservice.getAddress().getPort());
            client = configuration.restClient(RestClient.builder(), new MicroserviceProperties(baseUrl, CONNECT_TIMEOUT, TIMEOUT));
        }

        @AfterEach
        void stopTheMicroservice() {
            microservice.stop(0);
        }

        @Test
        @DisplayName("calls the microservice at the configured base URL")
        void callsTheConfiguredBaseUrl() {
            client.get().uri("/v1/familyties/lastnames/Smit?page=0").retrieve().toBodilessEntity();

            assertEquals(List.of("/v1/familyties/lastnames/Smit?page=0"), asked);
        }

        @Test
        @DisplayName("leaves an encoded path as it is")
        void leavesAnEncodedPathAsItIs() {
            client.get().uri("/v1/familyties/lastnames/van%20Dijk?page=0").retrieve().toBodilessEntity();

            assertEquals(List.of("/v1/familyties/lastnames/van%20Dijk?page=0"), asked);
        }

        @Test
        @DisplayName("gives up on an answer that does not come within the configured time")
        void givesUpOnALateAnswer() {
            delay = TIMEOUT.multipliedBy(5).toMillis();

            assertThrows(ResourceAccessException.class, () -> client.get().uri("/v1/familyties/lastnames/Smit").retrieve().toBodilessEntity());
        }
    }
}
