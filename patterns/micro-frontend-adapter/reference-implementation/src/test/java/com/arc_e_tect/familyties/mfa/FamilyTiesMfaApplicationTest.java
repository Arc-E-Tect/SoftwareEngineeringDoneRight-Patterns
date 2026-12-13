package com.arc_e_tect.familyties.mfa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

@DisplayName("The family-ties micro-frontend adapter")
class FamilyTiesMfaApplicationTest {

    @Test
    @DisplayName("starts as a Spring Boot application with its arguments")
    void startsAsASpringBootApplication() {
        String[] arguments = {"--server.port=0"};
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            FamilyTiesMfaApplication.main(arguments);

            spring.verify(() -> SpringApplication.run(FamilyTiesMfaApplication.class, arguments));
        }
    }

    @Test
    @DisplayName("can be created, as Spring does with its configuration")
    void canBeCreated() {
        assertNotNull(new FamilyTiesMfaApplication());
    }
}
