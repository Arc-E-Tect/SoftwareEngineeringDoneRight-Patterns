package com.arc_e_tect.familyties.mfa.configuration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("The settings of the microservice")
class MicroservicePropertiesTest {

    private static final URI BASE_URL = URI.create("http://familyties.test");

    @Test
    @DisplayName("refuse to go without the microservice's base URL")
    void refuseWithoutABaseUrl() {
        assertThrows(NullPointerException.class, () -> new MicroserviceProperties(null, Duration.ofSeconds(1), Duration.ofSeconds(5)));
    }

    @Test
    @DisplayName("refuse to go without a time to connect in")
    void refuseWithoutAConnectTimeout() {
        assertThrows(NullPointerException.class, () -> new MicroserviceProperties(BASE_URL, null, Duration.ofSeconds(5)));
    }

    @Test
    @DisplayName("refuse to go without a time to answer in")
    void refuseWithoutATimeout() {
        assertThrows(NullPointerException.class, () -> new MicroserviceProperties(BASE_URL, Duration.ofSeconds(1), null));
    }

    @Test
    @DisplayName("refuse a time to connect in that is not shorter than the time to answer in, which includes connecting")
    void refuseAConnectTimeoutAsLongAsTheTimeout() {
        assertThrows(IllegalArgumentException.class, () -> new MicroserviceProperties(BASE_URL, Duration.ofSeconds(5), Duration.ofSeconds(5)));
    }

    @Test
    @DisplayName("take a time to connect in that is shorter than the time to answer in")
    void takeAShorterConnectTimeout() {
        assertDoesNotThrow(() -> new MicroserviceProperties(BASE_URL, Duration.ofMillis(4999), Duration.ofSeconds(5)));
    }
}
