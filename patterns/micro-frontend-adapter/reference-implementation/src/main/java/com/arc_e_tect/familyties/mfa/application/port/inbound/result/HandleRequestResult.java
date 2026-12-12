package com.arc_e_tect.familyties.mfa.application.port.inbound.result;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.arc_e_tect.familyties.mfa.application.domain.model.Headers;

/**
 * Every way {@code HandleRequestUseCase} can end, so that its inbound adapter handles each one: the
 * microservice answered, whatever its status, or it could not be reached.
 *
 * <p>The port owns these types, so that no inbound adapter depends on the domain model.
 */
public sealed interface HandleRequestResult permits HandleRequestResult.Answered, HandleRequestResult.Unreachable {

    /** The microservice answered, with the headers that may cross the adapter. */
    record Answered(int status, Map<String, List<String>> headers, String body) implements HandleRequestResult {

        public Answered {
            headers = Headers.copyOf(headers);
            Objects.requireNonNull(body, "body");
        }
    }

    /** The microservice could not be reached. */
    record Unreachable() implements HandleRequestResult {
    }
}
