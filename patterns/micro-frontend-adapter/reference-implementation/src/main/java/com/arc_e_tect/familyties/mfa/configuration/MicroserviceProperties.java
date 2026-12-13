package com.arc_e_tect.familyties.mfa.configuration;

import java.net.URI;
import java.time.Duration;
import java.util.Objects;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * The settings of the microservice behind the adapter: the base URL its paths are under, without a
 * trailing slash; how long the adapter waits to connect to it; and how long it waits for its answer,
 * connecting included. The time to connect in is the shorter, so that a microservice that cannot be
 * reached is always told apart from one that does not answer in time.
 */
@ConfigurationProperties("familyties.mfa.microservice")
public record MicroserviceProperties(URI baseUrl, Duration connectTimeout, Duration timeout) {

    public MicroserviceProperties {
        Objects.requireNonNull(baseUrl, "baseUrl");
        Objects.requireNonNull(connectTimeout, "connectTimeout");
        Objects.requireNonNull(timeout, "timeout");
        if (connectTimeout.compareTo(timeout) >= 0) {
            throw new IllegalArgumentException("The time to connect in, " + connectTimeout + ", is not shorter than the time to answer in, " + timeout);
        }
    }
}
