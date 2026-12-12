package com.arc_e_tect.familyties.mfa.contract;

import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

import org.junit.jupiter.api.DisplayName;

import com.arc_e_tect.familyties.mfa.contract.restdocs.VoegRelatieToeContractTests;

/** The generated contract tests of POST /v1/familiebanden/relaties, against the running adapter, with the microservice adding the relationship. */
@DisplayName("The contract of POST /v1/familiebanden/relaties")
class VoegRelatieToeContractTest extends RunningAdapter implements VoegRelatieToeContractTests {

    private static final String RELATIONSHIP = "{\"id\": \"7a1b2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d\", \"fromPersonId\": \"" + JAN
            + "\", \"toPersonId\": \"" + MARIE + "\", \"type\": \"PARENT\"}";

    @Override
    public void arrangeState(ContractCase contractCase) {
        switch (contractCase.id()) {
            case "success-201-required" -> microserviceAnswers(post(urlEqualTo("/v1/familyties/relationships")), 201, RELATIONSHIP);
            default -> throw new IllegalArgumentException("No state to arrange for case " + contractCase.id());
        }
    }
}
