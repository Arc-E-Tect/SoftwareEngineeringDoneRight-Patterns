package com.arc_e_tect.familyties.mfa;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.any;
import static com.github.tomakehurst.wiremock.client.WireMock.anyRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import com.arc_e_tect.familyties.mfa.adapter.outbound.microservice.MicroserviceRestClient;
import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.FamilyTiesContractValidator;
import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.FamilyTiesTranslator;
import com.arc_e_tect.familyties.mfa.application.domain.model.FamilyTiesRoutes;
import com.arc_e_tect.familyties.mfa.application.domain.service.HandleRequestService;
import com.arc_e_tect.familyties.mfa.application.port.inbound.HandleRequestUseCase;
import com.arc_e_tect.familyties.mfa.application.port.inbound.command.HandleRequestCommand;
import com.arc_e_tect.familyties.mfa.application.port.inbound.result.HandleRequestResult;
import com.arc_e_tect.familyties.mfa.configuration.FamilyTiesMfaConfiguration;
import com.arc_e_tect.familyties.mfa.configuration.MicroserviceProperties;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.http.Fault;

import tools.jackson.databind.json.JsonMapper;

/**
 * Handling a request as one component: the domain service with the family-ties routes, the family-ties
 * contract validator and translator, and the microservice's REST client, with the RestClient the configuration builds for it,
 * against a microservice in WireMock.
 */
@DisplayName("Handling a request, against a microservice in WireMock")
class HandleRequestComponentTest {

    private static final String PERSONS = "/v1/familiebanden/achternamen/Smit";
    private static final List<String> JSON = List.of("application/json");
    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();
    /** Short enough for a test about a late answer to run quickly, long enough for a busy build machine to answer in time. */
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(1);
    private static final Duration TIMEOUT = Duration.ofSeconds(2);
    private static final String JAN = "3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41";
    private static final String PERSON = "{\"firstName\": \"Jan\", \"lastName\": \"Smit\"}";
    private static final String PERSOON = "{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";
    private static final String CREATED_PERSON = "{\"id\": \"" + JAN + "\", \"firstName\": \"Jan\", \"lastName\": \"Smit\"}";
    private static final String CREATED_PERSOON = "{\"id\": \"" + JAN + "\", \"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";
    private static final String NOT_FOUND = "{\"timestamp\": \"2026-12-13T10:15:30Z\", \"message\": \"No persons with last name: Smit\", \"path\": \"/v1/familyties/lastnames/Smit\"}";

    /** On 127.0.0.1 only, and called there, so that no server of a test running beside it can answer in its place. */
    private final WireMockServer microservice = new WireMockServer(options().bindAddress("127.0.0.1").dynamicPort());
    private HandleRequestUseCase useCase;

    @BeforeEach
    void startTheMicroservice() {
        microservice.start();
        useCase = handlingWith(URI.create("http://127.0.0.1:" + microservice.port()));
    }

    /** The use case, calling the microservice at the base URL within short times to connect and answer in. */
    private static HandleRequestUseCase handlingWith(URI baseUrl) {
        return new HandleRequestService(
                new MicroserviceRestClient(new FamilyTiesMfaConfiguration().restClient(
                        RestClient.builder(), new MicroserviceProperties(baseUrl, CONNECT_TIMEOUT, TIMEOUT))),
                FamilyTiesRoutes.ROUTES,
                List.of(new FamilyTiesContractValidator(JSON_MAPPER)), new FamilyTiesTranslator(JSON_MAPPER));
    }

    @AfterEach
    void stopTheMicroservice() {
        microservice.stop();
    }

    private HandleRequestResult addAPerson(String body) {
        return useCase.handle(new HandleRequestCommand("POST", "/v1/familiebanden", Optional.empty(), Map.of("Content-Type", JSON, "Accept", JSON), body));
    }

    private HandleRequestResult findTheSmiths() {
        return useCase.handle(new HandleRequestCommand("GET", PERSONS, Optional.of("pagina=0"),
                Map.of("Accept", JSON, "X-Session-Id", List.of("4b7e")), ""));
    }

    /** The answer, with its body as a JSON tree, so that the comparison ignores the layout. */
    private static HandleRequestResult inTrees(HandleRequestResult result) {
        return result instanceof HandleRequestResult.Answered(var status, var headers, var body)
                ? new HandleRequestResult.Answered(status, headers, JSON_MAPPER.readTree(body).toString())
                : result;
    }

