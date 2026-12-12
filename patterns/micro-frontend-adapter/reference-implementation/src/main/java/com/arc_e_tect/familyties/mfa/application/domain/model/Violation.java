package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.Objects;

/**
 * One way in which a request breaks the contract: what is wrong, and where, as a JSON Pointer into the
 * request body or as the name of a parameter.
 */
public record Violation(String message, String context) {

    public Violation {
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(context, "context");
    }
}
