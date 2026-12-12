package com.arc_e_tect.familyties.mfa.adapter.outbound.translation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@DisplayName("The family-ties translator")
class FamilyTiesTranslatorTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String JAN = "3f2c8a4e-6b1d-4c7a-9e5f-2a8b7c6d5e41";
    private static final String MARIE = "7a1b2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d";
    private static final String PERSON = "{\"id\": \"" + JAN + "\", \"firstName\": \"Jan\", \"lastName\": \"Smit\"}";
    private static final String PERSOON = "{\"id\": \"" + JAN + "\", \"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}";
    private static final String RELATIONSHIP = "{\"id\": \"" + MARIE + "\", \"fromPersonId\": \"" + JAN + "\", \"toPersonId\": \"" + MARIE + "\", \"type\": \"PARENT\"}";
    private static final String RELATIE = "{\"id\": \"" + MARIE + "\", \"vanPersoonId\": \"" + JAN + "\", \"naarPersoonId\": \"" + MARIE + "\", \"soort\": \"PARENT\"}";

    private final FamilyTiesTranslator translator = new FamilyTiesTranslator(JSON);

    private static JsonNode tree(String json) {
        return JSON.readTree(json);
    }

    private static Optional<JsonNode> trees(Optional<String> json) {
        return json.map(FamilyTiesTranslatorTest::tree);
    }

    @Nested
    @DisplayName("translates a request's body")
    class Requests {

        @Test
        @DisplayName("for adding a person, from the micro-frontend's person to the microservice's")
        void addingAPerson() {
            assertEquals(tree("{\"firstName\": \"Jan\", \"lastName\": \"Smit\"}"),
                    tree(translator.request("voegPersoonToe", "{\"voornaam\": \"Jan\", \"achternaam\": \"Smit\"}")));
        }

        @Test
        @DisplayName("for adding a relationship, from the micro-frontend's relationship to the microservice's, its kind unchanged")
        void addingARelationship() {
            assertEquals(tree("{\"fromFirstName\": \"Jan\", \"fromLastName\": \"Smit\", \"toFirstName\": \"Marie\", \"toLastName\": \"Smit\", \"type\": \"parent\"}"),
                    tree(translator.request("voegRelatieToe",
                            "{\"vanVoornaam\": \"Jan\", \"vanAchternaam\": \"Smit\", \"naarVoornaam\": \"Marie\", \"naarAchternaam\": \"Smit\", \"soort\": \"parent\"}")));
        }

        @Test
        @DisplayName("for an operation without one, as it is")
        void withoutABody() {
            assertEquals("", translator.request("zoekPersonenOpAchternaam", ""));
        }
    }

    @Nested
    @DisplayName("translates the microservice's answer")
    class Responses {

        @Test
        @DisplayName("to adding a person, from its person to the micro-frontend's")
        void addingAPerson() {
            assertEquals(Optional.of(tree(PERSOON)), trees(translator.response("voegPersoonToe", PERSON)));
        }

        @Test
        @DisplayName("to finding persons, from its persons to the micro-frontend's")
        void findingPersons() {
            assertEquals(Optional.of(tree("[" + PERSOON + "]")), trees(translator.response("zoekPersonenOpAchternaam", "[" + PERSON + "]")));
        }

        @Test
        @DisplayName("to finding related persons, from its persons to the micro-frontend's")
        void findingRelatedPersons() {
            assertEquals(Optional.of(tree("[" + PERSOON + "]")), trees(translator.response("zoekRelaties", "[" + PERSON + "]")));
        }

        @Test
        @DisplayName("to finding no one, as no one")
        void findingNoOne() {
            assertEquals(Optional.of(tree("[]")), trees(translator.response("zoekPersonenOpAchternaam", "[]")));
        }

        @Test
        @DisplayName("to adding a relationship, from its relationship to the micro-frontend's, its kind unchanged")
        void addingARelationship() {
            assertEquals(Optional.of(tree(RELATIE)), trees(translator.response("voegRelatieToe", RELATIONSHIP)));
        }

        @Test
        @DisplayName("to deleting a person, as no body")
        void deletingAPerson() {
            assertEquals(Optional.of(""), translator.response("verwijderPersoon", ""));
        }

        @Test
        @DisplayName("for an operation it has no translation for, as it is")
        void anUnknownOperation() {
            assertEquals(Optional.of("[]"), translator.response("onbekend", "[]"));
        }

        @Test
        @DisplayName("leaving out a member its contract does not declare")
        void leavesOutAnUndeclaredMember() {
            assertEquals(Optional.of(tree(PERSOON)), trees(translator.response("voegPersoonToe", PERSON.replace("}", ", \"birthDate\": \"1970-01-01\"}"))));
        }
    }

    @Nested
    @DisplayName("cannot translate the microservice's answer")
    class Untranslatable {

        @Test
        @DisplayName("without a member its contract requires")
        void withoutARequiredMember() {
            assertEquals(Optional.empty(), translator.response("voegPersoonToe", "{\"firstName\": \"Jan\", \"lastName\": \"Smit\"}"));
        }

        @Test
        @DisplayName("with a member that breaks its constraints")
        void withABrokenConstraint() {
            assertEquals(Optional.empty(), translator.response("voegPersoonToe", PERSON.replace("\"Jan\"", "\"\"")));
        }

        @Test
        @DisplayName("with a person among others that breaks its contract")
        void withABrokenPersonInAList() {
            assertEquals(Optional.empty(), translator.response("zoekRelaties", "[" + PERSON + ", {\"id\": \"" + MARIE + "\"}]"));
        }

        @Test
        @DisplayName("with no one among the persons")
        void withNoOneAmongThePersons() {
            assertEquals(Optional.empty(), translator.response("zoekPersonenOpAchternaam", "[" + PERSON + ", null]"));
        }

        @Test
        @DisplayName("with a kind of relationship its contract does not declare")
        void withAnUndeclaredKind() {
            assertEquals(Optional.empty(), translator.response("voegRelatieToe", RELATIONSHIP.replace("PARENT", "NEIGHBOUR")));
        }

        @Test
        @DisplayName("with an id that is not a UUID")
        void withAnIdThatIsNotAUuid() {
            assertEquals(Optional.empty(), translator.response("voegPersoonToe", PERSON.replace(JAN, "42")));
        }

        @Test
        @DisplayName("that is a person where its contract declares persons")
        void aPersonForPersons() {
            assertEquals(Optional.empty(), translator.response("zoekPersonenOpAchternaam", PERSON));
        }

        @Test
        @DisplayName("that is JSON null")
        void jsonNull() {
            assertEquals(Optional.empty(), translator.response("voegPersoonToe", "null"));
        }

        @Test
        @DisplayName("that is not JSON")
        void notJson() {
            assertEquals(Optional.empty(), translator.response("voegPersoonToe", "<html></html>"));
        }

        @Test
        @DisplayName("that has no body where its contract declares one")
        void withoutABody() {
            assertEquals(Optional.empty(), translator.response("voegRelatieToe", ""));
        }
    }

    @Nested
    @DisplayName("finds the message of the microservice's error")
    class Messages {

        @Test
        @DisplayName("in its handler's error body")
        void inTheHandlersBody() {
            assertEquals(Optional.of("Person already exists: Jan Smit"), translator.messageOf(
                    "{\"timestamp\": \"2026-12-13T10:15:30Z\", \"message\": \"Person already exists: Jan Smit\", \"path\": \"/v1/familyties\"}"));
        }

        @Test
        @DisplayName("in Spring's default error body")
        void inSpringsDefaultBody() {
            assertEquals(Optional.of("Unsupported Media Type"), translator.messageOf(
                    "{\"timestamp\": \"2026-12-13T10:15:30Z\", \"status\": 415, \"error\": \"Unsupported Media Type\", \"message\": \"Unsupported Media Type\", \"path\": \"/v1/familyties\"}"));
        }

        @Test
        @DisplayName("not, in a body without one")
        void notWithoutAMessage() {
            assertEquals(Optional.empty(), translator.messageOf("{\"path\": \"/v1/familyties\"}"));
        }

        @Test
        @DisplayName("not, in a body whose message is blank")
        void notInABlankMessage() {
            assertEquals(Optional.empty(), translator.messageOf("{\"message\": \" \"}"));
        }

        @Test
        @DisplayName("not, in a body whose message is not text")
        void notInAMessageThatIsNotText() {
            assertEquals(Optional.empty(), translator.messageOf("{\"message\": 42}"));
        }

        @Test
        @DisplayName("not, in a body that is not a JSON object")
        void notInAnArray() {
            assertEquals(Optional.empty(), translator.messageOf("[\"message\"]"));
        }

        @Test
        @DisplayName("not, in a body that is not JSON")
        void notInABodyThatIsNotJson() {
            assertEquals(Optional.empty(), translator.messageOf("<html></html>"));
        }

        @Test
        @DisplayName("not, without a body")
        void notWithoutABody() {
            assertEquals(Optional.empty(), translator.messageOf(""));
        }
    }
}
