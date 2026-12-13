package com.arc_e_tect.familyties.mfa.application.domain.model;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** HTTP headers as the core holds them: each name with its values, in a copy nothing can change. */
public final class Headers {

    private Headers() {
    }

    /** A copy of the headers, which keeps the values they have now and refuses any change. */
    public static Map<String, List<String>> copyOf(Map<String, List<String>> headers) {
        return headers.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, header -> List.copyOf(header.getValue())));
    }
}
