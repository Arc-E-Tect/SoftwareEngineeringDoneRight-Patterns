package com.arc_e_tect.familyties.mfa.contract;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

import org.junit.jupiter.api.DisplayName;

import com.arc_e_tect.familyties.mfa.contract.restdocs.ZoekPersonenOpAchternaamContractTests;

/**
 * The generated contract tests of GET /v1/familiebanden/achternamen/{achternaam}, against the running
 * adapter, with the microservice finding the persons a case names, or answering, as it does, that it
 * finds none without a body.
 */
@DisplayName("The contract of GET /v1/familiebanden/achternamen/{achternaam}")
class ZoekPersonenOpAchternaamContractTest extends RunningAdapter implements ZoekPersonenOpAchternaamContractTests {

    @Override
    public void arrangeState(ContractCase contractCase) {
        String lastNames = "/v1/familyties/lastnames/" + contractCase.request().pathParameters().getFirst();
        switch (contractCase.id()) {
            case "success-200-required", "success-200-full" -> microserviceAnswers(get(urlPathEqualTo(lastNames)), 200, "[" + PERSON + "]");
            case "not-found" -> microserviceAnswers(get(urlPathEqualTo(lastNames)), 404);
            default -> throw new IllegalArgumentException("No state to arrange for case " + contractCase.id());
        }
    }
}
