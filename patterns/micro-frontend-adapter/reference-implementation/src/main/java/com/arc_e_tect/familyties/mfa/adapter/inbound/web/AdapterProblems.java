package com.arc_e_tect.familyties.mfa.adapter.inbound.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/**
 * The problems the adapter answers with itself, as RFC 9457 Problem Details with the type, title and
 * status the contract fixes for each; the title is the status's reason phrase, which Spring fills in.
 * Spring renders them as {@code application/problem+json}.
 */
public final class AdapterProblems {

    private static final URI BAD_GATEWAY = URI.create("https://api.example.com/problems/bad-gateway");
    private static final URI NOT_FOUND = URI.create("https://api.example.com/problems/not-found");
    private static final URI METHOD_NOT_ALLOWED = URI.create("https://api.example.com/problems/method-not-allowed");

    private AdapterProblems() {
    }

    /** The microservice could not be reached. */
    public static ErrorResponseException badGateway() {
        return answer(502, BAD_GATEWAY, "The service behind this API could not be reached.");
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

    private static ErrorResponseException answer(int status, URI type, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(status), detail);
        problem.setType(type);
        return new ErrorResponseException(HttpStatusCode.valueOf(status), problem, null);
    }
}
