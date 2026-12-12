package com.arc_e_tect.familyties.mfa.contract;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

import org.junit.jupiter.api.DisplayName;

import com.arc_e_tect.familyties.mfa.contract.restdocs.ZoekRelatiesContractTests;

/**
 * The generated contract tests of GET /v1/familiebanden/relaties/{soort}/achternamen/{achternaam}, against
 * the running adapter, with the microservice finding the related persons a case names, or answering that
 * it has no persons with the last name.
 */
@DisplayName("The contract of GET /v1/familiebanden/relaties/{soort}/achternamen/{achternaam}")
class ZoekRelatiesContractTest extends RunningAdapter implements ZoekRelatiesContractTests {

    @Override
    public void arrangeState(ContractCase contractCase) {
        String relations = "/v1/familyties/relationships/" + contractCase.request().pathParameters().get(0)
                + "/lastnames/" + contractCase.request().pathParameters().get(1);
        switch (contractCase.id()) {
            case "success-200-required" -> microserviceAnswers(get(urlPathEqualTo(relations)), 200, "[" + PERSON + "]");
            case "not-found" -> microserviceAnswers(get(urlPathEqualTo(relations)), 404, error("No persons found with lastName", relations));
            default -> throw new IllegalArgumentException("No state to arrange for case " + contractCase.id());
        }
    }
}
