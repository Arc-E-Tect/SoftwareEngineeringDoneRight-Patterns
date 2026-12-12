package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.List;
import java.util.Objects;

/**
 * Every way checking a request against the contract can end: it keeps the contract, it breaks it, it
 * accepts no media type the adapter answers with, or its body is of a media type the contract does not
 * accept.
 */
public sealed interface Validation
        permits Validation.Valid, Validation.Invalid, Validation.NotAcceptable, Validation.UnsupportedMediaType {

    /** The request keeps the contract. */
    record Valid() implements Validation {
    }

    /** The request breaks the contract, as the detail says, in each of these ways. */
    record Invalid(String detail, List<Violation> violations) implements Validation {

        public Invalid {
            Objects.requireNonNull(detail, "detail");
            violations = List.copyOf(violations);
        }
    }

    /** The request accepts no media type the adapter answers with. */
    record NotAcceptable() implements Validation {
    }

    /** The request has a body of a media type the contract does not accept. */
    record UnsupportedMediaType() implements Validation {
    }
}
