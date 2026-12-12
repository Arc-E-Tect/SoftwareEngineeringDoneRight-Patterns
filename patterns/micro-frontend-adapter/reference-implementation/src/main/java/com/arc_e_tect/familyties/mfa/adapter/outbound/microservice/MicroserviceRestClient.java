package com.arc_e_tect.familyties.mfa.adapter.outbound.microservice;

import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import com.arc_e_tect.familyties.mfa.application.domain.model.MicroserviceAnswer;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedRequest;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedResponse;
import com.arc_e_tect.familyties.mfa.application.port.outbound.Microservice;

/**
 * The microservice, called over HTTP with Spring's {@code RestClient}, which the configuration builds
 * with the microservice's base URL.
 *
 * <p>Every status the microservice answers is an answer, not an exception: the client reads the
 * response as it is. Only a microservice that does not answer in time, that cannot be reached, or that
 * does not answer HTTP, makes the request end otherwise. A connection that is not made in time is one
 * that cannot be reached; the JDK's HTTP client tells it apart from an answer that does not come in time.
 */
@Component
public class MicroserviceRestClient implements Microservice {

    private final RestClient client;

    public MicroserviceRestClient(RestClient client) {
        this.client = Objects.requireNonNull(client, "client");
    }

    @Override
    public MicroserviceAnswer forward(ProxiedRequest request) {
        RestClient.RequestBodySpec call = client.method(HttpMethod.valueOf(request.method()))
                .uri(request.target())
                .headers(headers -> request.headers().forEach(headers::addAll));
        if (!request.body().isEmpty()) {
            call.body(request.body());
        }
        try {
            return call.exchange((sent, response) -> new MicroserviceAnswer.Answered(new ProxiedResponse(
                    response.getStatusCode().value(),
                    headersOf(response.getHeaders()),
                    new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8))));
        } catch (ResourceAccessException failed) {
            return failed.getCause() instanceof HttpTimeoutException && !(failed.getCause() instanceof HttpConnectTimeoutException)
                    ? new MicroserviceAnswer.TimedOut()
                    : new MicroserviceAnswer.Unreachable();
        }
    }

    private static Map<String, List<String>> headersOf(HttpHeaders headers) {
        Map<String, List<String>> copy = new LinkedHashMap<>();
        headers.forEach(copy::put);
        return copy;
    }
}
