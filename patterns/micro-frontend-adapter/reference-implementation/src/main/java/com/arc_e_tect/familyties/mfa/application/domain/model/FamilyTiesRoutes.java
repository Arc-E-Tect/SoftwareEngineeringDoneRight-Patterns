package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.List;
import java.util.Map;

/**
 * The routes of the family-ties contract: each operation of the micro-frontend's Dutch contract, and
 * the operation of the microservice's English contract that answers it, by the operation id of the first.
 */
public final class FamilyTiesRoutes {

    private static final String PERSONS_BY_LAST_NAME = "/v1/familiebanden/achternamen/{achternaam}";
    private static final String LAST_NAMES = "/v1/familyties/lastnames/{achternaam}";

    /** The five operations of the contract. */
    public static final RoutingStrategy ROUTES = new PathTemplateRoutingStrategy(List.of(
            new Route("voegPersoonToe", "POST", "/v1/familiebanden", "/v1/familyties", Map.of()),
            new Route("zoekPersonenOpAchternaam", "GET", PERSONS_BY_LAST_NAME, LAST_NAMES, Map.of("pagina", "page", "grootte", "size")),
            new Route("verwijderPersoon", "DELETE", PERSONS_BY_LAST_NAME, LAST_NAMES, Map.of("voornaam", "firstname")),
            new Route("voegRelatieToe", "POST", "/v1/familiebanden/relaties", "/v1/familyties/relationships", Map.of()),
            new Route("zoekRelaties", "GET", "/v1/familiebanden/relaties/{soort}/achternamen/{achternaam}",
                    "/v1/familyties/relationships/{soort}/lastnames/{achternaam}", Map.of())));

    private FamilyTiesRoutes() {
    }
}
