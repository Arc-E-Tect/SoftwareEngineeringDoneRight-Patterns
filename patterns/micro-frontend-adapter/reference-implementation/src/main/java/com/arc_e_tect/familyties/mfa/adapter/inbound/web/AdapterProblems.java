package com.arc_e_tect.familyties.mfa.adapter.inbound.web;

import java.net.URI;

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

    private AdapterProblems() {
    }

    /** The microservice could not be reached. */
    public static ErrorResponseException badGateway() {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(502), "The service behind this API could not be reached.");
        problem.setType(BAD_GATEWAY);
        return new ErrorResponseException(HttpStatusCode.valueOf(502), problem, null);
    }
}
