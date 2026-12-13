package com.arc_e_tect.familyties.mfa.adapter.outbound.translation;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.familiebanden.PersoonV1;
import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.familiebanden.PersoonVerzoekV1;
import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.familiebanden.RelatieV1;
import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.familiebanden.RelatieVerzoekV1;
import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.familyties.PersonRequestV1;
import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.familyties.PersonV1;
import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.familyties.RelationshipRequestV1;
import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.familyties.RelationshipV1;
import com.arc_e_tect.familyties.mfa.application.port.outbound.Translator;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.json.JsonMapper;

/**
 * Translates between the family-ties contracts with the models generated from them: the micro-frontend's
 * Dutch members into the microservice's English ones for a request, and back for an answer.
 *
 * <p>It reads the microservice's answers as a tolerant reader: a member the microservice's contract does
 * not declare is left out, but a member it requires must be there and keep its constraints, or the answer
 * cannot be translated. So the microservice can add members without breaking the adapter, and the
 * micro-frontend only ever sees what its own contract declares.
 */
@Component
public class FamilyTiesTranslator implements Translator {

    private final JsonMapper mapper;

    public FamilyTiesTranslator(JsonMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    @Override
    public String request(String operation, String body) {
        return switch (operation) {
            case "voegPersoonToe" -> {
                PersoonVerzoekV1 persoon = mapper.readValue(body, PersoonVerzoekV1.class);
                yield mapper.writeValueAsString(new PersonRequestV1(persoon.getVoornaam(), persoon.getAchternaam()));
            }
            case "voegRelatieToe" -> {
                RelatieVerzoekV1 relatie = mapper.readValue(body, RelatieVerzoekV1.class);
                yield mapper.writeValueAsString(new RelationshipRequestV1(relatie.getVanVoornaam(), relatie.getVanAchternaam(),
                        relatie.getNaarVoornaam(), relatie.getNaarAchternaam(), relatie.getSoort()));
            }
            default -> body;
        };
    }

    @Override
    public Optional<String> response(String operation, String body) {
        return switch (operation) {
            case "voegPersoonToe" -> read(body, tolerant().forType(PersonV1.class)).map(person -> write(persoon((PersonV1) person)));
            case "zoekPersonenOpAchternaam", "zoekRelaties" -> read(body, tolerant().forType(mapper.getTypeFactory().constructCollectionType(List.class, PersonV1.class)))
                    .map(persons -> (List<?>) persons)
                    .filter(persons -> persons.stream().allMatch(FamilyTiesTranslator::keepsItsContract))
                    .map(persons -> write(persons.stream().map(person -> persoon((PersonV1) person)).toList()));
            case "voegRelatieToe" -> read(body, tolerant().forType(RelationshipV1.class)).map(relationship -> write(relatie((RelationshipV1) relationship)));
            case "verwijderPersoon" -> Optional.of("");
            default -> Optional.of(body);
        };
    }

    @Override
    public Optional<String> messageOf(String body) {
        try {
            return mapper.readTree(body).path("message").stringValueOpt().filter(message -> !message.isBlank());
        } catch (JacksonException notJson) {
            return Optional.empty();
        }
    }

    private ObjectReader tolerant() {
        return mapper.reader().without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    /** The body as the reader's model, if it is one that keeps the microservice's contract. */
    private static Optional<Object> read(String body, ObjectReader reader) {
        try {
            return Optional.ofNullable(reader.readValue(body)).filter(FamilyTiesTranslator::keepsItsContract);
        } catch (JacksonException untranslatable) {
            return Optional.empty();
        }
    }

    private static boolean keepsItsContract(Object value) {
        return value != null && Constraints.VALIDATOR.validate(value).isEmpty();
    }

    private String write(Object value) {
        return mapper.writeValueAsString(value);
    }

    private static PersoonV1 persoon(PersonV1 person) {
        return new PersoonV1(person.getId(), person.getFirstName(), person.getLastName());
    }

    private static RelatieV1 relatie(RelationshipV1 relationship) {
        return new RelatieV1(relationship.getId(), relationship.getFromPersonId(), relationship.getToPersonId(),
                RelatieV1.SoortEnum.fromValue(relationship.getType().getValue()));
    }
}
