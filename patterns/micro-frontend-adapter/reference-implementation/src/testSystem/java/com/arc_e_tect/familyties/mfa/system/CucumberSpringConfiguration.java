package com.arc_e_tect.familyties.mfa.system;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.arc_e_tect.familyties.mfa.FamilyTiesMfaApplication;

import io.cucumber.spring.CucumberContextConfiguration;

/** The adapter, started once on a random port, in front of a microservice in WireMock. */
@CucumberContextConfiguration
@SpringBootTest(classes = FamilyTiesMfaApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.address=127.0.0.1")
@Import(MicroserviceInWireMock.class)
public class CucumberSpringConfiguration {
}
