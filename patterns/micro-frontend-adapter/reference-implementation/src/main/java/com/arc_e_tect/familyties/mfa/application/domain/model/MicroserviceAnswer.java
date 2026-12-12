package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.Objects;

/**
 * Every way a request forwarded to the microservice can end: the microservice answered, whatever its
 * status, or it could not be reached.
 */
public sealed interface MicroserviceAnswer permits MicroserviceAnswer.Answered, MicroserviceAnswer.Unreachable {

    /** The microservice answered: an error status is an answer too. */
    record Answered(ProxiedResponse response) implements MicroserviceAnswer {

        public Answered {
            Objects.requireNonNull(response, "response");
        }
    }

    /** The microservice could not be reached, or did not answer HTTP. */
    record Unreachable() implements MicroserviceAnswer {
    }
}
