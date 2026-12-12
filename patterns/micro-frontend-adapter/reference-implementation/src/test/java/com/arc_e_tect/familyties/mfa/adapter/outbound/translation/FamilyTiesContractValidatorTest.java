package com.arc_e_tect.familyties.mfa.adapter.outbound.translation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedRequest;
import com.arc_e_tect.familyties.mfa.application.domain.model.Validation;
import com.arc_e_tect.familyties.mfa.application.domain.model.Violation;

import tools.jackson.databind.json.JsonMapper;

@DisplayName("The family-ties contract validator")
class FamilyTiesContractValidatorTest {

    private static final String DETAIL = "The request does not match the contract.";
    private static final String NAME_PATTERN = "must match \"^[a-zA-Z0-9\\s'-]+$\"";
    private static final String PERSON = "{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";
    private static final String RELATIONSHIP =
            "{\"vanVoornaam\": \"Jan\", \"vanAchternaam\": \"Smit\", \"naarVoornaam\": \"Marie\", \"naarAchternaam\": \"Smit\", \"soort\": \"parent\"}";

    private final FamilyTiesContractValidator validator = new FamilyTiesContractValidator(JsonMapper.builder().build());

    private Validation validate(String operation, Map<String, String> values, String query, String body) {
        return validator.validate(operation, values, new ProxiedRequest("POST", "/v1/familiebanden", Optional.ofNullable(query), Map.of(), body));
    }

    private static Validation invalid(String message, String context) {
        return new Validation.Invalid(DETAIL, List.of(new Violation(message, context)));
    }

    @Nested
    @DisplayName("for adding a person, voegPersoonToe,")
    class AddingAPerson {

        private Validation validate(String body) {
            return FamilyTiesContractValidatorTest.this.validate("voegPersoonToe", Map.of(), null, body);
        }

        @Test
        @DisplayName("accepts a person the contract declares")
        void acceptsAPerson() {
            assertEquals(new Validation.Valid(), validate(PERSON));
        }

        @Test
        @DisplayName("refuses a person without a member the contract requires, at the member")
        void refusesAMissingMember() {
            assertEquals(invalid("must not be null", "/voornaam"), validate("{\"achternaam\": \"Smit\"}"));
        }

        @Test
        @DisplayName("refuses a member that breaks its pattern, at the member")
        void refusesABrokenPattern() {
            assertEquals(invalid(NAME_PATTERN, "/achternaam"), validate("{\"voornaam\": \"Jan\", \"achternaam\": \"Sm!t\"}"));
        }

        @Test
        @DisplayName("refuses a member the contract does not declare, at the member")
        void refusesAnUndeclaredMember() {
            assertEquals(invalid("is not a member the contract declares", "/geboortedatum"),
                    validate("{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\", \"geboortedatum\": \"1970-01-01\"}"));
        }

        @Test
        @DisplayName("refuses a member of the wrong type, at the member")
        void refusesAMemberOfTheWrongType() {
            assertEquals(invalid("has the wrong type for the contract", "/voornaam"), validate("{\"voornaam\": {}, \"achternaam\": \"Smit\"}"));
        }

        @Test
        @DisplayName("names every member that breaks the contract, in order of where")
        void namesEveryViolation() {
            assertEquals(new Validation.Invalid(DETAIL, List.of(new Violation("must not be null", "/achternaam"), new Violation("must not be null", "/voornaam"))),
                    validate("{}"));
        }

        @Test
        @DisplayName("escapes the name of a member in its JSON Pointer")
        void escapesTheMembersName() {
            assertEquals(invalid("is not a member the contract declares", "/a~1b~0c"), validate("{\"a/b~c\": 1}"));
        }

        @Test
        @DisplayName("refuses a body that is not JSON")
        void refusesABodyThatIsNotJson() {
            assertEquals(new Validation.Invalid("The request body is not valid JSON.", List.of()), validate("{\"voornaam\": "));
        }

        @Test
        @DisplayName("refuses a body that is not a JSON object")
        void refusesABodyThatIsNotAnObject() {
            assertEquals(new Validation.Invalid("The request body is not a JSON object.", List.of()), validate("[]"));
        }

