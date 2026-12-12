package com.arc_e_tect.familyties.mfa.application.port.inbound;

import com.arc_e_tect.familyties.mfa.application.port.inbound.command.HandleRequestCommand;
import com.arc_e_tect.familyties.mfa.application.port.inbound.result.HandleRequestResult;

/** Handles a request of the micro-frontend, by forwarding it to the microservice behind the adapter. */
public interface HandleRequestUseCase {

    HandleRequestResult handle(HandleRequestCommand command);
}
