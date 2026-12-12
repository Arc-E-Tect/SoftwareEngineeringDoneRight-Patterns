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

    private HttpRequest.Builder personsCalled(String lastName) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/v1/familiebanden/achternamen/" + lastName))
                .header("Accept", "application/json, application/problem+json")
                .GET();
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

    @Then("the answer is {int}")
    public void theAnswerIs(int status) {
        assertEquals(status, response.statusCode(), response.body());
    }

    @Then("the answer does not carry the header {string}")
    public void theAnswerDoesNotCarryTheHeader(String name) {
        assertEquals(Optional.empty(), response.headers().firstValue(name));
    }

    @Then("the answer is the problem {string}")
    public void theAnswerIsTheProblem(String type) {
        assertEquals(type, JsonPath.read(response.body(), "$.type"), response.body());
    }
}
