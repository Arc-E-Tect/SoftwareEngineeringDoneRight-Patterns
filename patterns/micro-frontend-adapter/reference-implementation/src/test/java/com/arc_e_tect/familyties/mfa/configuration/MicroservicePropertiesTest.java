package com.arc_e_tect.familyties.mfa.configuration;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("The settings of the microservice")
class MicroservicePropertiesTest {

    @Test
    @DisplayName("refuse to go without the microservice's base URL")
    void refuseWithoutABaseUrl() {
        assertThrows(NullPointerException.class, () -> new MicroserviceProperties(null));
    }
}
