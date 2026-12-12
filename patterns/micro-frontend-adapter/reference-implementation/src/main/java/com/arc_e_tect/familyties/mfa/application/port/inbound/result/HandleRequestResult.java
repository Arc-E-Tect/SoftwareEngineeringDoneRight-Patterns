package com.arc_e_tect.familyties.mfa.application.port.inbound.result;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.arc_e_tect.familyties.mfa.application.domain.model.Headers;

/**
 * Every way {@code HandleRequestUseCase} can end, so that its inbound adapter handles each one: the
 * microservice answered, failed, answered what cannot be translated, did not answer in time, or could not be reached;
 * or the contract has no
 * operation for the request, or the request breaks the contract, and the microservice is then not asked.
 *
 * <p>The port owns these types, so that no inbound adapter depends on the domain model.
 */
public sealed interface HandleRequestResult permits HandleRequestResult.Answered, HandleRequestResult.Unreachable,
        HandleRequestResult.NotFound, HandleRequestResult.MethodNotAllowed, HandleRequestResult.Invalid,
        HandleRequestResult.NotAcceptable, HandleRequestResult.UnsupportedMediaType, HandleRequestResult.Failed,
        HandleRequestResult.Untranslatable, HandleRequestResult.TimedOut {

    /** The microservice answered, its body translated, with the headers that may cross the adapter. */
    record Answered(int status, Map<String, List<String>> headers, String body) implements HandleRequestResult {

        public Answered {
            headers = Headers.copyOf(headers);
            Objects.requireNonNull(body, "body");
        }
    }

    /** The microservice failed with this status, which the micro-frontend is told with this detail. */
    record Failed(int status, String detail) implements HandleRequestResult {

        public Failed {
            Objects.requireNonNull(detail, "detail");
        }
    }

    /** The microservice answered what cannot be translated into the micro-frontend's contract. */
    record Untranslatable() implements HandleRequestResult {
    }

    /** The microservice did not answer in time. */
    record TimedOut() implements HandleRequestResult {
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

    /** The request breaks the contract, as the detail says, in each of these ways. */
    record Invalid(String detail, List<Error> errors) implements HandleRequestResult {

        public Invalid {
            Objects.requireNonNull(detail, "detail");
            errors = List.copyOf(errors);
        }

        /** One way in which the request breaks the contract: what is wrong, and where. */
        public record Error(String message, String context) {
        }
    }

    /** The request accepts no media type the adapter answers with. */
    record NotAcceptable() implements HandleRequestResult {
    }

    /** The request has a body of a media type the contract does not accept. */
    record UnsupportedMediaType() implements HandleRequestResult {
    }
}
