package com.arc_e_tect.familyties.mfa.adapter.inbound.web;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/**
 * The problems the adapter answers with itself, as RFC 9457 Problem Details with the type, title and
 * status the contract fixes for each; the title is the status's reason phrase, which Spring fills in, except for
 * the invalid-request problem, whose title is Invalid Request.
 * Spring renders them as {@code application/problem+json}, and {@link AdapterProblemHandler} has them not stored.
 */
public final class AdapterProblems {

    private static final URI BAD_GATEWAY = URI.create("https://api.example.com/problems/bad-gateway");
    private static final URI NOT_FOUND = URI.create("https://api.example.com/problems/not-found");
    private static final URI METHOD_NOT_ALLOWED = URI.create("https://api.example.com/problems/method-not-allowed");
    private static final URI INVALID_REQUEST = URI.create("https://api.example.com/problems/invalid-request");
    /** The one title the contract fixes that is not its status's reason phrase. */
    private static final String INVALID_REQUEST_TITLE = "Invalid Request";
    private static final URI NOT_ACCEPTABLE = URI.create("https://api.example.com/problems/not-acceptable");
    private static final URI UNSUPPORTED_MEDIA_TYPE = URI.create("https://api.example.com/problems/unsupported-media-type");
    private static final URI CONFLICT = URI.create("https://api.example.com/problems/conflict");
    private static final URI INTERNAL_SERVER_ERROR = URI.create("https://api.example.com/problems/internal-server-error");
    private static final URI ABOUT_BLANK = URI.create("about:blank");
    private static final URI GATEWAY_TIMEOUT = URI.create("https://api.example.com/problems/gateway-timeout");

    /** The contract's problem type for each status of the microservice's errors it declares one for. */
    private static final Map<Integer, URI> FAILURES = Map.of(400, INVALID_REQUEST, 404, NOT_FOUND, 409, CONFLICT,
            415, UNSUPPORTED_MEDIA_TYPE, 500, INTERNAL_SERVER_ERROR);

    private AdapterProblems() {
    }

    /** The microservice could not be reached. */
    public static ErrorResponseException badGateway() {
        return answer(502, BAD_GATEWAY, "The service behind this API could not be reached.");
    }

    /** The microservice did not answer in time. */
    public static ErrorResponseException gatewayTimeout() {
        return answer(504, GATEWAY_TIMEOUT, "The service behind this API did not answer in time.");
    }

    /** Something failed unexpectedly; the problem says nothing of what. */
    public static ErrorResponseException internalServerError() {
        return answer(500, INTERNAL_SERVER_ERROR, "An unexpected error occurred while processing the request.");
    }

    /** The microservice answered what cannot be translated into the micro-frontend's contract. */
    public static ErrorResponseException untranslatable() {
        return answer(502, BAD_GATEWAY, "The service behind this API answered in a way this API cannot translate.");
    }

    /**
     * The microservice failed with the status: the contract's problem type for it, or {@code about:blank}
     * for a status the contract declares none for, which keeps the status.
     */
    public static ErrorResponseException failed(int status, String detail) {
        return answer(status, FAILURES.getOrDefault(status, ABOUT_BLANK), detail);
    }

    /** The contract has no operation at the request's path. */
    public static ErrorResponseException notFound() {
        return answer(404, NOT_FOUND, "This API has no operation at this path.");
    }

    /** The contract's operations at the request's path do not have its method; {@code Allow} names theirs. */
    public static ErrorResponseException methodNotAllowed(String method, List<String> allowed) {
        ErrorResponseException answer = answer(405, METHOD_NOT_ALLOWED, "This path does not offer " + method + ".");
        answer.getHeaders().add("Allow", String.join(", ", allowed));
        return answer;
    }

    /** The request breaks the contract, as the detail says, in each of the ways {@code errors} names. */
    public static ErrorResponseException invalidRequest(String detail, List<Error> errors) {
        ErrorResponseException answer = answer(400, INVALID_REQUEST, detail);
        answer.getBody().setProperty("errors", List.copyOf(errors));
        return answer;
    }

    /** The request accepts no media type the adapter answers with; {@code Accept} names those it does. */
    public static ErrorResponseException notAcceptable() {
        ErrorResponseException answer = answer(406, NOT_ACCEPTABLE, "Acceptable representations: [application/json, application/problem+json].");
        answer.getHeaders().add("Accept", "application/json, application/problem+json");
        return answer;
    }

    /** The request has a body that is not JSON; {@code Accept} names the media type the contract accepts. */
    public static ErrorResponseException unsupportedMediaType() {
        ErrorResponseException answer = answer(415, UNSUPPORTED_MEDIA_TYPE, "The request body is not application/json.");
        answer.getHeaders().add("Accept", "application/json");
        return answer;
    }

    /** One way in which a request breaks the contract, as the contract's error detail: what is wrong, and where. */
    public record Error(String message, String context) {
    }

    private static ErrorResponseException answer(int status, URI type, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(status), detail);
        problem.setType(type);
        if (status == 400) {
            problem.setTitle(INVALID_REQUEST_TITLE);
        }
        return new ErrorResponseException(HttpStatusCode.valueOf(status), problem, null);
    }
}
