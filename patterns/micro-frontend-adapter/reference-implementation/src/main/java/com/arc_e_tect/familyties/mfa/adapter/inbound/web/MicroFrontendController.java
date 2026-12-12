package com.arc_e_tect.familyties.mfa.adapter.inbound.web;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arc_e_tect.familyties.mfa.application.port.inbound.HandleRequestUseCase;
import com.arc_e_tect.familyties.mfa.application.port.inbound.command.HandleRequestCommand;
import com.arc_e_tect.familyties.mfa.application.port.inbound.result.HandleRequestResult;

import jakarta.servlet.http.HttpServletRequest;

/**
 * The micro-frontend's entry into the adapter: every request under the contract's base path, whatever
 * its method, handed to the use case as it came, and answered with what the use case answers.
 */
@RestController
public class MicroFrontendController {

    private final HandleRequestUseCase useCase;

    public MicroFrontendController(HandleRequestUseCase useCase) {
        this.useCase = Objects.requireNonNull(useCase, "useCase");
    }

    @RequestMapping({"/v1/familiebanden", "/v1/familiebanden/**"})
    public ResponseEntity<String> handle(HttpServletRequest request, @RequestBody(required = false) String body) {
        HandleRequestCommand command = new HandleRequestCommand(request.getMethod(), request.getRequestURI(),
                Optional.ofNullable(request.getQueryString()), headersOf(request), Objects.requireNonNullElse(body, ""));
        return switch (useCase.handle(command)) {
            case HandleRequestResult.Answered answered -> ResponseEntity.status(answered.status())
                    .headers(headers -> answered.headers().forEach(headers::addAll))
                    .body(answered.body());
            case HandleRequestResult.Failed failed -> throw AdapterProblems.failed(failed.status(), failed.detail());
            case HandleRequestResult.Untranslatable() -> throw AdapterProblems.untranslatable();
            case HandleRequestResult.TimedOut() -> throw AdapterProblems.gatewayTimeout();
            case HandleRequestResult.Unreachable() -> throw AdapterProblems.badGateway();
            case HandleRequestResult.NotFound() -> throw AdapterProblems.notFound();
            case HandleRequestResult.MethodNotAllowed(var allowed) -> throw AdapterProblems.methodNotAllowed(request.getMethod(), allowed);
            case HandleRequestResult.Invalid(var detail, var errors) -> throw AdapterProblems.invalidRequest(detail,
                    errors.stream().map(error -> new AdapterProblems.Error(error.message(), error.context())).toList());
            case HandleRequestResult.NotAcceptable() -> throw AdapterProblems.notAcceptable();
            case HandleRequestResult.UnsupportedMediaType() -> throw AdapterProblems.unsupportedMediaType();
        };
    }

    private static Map<String, List<String>> headersOf(HttpServletRequest request) {
        Map<String, List<String>> headers = new LinkedHashMap<>();
        for (String name : Collections.list(request.getHeaderNames())) {
            headers.put(name, Collections.list(request.getHeaders(name)));
        }
        return headers;
    }
}
