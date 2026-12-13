package com.arc_e_tect.familyties.mfa.contract;

import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

import org.junit.jupiter.api.DisplayName;

import com.arc_e_tect.familyties.mfa.contract.restdocs.VoegPersoonToeContractTests;

/** The generated contract tests of POST /v1/familiebanden, against the running adapter, with the microservice adding the person. */
@DisplayName("The contract of POST /v1/familiebanden")
class VoegPersoonToeContractTest extends RunningAdapter implements VoegPersoonToeContractTests {

    @Override
    public void arrangeState(ContractCase contractCase) {
        switch (contractCase.id()) {
            case "success-201-required" -> microserviceAnswers(post(urlEqualTo("/v1/familyties")), 201, PERSON);
            default -> throw new IllegalArgumentException("No state to arrange for case " + contractCase.id());
        }
    }
}
