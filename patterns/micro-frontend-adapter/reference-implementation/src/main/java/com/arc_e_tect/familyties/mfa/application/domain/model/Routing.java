package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Every way routing a request can end: a route has its method and path, no route has its path, or
 * the routes for its path offer other methods.
 */
public sealed interface Routing permits Routing.Routed, Routing.NotFound, Routing.MethodNotAllowed {

    /**
     * The contract's operation for the request, with the values of its path by name, and the
     * microservice's path and query for it; values, path and query are all still encoded.
     */
    record Routed(String operation, Map<String, String> values, String path, Optional<String> query) implements Routing {

        public Routed {
            Objects.requireNonNull(operation, "operation");
            values = Map.copyOf(values);
            Objects.requireNonNull(path, "path");
            Objects.requireNonNull(query, "query");
        }
    }

    /** No route has the request's path. */
    record NotFound() implements Routing {
    }

    /** Routes have the request's path, but not its method: these are the methods they offer. */
    record MethodNotAllowed(List<String> allowed) implements Routing {

        public MethodNotAllowed {
            allowed = List.copyOf(allowed);
        }
    }
}
