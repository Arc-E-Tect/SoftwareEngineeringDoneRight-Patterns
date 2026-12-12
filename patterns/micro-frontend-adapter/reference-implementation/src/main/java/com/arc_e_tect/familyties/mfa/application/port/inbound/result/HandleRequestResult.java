package com.arc_e_tect.familyties.mfa.application.port.inbound.result;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.arc_e_tect.familyties.mfa.application.domain.model.Headers;

/**
 * Every way {@code HandleRequestUseCase} can end, so that its inbound adapter handles each one: the
 * microservice answered, whatever its status, or it could not be reached; or the contract has no
 * operation for the request, which the microservice is then not asked about.
 *
 * <p>The port owns these types, so that no inbound adapter depends on the domain model.
 */
public sealed interface HandleRequestResult permits HandleRequestResult.Answered, HandleRequestResult.Unreachable,
        HandleRequestResult.NotFound, HandleRequestResult.MethodNotAllowed {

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

    /** The contract has no operation at the request's path. */
    record NotFound() implements HandleRequestResult {
    }

    /** The contract's operations at the request's path have other methods: these. */
    record MethodNotAllowed(List<String> allowed) implements HandleRequestResult {

        public MethodNotAllowed {
            allowed = List.copyOf(allowed);
        }
    }
}
