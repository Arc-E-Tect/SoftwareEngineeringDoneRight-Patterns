package com.arc_e_tect.familyties.mfa.contract;

import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

import org.junit.jupiter.api.DisplayName;

import com.arc_e_tect.familyties.mfa.contract.restdocs.VerwijderPersoonContractTests;

/**
 * The generated contract tests of DELETE /v1/familiebanden/achternamen/{achternaam}, against the running
 * adapter, with the microservice deleting the person a case names, or answering that it has no such person.
 */
@DisplayName("The contract of DELETE /v1/familiebanden/achternamen/{achternaam}")
class VerwijderPersoonContractTest extends RunningAdapter implements VerwijderPersoonContractTests {

    @Override
    public void arrangeState(ContractCase contractCase) {
        String lastNames = "/v1/familyties/lastnames/" + contractCase.request().pathParameters().getFirst();
        switch (contractCase.id()) {
            case "success-204-required" -> microserviceAnswers(delete(urlPathEqualTo(lastNames)), 204);
            case "not-found" -> microserviceAnswers(delete(urlPathEqualTo(lastNames)), 404, error("Person not found", lastNames));
            default -> throw new IllegalArgumentException("No state to arrange for case " + contractCase.id());
        }
    }
}
