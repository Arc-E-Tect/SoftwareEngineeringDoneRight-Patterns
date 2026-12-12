package com.arc_e_tect.familyties.mfa.application.domain.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.arc_e_tect.familyties.mfa.application.domain.model.ContentNegotiation;
import com.arc_e_tect.familyties.mfa.application.domain.model.HeaderAllowList;
import com.arc_e_tect.familyties.mfa.application.domain.model.MicroserviceAnswer;
import com.arc_e_tect.familyties.mfa.application.domain.model.ProxiedRequest;
import com.arc_e_tect.familyties.mfa.application.domain.model.Routing;
import com.arc_e_tect.familyties.mfa.application.domain.model.RoutingStrategy;
import com.arc_e_tect.familyties.mfa.application.domain.model.Validation;
import com.arc_e_tect.familyties.mfa.application.port.inbound.HandleRequestUseCase;
import com.arc_e_tect.familyties.mfa.application.port.inbound.command.HandleRequestCommand;
import com.arc_e_tect.familyties.mfa.application.port.inbound.result.HandleRequestResult;
import com.arc_e_tect.familyties.mfa.application.port.outbound.Microservice;
import com.arc_e_tect.familyties.mfa.application.port.outbound.RequestValidator;

/**
 * Routes a request of the micro-frontend to the microservice's operation, checks it against the contract,
 * forwards it, and answers with whatever the microservice answers, its status included. Only the headers
 * the allow lists admit cross the adapter, in either direction. A request that no route has, or that
 * breaks the contract, is answered without asking the microservice.
 */
public class HandleRequestService implements HandleRequestUseCase {

    private final Microservice microservice;
    private final RoutingStrategy routing;
    private final List<RequestValidator> validators;

    public HandleRequestService(Microservice microservice, RoutingStrategy routing, List<RequestValidator> validators) {
        this.microservice = Objects.requireNonNull(microservice, "microservice");
        this.routing = Objects.requireNonNull(routing, "routing");
        this.validators = List.copyOf(validators);
    }

    @Override
    public HandleRequestResult handle(HandleRequestCommand command) {
        return switch (routing.route(command.method(), command.path(), command.query())) {
            case Routing.Routed routed -> handle(command, routed);
            case Routing.NotFound() -> new HandleRequestResult.NotFound();
            case Routing.MethodNotAllowed(var allowed) -> new HandleRequestResult.MethodNotAllowed(allowed);
        };
    }

    /** The first refusal: of the media types, then of each validator in turn; or, without one, the microservice's answer. */
    private HandleRequestResult handle(HandleRequestCommand command, Routing.Routed routed) {
        Map<String, List<String>> headers = HeaderAllowList.REQUEST.keep(command.headers());
        ProxiedRequest request = new ProxiedRequest(command.method(), command.path(), command.query(), headers, command.body());
        Stream<Supplier<Validation>> checks = Stream.concat(
                Stream.of(() -> ContentNegotiation.check(headers, command.body())),
                validators.stream().map(validator -> () -> validator.validate(routed.operation(), routed.values(), request)));
        return checks.map(Supplier::get)
                .map(HandleRequestService::refusal)
                .flatMap(Optional::stream)
                .findFirst()
                .orElseGet(() -> forward(new ProxiedRequest(command.method(), routed.path(), routed.query(), headers, command.body())));
    }

    private static Optional<HandleRequestResult> refusal(Validation validation) {
        return switch (validation) {
            case Validation.Valid() -> Optional.empty();
            case Validation.Invalid(var detail, var violations) -> Optional.of(new HandleRequestResult.Invalid(detail,
                    violations.stream().map(violation -> new HandleRequestResult.Invalid.Error(violation.message(), violation.context())).toList()));
            case Validation.NotAcceptable() -> Optional.of(new HandleRequestResult.NotAcceptable());
            case Validation.UnsupportedMediaType() -> Optional.of(new HandleRequestResult.UnsupportedMediaType());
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
