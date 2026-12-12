package com.arc_e_tect.familyties.mfa.application.port.outbound;

import com.arc_e_tect.familyties.mfa.application.domain.model.MicroserviceAnswer;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedRequest;

/** The one microservice behind the adapter. */
public interface Microservice {

    /** Forwards the request, and says how it ended; it never throws for an answer it does not like. */
    MicroserviceAnswer forward(ProxiedRequest request);
}
