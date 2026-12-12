package com.arc_e_tect.familyties.mfa.application.port.outbound;

import java.util.Optional;

/**
 * Translates between the micro-frontend's contract and the microservice's, per operation of the first,
 * given by its operation id: a request's body one way, the microservice's answer the other, and the
 * message out of the microservice's error.
 */
public interface Translator {

    /** The request's body in the microservice's contract; the body has been checked against the micro-frontend's. */
    String request(String operation, String body);

    /** The microservice's answer in the micro-frontend's contract, or none if it cannot be translated. */
    Optional<String> response(String operation, String body);

    /** The message in the microservice's error, if it has one. */
    Optional<String> messageOf(String body);
}
