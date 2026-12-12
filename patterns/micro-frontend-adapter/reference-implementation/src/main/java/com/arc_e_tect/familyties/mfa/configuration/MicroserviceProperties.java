package com.arc_e_tect.familyties.mfa.configuration;

import java.net.URI;
import java.util.Objects;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The settings of the microservice behind the adapter: the base URL its paths are under, without a trailing slash. */
@ConfigurationProperties("familyties.mfa.microservice")
public record MicroserviceProperties(URI baseUrl) {

    public MicroserviceProperties {
        Objects.requireNonNull(baseUrl, "baseUrl");
    }
}
