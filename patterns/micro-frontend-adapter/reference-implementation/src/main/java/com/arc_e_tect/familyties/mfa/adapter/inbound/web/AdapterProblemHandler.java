package com.arc_e_tect.familyties.mfa.adapter.inbound.web;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Answers every problem as RFC 9457 Problem Details, never stored: the adapter's own, those Spring
 * answers itself, and what fails unexpectedly, which is the contract's internal-server-error problem
 * and says nothing of what failed. It takes the place of the handler Spring Boot would register for
 * Problem Details.
 */
@RestControllerAdvice
public class AdapterProblemHandler extends ResponseEntityExceptionHandler {

    /** What fails unexpectedly, logged once with what failed, and answered without it. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        logger.error("Unexpected failure while processing " + request.getDescription(false), ex);
        ErrorResponseException problem = AdapterProblems.internalServerError();
        return handleExceptionInternal(ex, problem.getBody(), problem.getHeaders(), problem.getStatusCode(), request);
    }

    /** Every problem is not stored: a stored problem would hide what changed since, and it can name persons. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers, HttpStatusCode statusCode,
                                                             WebRequest request) {
        // Some exceptions hand over headers that cannot be changed.
        HttpHeaders notStored = HttpHeaders.copyOf(headers);
        notStored.setCacheControl(CacheControl.noStore());
        return super.handleExceptionInternal(ex, body, notStored, statusCode, request);
    }
}
