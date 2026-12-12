package com.arc_e_tect.familyties.mfa.application.domain.service;

import java.util.Objects;

import com.arc_e_tect.familyties.mfa.application.domain.model.HeaderAllowList;
import com.arc_e_tect.familyties.mfa.application.domain.model.MicroserviceAnswer;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedRequest;
import com.arc_e_tect.familyties.mfa.application.port.inbound.HandleRequestUseCase;
import com.arc_e_tect.familyties.mfa.application.port.inbound.command.HandleRequestCommand;
import com.arc_e_tect.familyties.mfa.application.port.inbound.result.HandleRequestResult;
import com.arc_e_tect.familyties.mfa.application.port.outbound.Microservice;

/**
 * Forwards a request of the micro-frontend to the microservice, and answers with whatever the
 * microservice answers, its status included. Only the headers the allow lists admit cross the adapter,
 * in either direction.
 */
public class HandleRequestService implements HandleRequestUseCase {

    private final Microservice microservice;

    public HandleRequestService(Microservice microservice) {
        this.microservice = Objects.requireNonNull(microservice, "microservice");
    }

    @Override
    public HandleRequestResult handle(HandleRequestCommand command) {
        ProxiedRequest request = new ProxiedRequest(command.method(), command.path(), command.query(),
                HeaderAllowList.REQUEST.keep(command.headers()), command.body());
        return switch (microservice.forward(request)) {
            case MicroserviceAnswer.Answered(var response) ->
                    new HandleRequestResult.Answered(response.status(), HeaderAllowList.RESPONSE.keep(response.headers()), response.body());
            case MicroserviceAnswer.Unreachable() -> new HandleRequestResult.Unreachable();
        };
    }
}
