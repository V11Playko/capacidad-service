package com.bootcamp.capacidad.api.handler;

import com.bootcamp.capacidad.api.dto.request.CapacidadRequestDto;
import com.bootcamp.capacidad.api.mapper.ICapacidadRequestMapper;
import com.bootcamp.capacidad.usecase.capacidad.CapacidadUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CapacidadHandler {

    private final CapacidadUseCase capacidadUseCase;
    private final ICapacidadRequestMapper capacidadRequestMapper;

    public Mono<ServerResponse> registrarCapacidad(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(CapacidadRequestDto.class)
                .map(capacidadRequestMapper::toCapacidad)
                .flatMap(capacidadUseCase::registrar)
                .then(ServerResponse.status(201).build());
    }
}
