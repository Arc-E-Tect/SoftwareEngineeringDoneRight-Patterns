package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The headers that may cross the adapter: what the contract declares, and nothing else, so that no
 * session, token or trace of one side reaches the other.
 *
 * <p>Names are matched in any case, as HTTP does, and kept under the allow list's spelling.
 */
public record HeaderAllowList(List<String> names) {

    /** What a request of the micro-frontend may tell the microservice: its content type, and what it accepts. */
    public static final HeaderAllowList REQUEST = new HeaderAllowList(List.of("Content-Type", "Accept"));

    /** What a response of the microservice may tell the micro-frontend: its content type. */
    public static final HeaderAllowList RESPONSE = new HeaderAllowList(List.of("Content-Type"));

    public HeaderAllowList {
        names = List.copyOf(names);
    }

    /** The headers this allow list admits, with their values; a header without a value is left out. */
    public Map<String, List<String>> keep(Map<String, List<String>> headers) {
        Map<String, List<String>> kept = new LinkedHashMap<>();
        for (String name : names) {
            List<String> values = headers.entrySet().stream()
                    .filter(header -> header.getKey().equalsIgnoreCase(name))
                    .flatMap(header -> header.getValue().stream())
                    .toList();
            if (!values.isEmpty()) {
                kept.put(name, values);
            }
        }
        return Headers.copyOf(kept);
    }
}
