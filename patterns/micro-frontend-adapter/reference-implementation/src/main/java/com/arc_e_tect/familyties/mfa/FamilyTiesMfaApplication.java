package com.arc_e_tect.familyties.mfa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** The adapter between the family-ties micro-frontend and the family-ties microservice. */
@SpringBootApplication
@ConfigurationPropertiesScan
public class FamilyTiesMfaApplication {

    public static void main(String[] args) {
        SpringApplication.run(FamilyTiesMfaApplication.class, args);
    }
}
