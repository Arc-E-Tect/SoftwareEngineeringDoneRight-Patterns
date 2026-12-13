package com.arc_e_tect.familyties.mfa.application.port.inbound.command;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.arc_e_tect.familyties.mfa.application.domain.model.Headers;

/**
 * The input of {@code HandleRequestUseCase}: a request as the micro-frontend sent it, with all its
 * headers; which of them cross the adapter is for the use case to decide.
 *
 * <p>The path and the query are still encoded. A request without a body has an empty one.
 */
public record HandleRequestCommand(String method, String path, Optional<String> query, Map<String, List<String>> headers, String body) {

    public HandleRequestCommand {
        Objects.requireNonNull(method, "method");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(query, "query");
        headers = Headers.copyOf(headers);
        Objects.requireNonNull(body, "body");
    }
}
