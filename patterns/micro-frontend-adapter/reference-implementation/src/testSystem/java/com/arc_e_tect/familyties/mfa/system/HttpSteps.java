package com.arc_e_tect.familyties.mfa.system;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

import org.springframework.boot.test.web.server.LocalServerPort;

import com.jayway.jsonpath.JsonPath;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Plays the micro-frontend: sends requests to the running adapter over HTTP, and checks what it answers. */
public class HttpSteps {

    private final HttpClient http = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    private HttpResponse<String> response;

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Accept", "application/json, application/problem+json");
    }

    private HttpRequest.Builder personsCalled(String lastName) {
        return request("/v1/familiebanden/achternamen/" + lastName).GET();
    }

    private HttpRequest.Builder posting(String path, String body) {
        return request(path).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body));
    }

    private void send(HttpRequest request) throws IOException, InterruptedException {
        response = http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @When("the micro-frontend asks for the persons called {string}")
    public void theMicroFrontendAsksForThePersonsCalled(String lastName) throws IOException, InterruptedException {
        send(personsCalled(lastName).build());
    }

    @When("the micro-frontend asks for the persons called {string}, with the header {string} set to {string}")
    public void theMicroFrontendAsksWithAHeader(String lastName, String name, String value) throws IOException, InterruptedException {
        send(personsCalled(lastName).header(name, value).build());
    }

    @When("the micro-frontend sends {word} {string}")
    public void theMicroFrontendSends(String method, String path) throws IOException, InterruptedException {
        send(request(path).method(method, HttpRequest.BodyPublishers.noBody()).build());
    }

    @When("the micro-frontend adds the person {string} {string}")
    public void theMicroFrontendAddsThePerson(String firstName, String lastName) throws IOException, InterruptedException {
        send(posting("/v1/familiebanden", "{\"voornaam\": \"%s\", \"achternaam\": \"%s\"}".formatted(firstName, lastName)).build());
    }

    @When("the micro-frontend adds that {string} {string} is a {string} of {string} {string}")
    public void theMicroFrontendAddsARelationship(String fromFirstName, String fromLastName, String type, String toFirstName, String toLastName)
            throws IOException, InterruptedException {
        send(posting("/v1/familiebanden/relaties",
                "{\"vanVoornaam\": \"%s\", \"vanAchternaam\": \"%s\", \"naarVoornaam\": \"%s\", \"naarAchternaam\": \"%s\", \"soort\": \"%s\"}"
                        .formatted(fromFirstName, fromLastName, toFirstName, toLastName, type)).build());
    }

    @Then("the answer is {int}")
    public void theAnswerIs(int status) {
        assertEquals(status, response.statusCode(), response.body());
    }

    @Then("the answer does not carry the header {string}")
    public void theAnswerDoesNotCarryTheHeader(String name) {
        assertEquals(Optional.empty(), response.headers().firstValue(name));
    }

    @Then("the answer allows {string}")
    public void theAnswerAllows(String methods) {
        assertEquals(Optional.of(methods), response.headers().firstValue("Allow"));
    }

    @Then("the answer is the problem {string}")
    public void theAnswerIsTheProblem(String type) {
        assertEquals(type, JsonPath.read(response.body(), "$.type"), response.body());
    }
}
