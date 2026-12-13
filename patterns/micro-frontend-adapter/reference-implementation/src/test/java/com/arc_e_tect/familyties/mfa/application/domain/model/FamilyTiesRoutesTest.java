package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("The routes of the family-ties contract")
class FamilyTiesRoutesTest {

    private static Routing route(String method, String path, String query) {
        return FamilyTiesRoutes.ROUTES.route(method, path, Optional.ofNullable(query));
    }

    @Test
    @DisplayName("add a person, voegPersoonToe, through POST /v1/familyties")
    void addAPerson() {
        assertEquals(new Routing.Routed("voegPersoonToe", Map.of(), "/v1/familyties", Optional.empty()), route("POST", "/v1/familiebanden", null));
    }

    @Test
    @DisplayName("find persons, zoekPersonenOpAchternaam, through GET /v1/familyties/lastnames/{lastName}, with page and size")
    void findPersons() {
        assertEquals(new Routing.Routed("zoekPersonenOpAchternaam", Map.of("achternaam", "Smit"), "/v1/familyties/lastnames/Smit", Optional.of("page=1&size=5")),
                route("GET", "/v1/familiebanden/achternamen/Smit", "pagina=1&grootte=5"));
    }

    @Test
    @DisplayName("delete a person, verwijderPersoon, through DELETE /v1/familyties/lastnames/{lastName}, with firstname")
    void deleteAPerson() {
        assertEquals(new Routing.Routed("verwijderPersoon", Map.of("achternaam", "Smit"), "/v1/familyties/lastnames/Smit", Optional.of("firstname=Jan")),
                route("DELETE", "/v1/familiebanden/achternamen/Smit", "voornaam=Jan"));
    }

    @Test
    @DisplayName("add a relationship, voegRelatieToe, through POST /v1/familyties/relationships")
    void addARelationship() {
        assertEquals(new Routing.Routed("voegRelatieToe", Map.of(), "/v1/familyties/relationships", Optional.empty()),
                route("POST", "/v1/familiebanden/relaties", null));
    }

    @Test
    @DisplayName("find related persons, zoekRelaties, through GET /v1/familyties/relationships/{type}/lastnames/{lastName}")
    void findRelatedPersons() {
        assertEquals(new Routing.Routed("zoekRelaties", Map.of("soort", "parent", "achternaam", "Smit"),
                        "/v1/familyties/relationships/parent/lastnames/Smit", Optional.empty()),
                route("GET", "/v1/familiebanden/relaties/parent/achternamen/Smit", null));
    }

    @Test
    @DisplayName("offer GET and DELETE for persons by last name")
    void offerGetAndDelete() {
        assertEquals(new Routing.MethodNotAllowed(List.of("GET", "DELETE")), route("PUT", "/v1/familiebanden/achternamen/Smit", null));
    }

    @Test
    @DisplayName("have no route for a path the contract does not have")
    void haveNoOtherRoute() {
        assertEquals(new Routing.NotFound(), route("GET", "/v1/familiebanden/onbekend", null));
    }
}
