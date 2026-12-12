package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A request as the adapter forwards it to the microservice.
 *
 * <p>The path and the query are as the micro-frontend sent them, still encoded. The body is text:
 * every operation of the contract exchanges JSON, which is UTF-8; a request without a body has an
 * empty one.
 */
public record ProxiedRequest(String method, String path, Optional<String> query, Map<String, List<String>> headers, String body) {

    public ProxiedRequest {
        Objects.requireNonNull(method, "method");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(query, "query");
        headers = Headers.copyOf(headers);
        Objects.requireNonNull(body, "body");
    }

    /** What the request asks for: its path, followed by its query, if it has one. */
    public String target() {
        return path + query.map(value -> "?" + value).orElse("");
    }
}