    @Test
    @DisplayName("answers with what the microservice answers to the routed request, query included, translated")
    void answersToAQuery() {
        microservice.stubFor(get(urlEqualTo("/v1/familyties/lastnames/Smit?page=0"))
                .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json").withBody("[" + CREATED_PERSON + "]")));

        assertEquals(inTrees(new HandleRequestResult.Answered(200, Map.of("Content-Type", JSON), "[" + CREATED_PERSOON + "]")), inTrees(findTheSmiths()));
    }

    @Test
    @DisplayName("answers that the microservice failed, with its status and its message")
    void answersWithAnError() {
        microservice.stubFor(any(anyUrl())
                .willReturn(aResponse().withStatus(404).withHeader("Content-Type", "application/json").withBody(NOT_FOUND)));

        assertEquals(new HandleRequestResult.Failed(404, "No persons with last name: Smit"), findTheSmiths());
    }

    @Test
    @DisplayName("answers that the microservice failed, without its message, for a server error")
    void hidesAServerError() {
        microservice.stubFor(any(anyUrl())
                .willReturn(aResponse().withStatus(500).withHeader("Content-Type", "application/json").withBody(NOT_FOUND)));

        assertEquals(new HandleRequestResult.Failed(500, "An unexpected error occurred while processing the request."), findTheSmiths());
    }

    @Test
    @DisplayName("answers that the microservice's answer is untranslatable when it breaks the microservice's contract")
    void answersUntranslatable() {
        microservice.stubFor(any(anyUrl())
                .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json").withBody("[" + PERSON + "]")));

        assertEquals(new HandleRequestResult.Untranslatable(), findTheSmiths());
    }

    @Test
    @DisplayName("forwards an encoded path as the micro-frontend sent it")
    void forwardsAnEncodedPath() {
        microservice.stubFor(get(urlEqualTo("/v1/familyties/lastnames/van%20Dijk")).willReturn(aResponse().withStatus(200).withBody("[]")));

        assertEquals(new HandleRequestResult.Answered(200, Map.of(), "[]"),
                useCase.handle(new HandleRequestCommand("GET", "/v1/familiebanden/achternamen/van%20Dijk", Optional.empty(), Map.of(), "")));
    }

    @Test
    @DisplayName("sends the request's body, translated, and answers with the microservice's, translated")
    void sendsTheBody() {
        microservice.stubFor(post(urlEqualTo("/v1/familyties")).withRequestBody(equalToJson(PERSON))
                .willReturn(aResponse().withStatus(201).withHeader("Content-Type", "application/json").withBody(CREATED_PERSON)));

        assertEquals(inTrees(new HandleRequestResult.Answered(201, Map.of("Content-Type", JSON), CREATED_PERSOON)), inTrees(addAPerson(PERSOON)));
    }

    @Test
    @DisplayName("does not tell the microservice a header the contract does not declare")
    void keepsARequestHeaderFromTheMicroservice() {
        microservice.stubFor(any(anyUrl()).willReturn(aResponse().withStatus(200).withBody("[]")));
        findTheSmiths();

        assertFalse(microservice.findAll(anyRequestedFor(anyUrl())).getFirst().containsHeader("X-Session-Id"));
    }

    @Test
    @DisplayName("does not answer with a header the contract does not declare")
    void keepsAResponseHeaderFromTheMicroFrontend() {
        microservice.stubFor(any(anyUrl()).willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "application/json").withHeader("X-Trace-Id", "a1b2").withBody("[]")));

        assertEquals(Map.of("Content-Type", JSON), ((HandleRequestResult.Answered) findTheSmiths()).headers());
    }

    @Test
    @DisplayName("answers that the microservice is unreachable when its connection fails")
    void answersUnreachable() {
        microservice.stubFor(any(anyUrl()).willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

        assertEquals(new HandleRequestResult.Unreachable(), findTheSmiths());
    }

    @Test
    @DisplayName("answers that the microservice did not answer in time when its answer comes too late")
    void answersTimedOut() {
        microservice.stubFor(any(anyUrl()).willReturn(aResponse().withStatus(200).withFixedDelay((int) TIMEOUT.multipliedBy(4).toMillis()).withBody("[]")));

        assertEquals(new HandleRequestResult.TimedOut(), findTheSmiths());
    }

    @Test
    @DisplayName("answers that the microservice is unreachable when no connection is made in time")
    void answersUnreachableWhenConnectingTimesOut() {
        // 192.0.2.1 is reserved for documentation (RFC 5737): nothing answers there, so connecting either hangs or fails at once.
        assertEquals(new HandleRequestResult.Unreachable(), handlingWith(URI.create("http://192.0.2.1:8081"))
                .handle(new HandleRequestCommand("GET", PERSONS, Optional.empty(), Map.of(), "")));
    }

    @Test
    @DisplayName("answers that there is no such operation for a path the contract does not have")
    void answersNotFound() {
        assertEquals(new HandleRequestResult.NotFound(),
                useCase.handle(new HandleRequestCommand("GET", "/v1/familiebanden/onbekend", Optional.empty(), Map.of(), "")));
    }

    @Test
    @DisplayName("does not ask the microservice about a path the contract does not have")
    void doesNotAskAboutAnUnknownPath() {
        useCase.handle(new HandleRequestCommand("GET", "/v1/familiebanden/onbekend", Optional.empty(), Map.of(), ""));

        assertEquals(List.of(), microservice.getAllServeEvents());
    }

    @Test
    @DisplayName("answers how a request breaks the contract")
    void answersInvalid() {
        assertEquals(new HandleRequestResult.Invalid("The request does not match the contract.",
                List.of(new HandleRequestResult.Invalid.Error("is not a member the contract declares", "/firstName"))), addAPerson(PERSON));
    }

    @Test
    @DisplayName("does not ask the microservice about a request that breaks the contract")
    void doesNotAskAboutAnInvalidRequest() {
        useCase.handle(new HandleRequestCommand("GET", PERSONS, Optional.of("grootte=51"), Map.of(), ""));

        assertEquals(List.of(), microservice.getAllServeEvents());
    }

    @Test
    @DisplayName("answers that a request whose Accept admits neither JSON nor Problem Details is not acceptable")
    void answersNotAcceptable() {
        assertEquals(new HandleRequestResult.NotAcceptable(),
                useCase.handle(new HandleRequestCommand("GET", PERSONS, Optional.empty(), Map.of("Accept", List.of("text/html")), "")));
    }

    @Test
    @DisplayName("answers that a body that is not JSON has an unsupported media type")
    void answersUnsupportedMediaType() {
        assertEquals(new HandleRequestResult.UnsupportedMediaType(), useCase.handle(
                new HandleRequestCommand("POST", "/v1/familiebanden", Optional.empty(), Map.of("Content-Type", List.of("text/plain")), PERSOON)));
    }
}
