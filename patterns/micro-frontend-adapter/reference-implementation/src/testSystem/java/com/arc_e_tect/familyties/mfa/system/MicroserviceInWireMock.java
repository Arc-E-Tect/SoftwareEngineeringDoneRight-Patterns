package com.arc_e_tect.familyties.mfa.system;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;

import com.github.tomakehurst.wiremock.WireMockServer;

/**
 * The family-ties microservice, played by WireMock as each scenario states, at the base URL the adapter calls;
 * the adapter waits for it only briefly, so that a scenario about a late answer runs quickly.
 */
@TestConfiguration(proxyBeanMethods = false)
public class MicroserviceInWireMock {

    /** How long the adapter waits for the microservice's answer, in the system tests: long enough for a busy build machine. */
    static final int TIMEOUT_MILLIS = 2000;

    @Bean(destroyMethod = "stop")
    WireMockServer wireMock() {
        WireMockServer microservice = new WireMockServer(options().bindAddress("127.0.0.1").dynamicPort());
        microservice.start();
        return microservice;
    }

    @Bean
    DynamicPropertyRegistrar microserviceBaseUrl(WireMockServer microservice) {
        return properties -> {
            properties.add("familyties.mfa.microservice.base-url", () -> "http://127.0.0.1:" + microservice.port());
            properties.add("familyties.mfa.microservice.connect-timeout", () -> "1s");
            properties.add("familyties.mfa.microservice.timeout", () -> TIMEOUT_MILLIS + "ms");
        };
    }
}
