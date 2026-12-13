package com.arc_e_tect.familyties.mfa.application.port.outbound;

import java.util.Map;

import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedRequest;
import com.arc_e_tect.familyties.mfa.application.domain.model.Validation;

/**
 * Checks a request of the micro-frontend against what its contract declares for the operation: the
 * shape of the body, and the parameters.
 *
 * <p>A validator checks the contract and nothing else. Whether a person exists, whether a relationship
 * makes sense, or any other rule of the business, is the microservice's to decide, and an adapter that
 * decided it would hold business logic the pattern keeps out of it.
 */
public interface RequestValidator {

    /**
     * Whether the request keeps the contract of the operation, given by its operation id, with the
     * values of its path by name, still encoded.
     */
    Validation validate(String operation, Map<String, String> values, ProxiedRequest request);
}
