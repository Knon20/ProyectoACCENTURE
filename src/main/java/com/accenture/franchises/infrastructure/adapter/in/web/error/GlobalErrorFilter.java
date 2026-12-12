package com.accenture.franchises.infrastructure.adapter.in.web.error;

import com.accenture.franchises.domain.exception.DomainValidationException;
import com.accenture.franchises.domain.exception.ResourceNotFoundException;
import com.accenture.franchises.infrastructure.adapter.in.web.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Component
public class GlobalErrorFilter {

    public Mono<ServerResponse> handle(ServerRequest request, HandlerFunction<ServerResponse> next) {
        return next.handle(request)
                .onErrorResume(ResourceNotFoundException.class,
                        ex -> buildResponse(HttpStatus.NOT_FOUND, ex.getMessage()))
                .onErrorResume(DomainValidationException.class,
                        ex -> buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage()))
                .onErrorResume(ServerWebInputException.class,
                        ex -> buildResponse(HttpStatus.BAD_REQUEST, "Invalid request body"))
                .onErrorResume(Exception.class,
                        ex -> buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected internal error"));
    }

    private Mono<ServerResponse> buildResponse(HttpStatus status, String message) {
        ErrorResponse body = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message,
                Instant.now()
        );
        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body);
    }
}