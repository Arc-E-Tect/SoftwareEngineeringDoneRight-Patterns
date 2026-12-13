package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.Optional;

/**
 * How the adapter finds the microservice's operation for a request of the micro-frontend: the
 * extension point the source framework calls by the same name.
 *
 * <p>The adapter's paths are not the microservice's, so routing maps one to the other; a request that
 * no route has is answered by the adapter, without asking the microservice.
 */
public interface RoutingStrategy {

    /** Routes the request with this method, path and query, both still encoded. */
    Routing route(String method, String path, Optional<String> query);
}
