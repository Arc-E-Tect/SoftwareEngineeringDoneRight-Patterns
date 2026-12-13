package com.arc_e_tect.familyties.mfa.contract;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.springframework.restdocs.webtestclient.WebTestClientRestDocumentation.documentationConfiguration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.client.reactive.JdkClientHttpConnector;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.restdocs.RestDocumentationExtension;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.arc_e_tect.familyties.mfa.FamilyTiesMfaApplication;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.MappingBuilder;

/**
 * The adapter, started on a random port as it is configured to run, which the generated contract tests
 * send their cases to, with the family-ties microservice behind it in WireMock. A case that needs the
 * microservice in some state stubs what it answers; a case the adapter refuses itself never reaches it.
 */
@SpringBootTest(classes = FamilyTiesMfaApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.address=127.0.0.1")
@ExtendWith(RestDocumentationExtension.class)
@Import(RunningAdapter.MicroserviceInWireMock.class)
abstract class RunningAdapter {

    static final String JAN = "3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41";
    static final String MARIE = "9c8b7a6d-5e4f-4d3c-8b2a-1f0e9d8c7b6a";
    static final String PERSON = "{\"id\": \"" + JAN + "\", \"firstName\": \"Jan\", \"lastName\": \"Smit\"}";

    @LocalServerPort
    private int port;

    @Autowired
    private WireMockServer microservice;

    private WebTestClient client;

    @BeforeEach
    void bindTheClient(RestDocumentationContextProvider documentation) {
        microservice.resetAll();
        client = WebTestClient.bindToServer(new JdkClientHttpConnector())
                .baseUrl("http://127.0.0.1:" + port)
                .filter(documentationConfiguration(documentation))
                .build();
    }

    public WebTestClient client() {
        return client;
    }

    /** The microservice answers the request with the status and, as JSON, the body. */
    void microserviceAnswers(MappingBuilder request, int status, String body) {
        microservice.stubFor(request.willReturn(aResponse().withStatus(status).withHeader("Content-Type", "application/json").withBody(body)));
    }

    /** The microservice answers the request with the status and no body. */
    void microserviceAnswers(MappingBuilder request, int status) {
        microservice.stubFor(request.willReturn(aResponse().withStatus(status)));
    }

    /** The microservice's error body, as its exception handler writes it. */
    static String error(String message, String path) {
        return "{\"timestamp\": \"2026-12-13T10:15:30Z\", \"message\": \"" + message + "\", \"path\": \"" + path + "\"}";
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class MicroserviceInWireMock {

        @Bean(destroyMethod = "stop")
        WireMockServer wireMock() {
            WireMockServer microservice = new WireMockServer(options().bindAddress("127.0.0.1").dynamicPort());
            microservice.start();
            return microservice;
        }

        @Bean
        DynamicPropertyRegistrar microserviceBaseUrl(WireMockServer microservice) {
            return properties -> properties.add("familyties.mfa.microservice.base-url", () -> "http://127.0.0.1:" + microservice.port());
        }
    }
}
