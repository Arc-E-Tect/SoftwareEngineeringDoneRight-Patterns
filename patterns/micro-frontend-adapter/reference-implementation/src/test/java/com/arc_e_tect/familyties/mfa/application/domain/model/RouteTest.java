package com.arc_e_tect.familyties.mfa.application.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("A route")
class RouteTest {

    private final Route route = new Route("zoekRelaties", "GET", "/v1/familiebanden/relaties/{soort}/achternamen/{achternaam}",
            "/v1/familyties/relationships/{soort}/lastnames/{achternaam}", Map.of("pagina", "page", "grootte", "size"));

    @Nested
    @DisplayName("for a path")
    class ForAPath {

        @Test
        @DisplayName("that matches its template, gives the path's values by name")
        void givesTheValues() {
            assertEquals(Optional.of(Map.of("soort", "parent", "achternaam", "Smit")),
                    route.valuesFor("/v1/familiebanden/relaties/parent/achternamen/Smit"));
        }

        @Test
        @DisplayName("keeps an encoded value as it is")
        void keepsAnEncodedValue() {
            assertEquals(Optional.of(Map.of("soort", "parent", "achternaam", "van%20Dijk")),
                    route.valuesFor("/v1/familiebanden/relaties/parent/achternamen/van%20Dijk"));
        }

        @Test
        @DisplayName("with another literal segment, gives no values")
        void anotherLiteral() {
            assertEquals(Optional.empty(), route.valuesFor("/v1/familiebanden/relaties/parent/voornamen/Smit"));
        }

        @Test
        @DisplayName("with fewer segments, gives no values")
        void fewerSegments() {
            assertEquals(Optional.empty(), route.valuesFor("/v1/familiebanden/relaties/parent"));
        }

        @Test
        @DisplayName("with more segments, gives no values")
        void moreSegments() {
            assertEquals(Optional.empty(), route.valuesFor("/v1/familiebanden/relaties/parent/achternamen/Smit/extra"));
        }

        @Test
        @DisplayName("with a trailing slash, gives no values")
        void trailingSlash() {
            assertEquals(Optional.empty(), route.valuesFor("/v1/familiebanden/relaties/parent/achternamen/Smit/"));
        }

        @Test
        @DisplayName("with an empty value, gives no values")
        void emptyValue() {
            assertEquals(Optional.empty(), route.valuesFor("/v1/familiebanden/relaties//achternamen/Smit"));
        }
    }

    @Test
    @DisplayName("gives its target with the values")
    void givesItsTarget() {
        assertEquals("/v1/familyties/relationships/parent/lastnames/van%20Dijk",
                route.pathWith(Map.of("soort", "parent", "achternaam", "van%20Dijk")));
    }

    @Nested
    @DisplayName("for a query")
    class ForAQuery {

        @Test
        @DisplayName("renames the parameters it declares, keeping their values")
        void renamesItsParameters() {
            assertEquals(Optional.of("page=1&size=5"), route.queryFor(Optional.of("pagina=1&grootte=5")));
        }

        @Test
        @DisplayName("drops a parameter it does not declare")
        void dropsAnotherParameter() {
            assertEquals(Optional.of("page=1"), route.queryFor(Optional.of("bron=web&pagina=1")));
        }

        @Test
        @DisplayName("keeps a repeated parameter, in order")
        void keepsARepeatedParameter() {
            assertEquals(Optional.of("page=1&page=2"), route.queryFor(Optional.of("pagina=1&pagina=2")));
        }

        @Test
        @DisplayName("keeps a parameter without a value")
        void keepsAParameterWithoutAValue() {
            assertEquals(Optional.of("page"), route.queryFor(Optional.of("pagina")));
        }

        @Test
        @DisplayName("gives none when it keeps no parameter")
        void givesNoneWhenNothingIsKept() {
            assertEquals(Optional.empty(), route.queryFor(Optional.of("bron=web")));
        }

        @Test
        @DisplayName("gives none for a request without one")
        void givesNoneWithoutAQuery() {
            assertEquals(Optional.empty(), route.queryFor(Optional.empty()));
        }
    }

    @Test
    @DisplayName("takes a segment with only an opening brace literally")
    void anOpeningBraceAlone() {
        assertEquals(Optional.empty(), new Route("voegPersoonToe", "GET", "/v1/{familiebanden", "/v1/familyties", Map.of()).valuesFor("/v1/smit"));
    }

    @Test
    @DisplayName("takes a segment with only a closing brace literally")
    void aClosingBraceAlone() {
        assertEquals(Optional.empty(), new Route("voegPersoonToe", "GET", "/v1/familiebanden}", "/v1/familyties", Map.of()).valuesFor("/v1/smit"));
    }

    @Test
    @DisplayName("refuses a target with a value its template does not have")
    void refusesAnUnknownValue() {
        assertThrows(IllegalArgumentException.class,
                () -> new Route("voegPersoonToe", "GET", "/v1/familiebanden", "/v1/familyties/{achternaam}", Map.of()));
    }
}
