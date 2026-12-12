package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.List;
import java.util.Optional;

/** Routing by a table of routes, each a method and a path template; the source framework maps path prefixes instead. */
public class PathTemplateRoutingStrategy implements RoutingStrategy {

    private final List<Route> routes;

    public PathTemplateRoutingStrategy(List<Route> routes) {
        this.routes = List.copyOf(routes);
    }

    @Override
    public Routing route(String method, String path, Optional<String> query) {
        for (Route route : routes) {
            Optional<String> target = route.pathFor(path);
            if (route.method().equals(method) && target.isPresent()) {
                return new Routing.Routed(target.get(), route.queryFor(query));
            }
        }
        List<String> allowed = routes.stream()
                .filter(route -> route.pathFor(path).isPresent())
                .map(Route::method)
                .toList();
        return allowed.isEmpty() ? new Routing.NotFound() : new Routing.MethodNotAllowed(allowed);
    }
}
