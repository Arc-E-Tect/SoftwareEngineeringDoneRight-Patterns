package com.arc_e_tect.familyties.mfa.application.domain.service;

import java.util.Objects;

import com.arc_e_tect.familyties.mfa.application.domain.model.HeaderAllowList;
import com.arc_e_tect.familyties.mfa.application.domain.model.MicroserviceAnswer;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedRequest;
import com.arc_e_tect.familyties.mfa.application.domain.model.Routing;
import com.arc_e_tect.familyties.mfa.application.domain.model.RoutingStrategy;
import com.arc_e_tect.familyties.mfa.application.port.inbound.HandleRequestUseCase;
import com.arc_e_tect.familyties.mfa.application.port.inbound.command.HandleRequestCommand;
import com.arc_e_tect.familyties.mfa.application.port.inbound.result.HandleRequestResult;
import com.arc_e_tect.familyties.mfa.application.port.outbound.Microservice;

/**
 * Routes a request of the micro-frontend to the microservice's operation, forwards it, and answers with
 * whatever the microservice answers, its status included. Only the headers the allow lists admit cross
 * the adapter, in either direction. A request that no route has is answered without asking the
 * microservice.
 */
public class HandleRequestService implements HandleRequestUseCase {

    private final Microservice microservice;
    private final RoutingStrategy routing;

    public HandleRequestService(Microservice microservice, RoutingStrategy routing) {
        this.microservice = Objects.requireNonNull(microservice, "microservice");
        this.routing = Objects.requireNonNull(routing, "routing");
    }

    @Override
    public HandleRequestResult handle(HandleRequestCommand command) {
        return switch (routing.route(command.method(), command.path(), command.query())) {
            case Routing.Routed(var path, var query) -> forward(new ProxiedRequest(command.method(), path, query,
                    HeaderAllowList.REQUEST.keep(command.headers()), command.body()));
            case Routing.NotFound() -> new HandleRequestResult.NotFound();
            case Routing.MethodNotAllowed(var allowed) -> new HandleRequestResult.MethodNotAllowed(allowed);
        };
    }

    private HandleRequestResult forward(ProxiedRequest request) {
        return switch (microservice.forward(request)) {
            case MicroserviceAnswer.Answered(var response) ->
                    new HandleRequestResult.Answered(response.status(), HeaderAllowList.RESPONSE.keep(response.headers()), response.body());
            case MicroserviceAnswer.Unreachable() -> new HandleRequestResult.Unreachable();
        };
    }
}
