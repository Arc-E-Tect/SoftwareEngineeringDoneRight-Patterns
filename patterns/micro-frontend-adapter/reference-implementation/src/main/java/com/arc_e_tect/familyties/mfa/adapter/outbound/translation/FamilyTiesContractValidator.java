package com.arc_e_tect.familyties.mfa.adapter.outbound.translation;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.hibernate.validator.HibernateValidator;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriUtils;

import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.familiebanden.PersoonVerzoekV1;
import com.arc_e_tect.familyties.mfa.adapter.outbound.translation.familiebanden.RelatieVerzoekV1;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedRequest;
import com.arc_e_tect.familyties.mfa.application.domain.model.Validation;
import com.arc_e_tect.familyties.mfa.application.domain.model.Violation;
import com.arc_e_tect.familyties.mfa.application.port.outbound.RequestValidator;

import jakarta.validation.Validator;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.exc.UnrecognizedPropertyException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Checks a request of the micro-frontend against the family-ties contract, and only against it: each
 * body against the model the contract's schema generates, members it does not declare included, with
 * the constraints the schema puts on them; and each parameter against its schema.
 *
 * <p>The models are generated from the contract, so a body is checked against the contract as it is,
 * and never against a copy of it. The parameters are few, and checked by hand.
 */
@Component
public class FamilyTiesContractValidator implements RequestValidator {

    private static final String DETAIL = "The request does not match the contract.";
    private static final String NAME = "^[a-zA-Z0-9\\s'-]+$";
    private static final String KIND = "^[a-z]+$";

    /** Bean Validation with its messages in English, whatever the locale of the machine, as the contract's messages are. */
    private static final Validator CONSTRAINTS = jakarta.validation.Validation.byProvider(HibernateValidator.class)
            .configure()
            .defaultLocale(Locale.ENGLISH)
            .locales(Locale.ENGLISH)
            .buildValidatorFactory()
            .getValidator();

    private final JsonMapper mapper;

    public FamilyTiesContractValidator(JsonMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    @Override
    public Validation validate(String operation, Map<String, String> values, ProxiedRequest request) {
        Map<String, String> query = parametersOf(request.query());
        return switch (operation) {
            case "voegPersoonToe" -> body(request.body(), PersoonVerzoekV1.class);
            case "voegRelatieToe" -> body(request.body(), RelatieVerzoekV1.class);
            case "zoekPersonenOpAchternaam" ->
                    validation(Stream.of(pattern("achternaam", values, NAME), integer("pagina", query, 0, null), integer("grootte", query, 1, 50)));
            case "verwijderPersoon" -> validation(Stream.of(pattern("achternaam", values, NAME), required("voornaam", query, NAME)));
            case "zoekRelaties" -> validation(Stream.of(pattern("soort", values, KIND), pattern("achternaam", values, NAME)));
            default -> new Validation.Valid();
        };
    }

    private Validation body(String body, Class<?> model) {
        if (body.isEmpty()) {
            return new Validation.Invalid("The request has no body, though the contract requires one.", List.of());
        }
        Object value;
        try {
            value = mapper.readerFor(model).with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).readValue(body);
        } catch (UnrecognizedPropertyException undeclared) {
            return validation(Stream.of(Optional.of(new Violation("is not a member the contract declares", pointerTo(undeclared)))));
        } catch (DatabindException mismatch) {
            return mismatch.getPath().isEmpty()
                    ? notAnObject()
                    : validation(Stream.of(Optional.of(new Violation("has the wrong type for the contract", pointerTo(mismatch)))));
        } catch (JacksonException malformed) {
            return new Validation.Invalid("The request body is not valid JSON.", List.of());
        }
        if (value == null) {
            return notAnObject();
        }
        return validation(CONSTRAINTS.validate(value).stream()
                .map(violation -> Optional.of(new Violation(violation.getMessage(), "/" + violation.getPropertyPath()))));
    }

    private static Validation notAnObject() {
        return new Validation.Invalid("The request body is not a JSON object.", List.of());
    }

    /** The JSON Pointer to the member the exception is about, each name escaped as RFC 6901 requires. */
    private static String pointerTo(DatabindException exception) {
        return exception.getPath().stream()
                .map(reference -> "/" + reference.getPropertyName().replace("~", "~0").replace("/", "~1"))
                .collect(Collectors.joining());
    }

    /** The first value of each parameter by name, still encoded; an empty value for a parameter without one. */
    private static Map<String, String> parametersOf(Optional<String> query) {
        Map<String, String> parameters = new HashMap<>();
        for (String parameter : query.map(value -> value.split("&")).orElse(new String[0])) {
            String[] nameAndValue = parameter.split("=", 2);
            parameters.putIfAbsent(nameAndValue[0], nameAndValue.length > 1 ? nameAndValue[1] : "");
        }
        return parameters;
    }

    /** What the rule finds in the value, decoded; or, if it is not validly encoded, that. */
    private static Optional<Violation> decodedThen(String name, String encoded, Function<String, Optional<Violation>> rule) {
        return decoded(encoded).map(rule).orElseGet(() -> Optional.of(new Violation("is not validly percent-encoded", name)));
    }

    private static Optional<String> decoded(String encoded) {
        try {
            return Optional.of(UriUtils.decode(encoded, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException notEncoded) {
            return Optional.empty();
        }
    }

    private static Optional<Violation> pattern(String name, Map<String, String> values, String pattern) {
        return decodedThen(name, values.get(name), value -> matching(name, value, pattern));
    }

    private static Optional<Violation> required(String name, Map<String, String> query, String pattern) {
        return query.containsKey(name) ? pattern(name, query, pattern) : Optional.of(new Violation("is required", name));
    }

    private static Optional<Violation> matching(String name, String value, String pattern) {
        return value.matches(pattern) ? Optional.empty() : Optional.of(new Violation("must match \"" + pattern + "\"", name));
    }

    /** An optional integer parameter, at least the minimum and, if there is one, at most the maximum. */
    private static Optional<Violation> integer(String name, Map<String, String> query, int minimum, Integer maximum) {
        return query.containsKey(name) ? decodedThen(name, query.get(name), value -> bounded(name, value, minimum, maximum)) : Optional.empty();
    }

    private static Optional<Violation> bounded(String name, String text, int minimum, Integer maximum) {
        BigInteger value;
        try {
            value = new BigInteger(text);
        } catch (NumberFormatException notAnInteger) {
            return Optional.of(new Violation("must be an integer", name));
        }
        if (value.compareTo(BigInteger.valueOf(minimum)) < 0) {
            return Optional.of(new Violation("must be greater than or equal to " + minimum, name));
        }
        if (maximum != null && value.compareTo(BigInteger.valueOf(maximum)) > 0) {
            return Optional.of(new Violation("must be less than or equal to " + maximum, name));
        }
        return Optional.empty();
    }

    /** Valid without violations; otherwise invalid, with the violations in order of where they are. */
    private static Validation validation(Stream<Optional<Violation>> violations) {
        List<Violation> found = violations.flatMap(Optional::stream)
                .sorted(Comparator.comparing(Violation::context).thenComparing(Violation::message))
                .toList();
        return found.isEmpty() ? new Validation.Valid() : new Validation.Invalid(DETAIL, found);
    }
}