        @Test
        @DisplayName("refuses a body that is JSON null")
        void refusesNull() {
            assertEquals(new Validation.Invalid("The request body is not a JSON object.", List.of()), validate("null"));
        }

        @Test
        @DisplayName("refuses a request without a body")
        void refusesNoBody() {
            assertEquals(new Validation.Invalid("The request has no body, though the contract requires one.", List.of()), validate(""));
        }
    }

    @Nested
    @DisplayName("for adding a relationship, voegRelatieToe,")
    class AddingARelationship {

        private Validation validate(String body) {
            return FamilyTiesContractValidatorTest.this.validate("voegRelatieToe", Map.of(), null, body);
        }

        @Test
        @DisplayName("accepts a relationship the contract declares")
        void acceptsARelationship() {
            assertEquals(new Validation.Valid(), validate(RELATIONSHIP));
        }

        @Test
        @DisplayName("refuses a kind of relationship that breaks its pattern, at the member")
        void refusesABrokenKind() {
            assertEquals(invalid("must match \"^[a-z]+$\"", "/soort"), validate(RELATIONSHIP.replace("parent", "Parent")));
        }

        @Test
        @DisplayName("refuses a person, at the first member the contract does not declare for a relationship")
        void refusesAPerson() {
            assertEquals(invalid("is not a member the contract declares", "/voornaam"), validate(PERSON));
        }
    }

    @Nested
    @DisplayName("for finding persons, zoekPersonenOpAchternaam,")
    class FindingPersons {

        private Validation validate(String lastName, String query) {
            return FamilyTiesContractValidatorTest.this.validate("zoekPersonenOpAchternaam", Map.of("achternaam", lastName), query, "");
        }

        @Test
        @DisplayName("accepts a last name without a page or a size")
        void acceptsALastName() {
            assertEquals(new Validation.Valid(), validate("Smit", null));
        }

        @Test
        @DisplayName("accepts an encoded last name, decoded")
        void acceptsAnEncodedLastName() {
            assertEquals(new Validation.Valid(), validate("van%20Dijk", null));
        }

        @Test
        @DisplayName("refuses a last name that breaks its pattern, at the parameter")
        void refusesABrokenLastName() {
            assertEquals(invalid(NAME_PATTERN, "achternaam"), validate("Sm%21t", null));
        }

        @Test
        @DisplayName("accepts the first page and the largest size")
        void acceptsTheBounds() {
            assertEquals(new Validation.Valid(), validate("Smit", "pagina=0&grootte=50"));
        }

        @Test
        @DisplayName("accepts the smallest size")
        void acceptsTheSmallestSize() {
            assertEquals(new Validation.Valid(), validate("Smit", "grootte=1"));
        }

        @Test
        @DisplayName("refuses a page before the first, at the parameter")
        void refusesANegativePage() {
            assertEquals(invalid("must be greater than or equal to 0", "pagina"), validate("Smit", "pagina=-1"));
        }

        @Test
        @DisplayName("refuses a size below 1, at the parameter")
        void refusesASizeBelowOne() {
            assertEquals(invalid("must be greater than or equal to 1", "grootte"), validate("Smit", "grootte=0"));
        }

        @Test
        @DisplayName("refuses a size above 50, at the parameter")
        void refusesASizeAboveFifty() {
            assertEquals(invalid("must be less than or equal to 50", "grootte"), validate("Smit", "grootte=51"));
        }

        @Test
        @DisplayName("refuses a page that is not an integer, at the parameter")
        void refusesAPageThatIsNotAnInteger() {
            assertEquals(invalid("must be an integer", "pagina"), validate("Smit", "pagina=een"));
        }

        @Test
        @DisplayName("refuses a parameter without a value, at the parameter")
        void refusesAParameterWithoutAValue() {
            assertEquals(invalid("must be an integer", "grootte"), validate("Smit", "grootte"));
        }

