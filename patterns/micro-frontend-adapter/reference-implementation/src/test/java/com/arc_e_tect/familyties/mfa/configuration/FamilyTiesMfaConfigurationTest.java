package com.arc_e_tect.familyties.mfa.configuration;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.URI;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.FamilyTiesTranslator;
import com.arc_e_tect.familyties.mfa.application.domain.model.MicroserviceAnswer;
import com.arc_e_tect.familyties.mfa.application.domain.service.HandleRequestService;

import tools.jackson.databind.json.JsonMapper;

@DisplayName("The adapter's configuration")
class FamilyTiesMfaConfigurationTest {

    private static final String BASE_URL = "http://familyties.test";

    private final FamilyTiesMfaConfiguration configuration = new FamilyTiesMfaConfiguration();

    @Test
    @DisplayName("handles requests with the domain service")
    void handlesRequestsWithTheDomainService() {
        assertInstanceOf(HandleRequestService.class, configuration.handleRequestUseCase(
                request -> new MicroserviceAnswer.Unreachable(), List.of(), new FamilyTiesTranslator(JsonMapper.builder().build())));
    }

    @Nested
    @DisplayName("builds the microservice's RestClient, which")
    class TheMicroservicesRestClient {

        private final RestClient.Builder builder = RestClient.builder();
        private final MockRestServiceServer microservice = MockRestServiceServer.bindTo(builder).build();
        private final RestClient client = configuration.restClient(builder, new MicroserviceProperties(URI.create(BASE_URL)));

        @Test
        @DisplayName("calls the microservice at the configured base URL")
        void callsTheConfiguredBaseUrl() {
            microservice.expect(requestTo(BASE_URL + "/v1/familiebanden/achternamen/Smit?pagina=0")).andRespond(withSuccess());
            client.get().uri("/v1/familiebanden/achternamen/Smit?pagina=0").retrieve().toBodilessEntity();

            microservice.verify();
        }

        @Test
        @DisplayName("leaves an encoded path as it is")
        void leavesAnEncodedPathAsItIs() {
            microservice.expect(requestTo(BASE_URL + "/v1/familiebanden/achternamen/van%20Dijk")).andRespond(withSuccess());
            client.get().uri("/v1/familiebanden/achternamen/van%20Dijk").retrieve().toBodilessEntity();

            microservice.verify();
        }
    }
}
