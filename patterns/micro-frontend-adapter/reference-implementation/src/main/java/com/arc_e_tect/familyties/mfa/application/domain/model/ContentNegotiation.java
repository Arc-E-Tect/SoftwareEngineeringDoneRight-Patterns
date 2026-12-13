package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Checks the media types of a request against the contract, which has every operation take and answer
 * JSON, and answer problems as Problem Details: a body must be {@code application/json}, and
 * {@code Accept}, if the request has it, must admit JSON or Problem Details.
 */
public final class ContentNegotiation {

    private static final Set<String> ANSWERABLE = Set.of("application/json", "application/problem+json", "application/*", "*/*");

    private ContentNegotiation() {
    }

    /** Whether the request's media types keep the contract; an unsupported body is found before an unacceptable answer. */
    public static Validation check(Map<String, List<String>> headers, String body) {
        if (!body.isEmpty() && valuesOf(headers, "Content-Type").limit(1).map(ContentNegotiation::baseType).noneMatch("application/json"::equals)) {
            return new Validation.UnsupportedMediaType();
        }
        List<String> accepted = valuesOf(headers, "Accept")
                .flatMap(value -> Arrays.stream(value.split(",")))
                .map(ContentNegotiation::baseType)
                .toList();
        return accepted.isEmpty() || accepted.stream().anyMatch(ANSWERABLE::contains) ? new Validation.Valid() : new Validation.NotAcceptable();
    }

    private static Stream<String> valuesOf(Map<String, List<String>> headers, String name) {
        return headers.entrySet().stream()
                .filter(header -> header.getKey().equalsIgnoreCase(name))
                .flatMap(header -> header.getValue().stream());
    }

    /** The media type without its parameters, in lower case. */
    private static String baseType(String mediaType) {
        return mediaType.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);
    }
}
