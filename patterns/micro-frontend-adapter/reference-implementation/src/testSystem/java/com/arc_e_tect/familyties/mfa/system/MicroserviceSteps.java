package com.arc_e_tect.familyties.mfa.system;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.any;
import static com.github.tomakehurst.wiremock.client.WireMock.anyRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.jayway.jsonpath.JsonPath;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.http.Fault;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

/** Plays the family-ties microservice, and checks what it is told. */
public class MicroserviceSteps {

    @Autowired
    private WireMockServer microservice;

    @Before
    public void forgetEarlierScenarios() {
        microservice.resetAll();
    }

    /** What the microservice answers with the status: persons for a success, its own error body otherwise. */
    private static ResponseDefinitionBuilder answer(int status) {
        String body = status < 300
                ? "[{\"id\": \"3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41\", \"firstName\": \"Jan\", \"lastName\": \"Smit\"}]"
                : "{\"timestamp\": \"2026-12-13T10:15:30Z\", \"message\": \"The microservice answers " + status + "\", \"path\": \"/v1/familyties/lastnames/Smit\"}";
        return aResponse().withStatus(status).withHeader("Content-Type", "application/json").withBody(body);
    }

    @Given("the microservice answers {int}")
    public void theMicroserviceAnswers(int status) {
        microservice.stubFor(any(anyUrl()).willReturn(answer(status)));
    }

    @Given("the microservice answers {int} with the header {string} set to {string}")
    public void theMicroserviceAnswersWithAHeader(int status, String name, String value) {
        microservice.stubFor(any(anyUrl()).willReturn(answer(status).withHeader(name, value)));
    }

    @Given("the microservice answers {int} with:")
    public void theMicroserviceAnswersWith(int status, String body) {
        microservice.stubFor(any(anyUrl()).willReturn(aResponse().withStatus(status).withHeader("Content-Type", "application/json").withBody(body)));
    }

    @Given("the microservice answers {int} without a body")
    public void theMicroserviceAnswersWithoutABody(int status) {
        microservice.stubFor(any(anyUrl()).willReturn(aResponse().withStatus(status)));
    }

    @Given("the microservice answers too late")
    public void theMicroserviceAnswersTooLate() {
        microservice.stubFor(any(anyUrl()).willReturn(answer(200).withFixedDelay(MicroserviceInWireMock.TIMEOUT_MILLIS * 4)));
    }

    @Given("the microservice cannot be reached")
    public void theMicroserviceCannotBeReached() {
        microservice.stubFor(any(anyUrl()).willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));
    }

    @Then("the microservice is not told the header {string}")
    public void theMicroserviceIsNotToldTheHeader(String name) {
        assertFalse(microservice.findAll(anyRequestedFor(anyUrl())).getFirst().containsHeader(name));
    }

    @Then("the microservice is asked {word} {string}")
    public void theMicroserviceIsAsked(String method, String target) {
        assertEquals(List.of(method + " " + target), microservice.getAllServeEvents().stream()
                .map(event -> event.getRequest().getMethod() + " " + event.getRequest().getUrl())
                .toList());
    }

    @Then("the microservice is sent:")
    public void theMicroserviceIsSent(String body) {
        assertEquals(JsonPath.parse(body).<Object>json(), JsonPath.parse(microservice.findAll(anyRequestedFor(anyUrl())).getFirst().getBodyAsString()).<Object>json());
    }

    @Then("the microservice is not asked anything")
    public void theMicroserviceIsNotAskedAnything() {
        assertEquals(List.of(), microservice.getAllServeEvents());
    }
}
