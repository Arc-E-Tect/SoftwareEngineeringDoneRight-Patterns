package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * One operation of the micro-frontend's contract, by its operation id, and the microservice's operation
 * it is answered by.
 *
 * <p>The templates are paths whose segments in braces, such as {@code {achternaam}}, each match one
 * non-empty segment; the target takes the values by name, still encoded. The query parameters the
 * operation declares are renamed, with their values unchanged, and any other parameter is dropped.
 */
public record Route(String operation, String method, String from, String to, Map<String, String> queryNames) {

    public Route {
        Objects.requireNonNull(operation, "operation");
        Objects.requireNonNull(method, "method");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        queryNames = Map.copyOf(queryNames);
        List<String> fromSegments = List.of(from.split("/", -1));
        for (String segment : to.split("/", -1)) {
            if (isVariable(segment) && !fromSegments.contains(segment)) {
                throw new IllegalArgumentException("The target " + to + " has a value its template " + from + " does not: " + segment);
            }
        }
    }

    /** The path's values by name, without braces and still encoded, if the path matches the template. */
    public Optional<Map<String, String>> valuesFor(String path) {
        String[] template = from.split("/", -1);
        String[] segments = path.split("/", -1);
        if (template.length != segments.length) {
            return Optional.empty();
        }
        Map<String, String> values = new HashMap<>();
        for (int index = 0; index < template.length; index++) {
            if (isVariable(template[index])) {
                if (segments[index].isEmpty()) {
                    return Optional.empty();
                }
                values.put(nameOf(template[index]), segments[index]);
            } else if (!template[index].equals(segments[index])) {
                return Optional.empty();
            }
        }
        return Optional.of(values);
    }

    /** The microservice's path, with the values a path matching the template gave. */
    public String pathWith(Map<String, String> values) {
        return Arrays.stream(to.split("/", -1))
                .map(segment -> isVariable(segment) ? values.get(nameOf(segment)) : segment)
                .collect(Collectors.joining("/"));
    }

    /** The microservice's query for this query: the declared parameters, renamed; none if it keeps none. */
    public Optional<String> queryFor(Optional<String> query) {
        List<String> kept = new ArrayList<>();
        for (String parameter : query.map(value -> value.split("&")).orElse(new String[0])) {
            String[] nameAndValue = parameter.split("=", 2);
            if (queryNames.containsKey(nameAndValue[0])) {
                kept.add(queryNames.get(nameAndValue[0]) + (nameAndValue.length > 1 ? "=" + nameAndValue[1] : ""));
            }
        }
        return kept.isEmpty() ? Optional.empty() : Optional.of(String.join("&", kept));
    }

    private static boolean isVariable(String segment) {
        return segment.startsWith("{") && segment.endsWith("}");
    }

    private static String nameOf(String variable) {
        return variable.substring(1, variable.length() - 1);
    }
}
