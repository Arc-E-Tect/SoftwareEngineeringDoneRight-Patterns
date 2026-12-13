package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/** A response as the microservice answered it: its status, its headers and its body, as text. */
public record ProxiedResponse(int status, Map<String, List<String>> headers, String body) {

    public ProxiedResponse {
        headers = Headers.copyOf(headers);
        Objects.requireNonNull(body, "body");
    }
}