        @Test
        @DisplayName("ignores parameters the contract does not declare")
        void ignoresUndeclaredParameters() {
            assertEquals(new Validation.Valid(), validate("Smit", "bron=web"));
        }

        @Test
        @DisplayName("refuses a value that is not validly encoded, at the parameter")
        void refusesABadlyEncodedValue() {
            assertEquals(invalid("is not validly percent-encoded", "achternaam"), validate("Sm%zzit", null));
        }

        @Test
        @DisplayName("accepts an encoded page, decoded")
        void acceptsAnEncodedPage() {
            assertEquals(new Validation.Valid(), validate("Smit", "pagina=%31"));
        }

        @Test
        @DisplayName("refuses a page that is not validly encoded, at the parameter")
        void refusesABadlyEncodedPage() {
            assertEquals(invalid("is not validly percent-encoded", "pagina"), validate("Smit", "pagina=%zz"));
        }

        @Test
        @DisplayName("takes the first value of a repeated parameter")
        void takesTheFirstValue() {
            assertEquals(new Validation.Valid(), validate("Smit", "grootte=5&grootte=51"));
        }

        @Test
        @DisplayName("names every parameter that breaks the contract, in order of where")
        void namesEveryViolation() {
            assertEquals(new Validation.Invalid(DETAIL, List.of(new Violation(NAME_PATTERN, "achternaam"),
                            new Violation("must be less than or equal to 50", "grootte"), new Violation("must be greater than or equal to 0", "pagina"))),
                    validate("Sm%21t", "pagina=-1&grootte=51"));
        }
    }

    @Nested
    @DisplayName("for deleting a person, verwijderPersoon,")
    class DeletingAPerson {

        private Validation validate(String query) {
            return FamilyTiesContractValidatorTest.this.validate("verwijderPersoon", Map.of("achternaam", "Smit"), query, "");
        }

        @Test
        @DisplayName("accepts a first name")
        void acceptsAFirstName() {
            assertEquals(new Validation.Valid(), validate("voornaam=Jan"));
        }

        @Test
        @DisplayName("accepts an encoded first name, decoded")
        void acceptsAnEncodedFirstName() {
            assertEquals(new Validation.Valid(), validate("voornaam=Jan%20Willem"));
        }

        @Test
        @DisplayName("refuses a request without a first name, at the parameter")
        void refusesNoFirstName() {
            assertEquals(invalid("is required", "voornaam"), validate(null));
        }

        @Test
        @DisplayName("refuses a first name that breaks its pattern, at the parameter")
        void refusesABrokenFirstName() {
            assertEquals(invalid(NAME_PATTERN, "voornaam"), validate("voornaam=J%3Bn"));
        }

        @Test
        @DisplayName("refuses an empty first name, at the parameter")
        void refusesAnEmptyFirstName() {
            assertEquals(invalid(NAME_PATTERN, "voornaam"), validate("voornaam="));
        }
    }

    @Nested
    @DisplayName("for finding related persons, zoekRelaties,")
    class FindingRelatedPersons {

        private Validation validate(String kind, String lastName) {
            return FamilyTiesContractValidatorTest.this.validate("zoekRelaties", Map.of("soort", kind, "achternaam", lastName), null, "");
        }

        @Test
        @DisplayName("accepts a kind of relationship and a last name")
        void acceptsAKindAndALastName() {
            assertEquals(new Validation.Valid(), validate("parent", "Smit"));
        }

        @Test
        @DisplayName("refuses a kind of relationship that breaks its pattern, at the parameter")
        void refusesABrokenKind() {
            assertEquals(invalid("must match \"^[a-z]+$\"", "soort"), validate("Parent", "Smit"));
        }

        @Test
        @DisplayName("refuses a last name that breaks its pattern, at the parameter")
        void refusesABrokenLastName() {
            assertEquals(invalid(NAME_PATTERN, "achternaam"), validate("parent", "Sm%21t"));
        }
    }

    @Test
    @DisplayName("accepts an operation it has no rules for")
    void acceptsAnUnknownOperation() {
        assertEquals(new Validation.Valid(), validate("onbekend", Map.of(), null, ""));
    }
}
