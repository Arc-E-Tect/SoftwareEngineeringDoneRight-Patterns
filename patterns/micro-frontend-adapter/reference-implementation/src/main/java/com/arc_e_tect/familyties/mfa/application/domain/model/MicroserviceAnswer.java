package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.Objects;

/**
 * Every way a request forwarded to the microservice can end: the microservice answered, whatever its
 * status, it did not answer in time, or it could not be reached.
 */
public sealed interface MicroserviceAnswer permits MicroserviceAnswer.Answered, MicroserviceAnswer.TimedOut, MicroserviceAnswer.Unreachable {

    /** The microservice answered: an error status is an answer too. */
    record Answered(ProxiedResponse response) implements MicroserviceAnswer {

        public Answered {
            Objects.requireNonNull(response, "response");
        }
    }

    /** The microservice was reached, but did not answer in time. */
    record TimedOut() implements MicroserviceAnswer {
    }

    /** The microservice could not be reached, not even within the time to connect in, or did not answer HTTP. */
    record Unreachable() implements MicroserviceAnswer {
    }
}
