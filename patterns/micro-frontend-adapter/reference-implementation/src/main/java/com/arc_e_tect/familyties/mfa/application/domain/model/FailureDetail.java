package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.Optional;

/**
 * The detail the micro-frontend is told for an error of the microservice: the microservice's own message
 * when it refused the request, below 500, which tells the micro-frontend what to change; a fixed text
 * when it failed, from 500, so that nothing of its insides reaches the micro-frontend.
 */
public final class FailureDetail {

    private static final String REFUSED = "The service behind this API refused the request.";
    private static final String FAILED = "An unexpected error occurred while processing the request.";

    private FailureDetail() {
    }

    /** The detail for the microservice's status and message, if it has one. */
    public static String of(int status, Optional<String> message) {
        return status >= 500 ? FAILED : message.orElse(REFUSED);
    }
}
