package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Routing by path templates")
class PathTemplateRoutingStrategyTest {

    private final PathTemplateRoutingStrategy strategy = new PathTemplateRoutingStrategy(List.of(
            new Route("zoekPersonenOpAchternaam", "GET", "/v1/familiebanden/achternamen/{achternaam}", "/v1/familyties/lastnames/{achternaam}",
                    Map.of("pagina", "page")),
            new Route("verwijderPersoon", "DELETE", "/v1/familiebanden/achternamen/{achternaam}", "/v1/familyties/lastnames/{achternaam}",
                    Map.of("voornaam", "firstname")),
            new Route("voegPersoonToe", "POST", "/v1/familiebanden", "/v1/familyties", Map.of())));

    @Test
    @DisplayName("routes a request to the operation of the route for its method and path, with the path's values, the target and the route's query")
    void routesARequest() {
        assertEquals(new Routing.Routed("verwijderPersoon", Map.of("achternaam", "Smit"), "/v1/familyties/lastnames/Smit", Optional.of("firstname=Jan")),
                strategy.route("DELETE", "/v1/familiebanden/achternamen/Smit", Optional.of("voornaam=Jan&pagina=0")));
    }

    @Test
    @DisplayName("finds no route for a path no route has")
    void findsNoRoute() {
        assertEquals(new Routing.NotFound(), strategy.route("GET", "/v1/familiebanden/onbekend", Optional.empty()));
    }

    @Test
    @DisplayName("names the methods the path offers, in the routes' order, for a method it does not")
    void namesTheMethodsThePathOffers() {
        assertEquals(new Routing.MethodNotAllowed(List.of("GET", "DELETE")),
                strategy.route("PUT", "/v1/familiebanden/achternamen/Smit", Optional.empty()));
    }
}
