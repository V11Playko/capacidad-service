package com.bootcamp.capacidad.api.handler;

import com.bootcamp.capacidad.api.dto.request.CapacidadBootcampRequestDto;
import com.bootcamp.capacidad.usecase.capacidadbootcamp.CapacidadBootcampUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class CapacidadBootcampHandler {

    private static final String ID_BOOTCAMP_VARIABLE = "idBootcamp";

    private final CapacidadBootcampUseCase capacidadBootcampUseCase;

    public Mono<ServerResponse> asociarCapacidades(ServerRequest serverRequest) {
        return Mono.fromCallable(() -> leerIdBootcamp(serverRequest))
                .flatMap(idBootcamp -> serverRequest.bodyToMono(CapacidadBootcampRequestDto.class)
                        .flatMap(request -> capacidadBootcampUseCase.asociar(idBootcamp, request.getIdsCapacidades())))
                .then(ServerResponse.status(201).build());
    }

    private Long leerIdBootcamp(ServerRequest serverRequest) {
        try {
            return Long.valueOf(serverRequest.pathVariable(ID_BOOTCAMP_VARIABLE));
        } catch (NumberFormatException e) {
            throw new ServerWebInputException(ID_BOOTCAMP_VARIABLE);
        }
    }
}
