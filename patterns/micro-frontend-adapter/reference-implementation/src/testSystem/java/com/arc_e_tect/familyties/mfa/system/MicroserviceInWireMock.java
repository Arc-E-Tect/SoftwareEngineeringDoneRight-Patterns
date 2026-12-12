package com.arc_e_tect.familyties.mfa.system;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;

import com.github.tomakehurst.wiremock.WireMockServer;

/** The family-ties microservice, played by WireMock as each scenario states, at the base URL the adapter calls. */
@TestConfiguration(proxyBeanMethods = false)
public class MicroserviceInWireMock {

    @Bean(destroyMethod = "stop")
    WireMockServer wireMock() {
        WireMockServer microservice = new WireMockServer(options().dynamicPort());
        microservice.start();
        return microservice;
    }

    @Bean
    DynamicPropertyRegistrar microserviceBaseUrl(WireMockServer microservice) {
        return properties -> properties.add("familyties.mfa.microservice.base-url", microservice::baseUrl);
    }
}
