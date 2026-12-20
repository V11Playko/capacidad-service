package com.bootcamp.capacidad.api.handler;

import com.bootcamp.capacidad.api.dto.request.CapacidadBootcampRequestDto;
import com.bootcamp.capacidad.api.mapper.IBootcampCapacidadesResponseMapper;
import com.bootcamp.capacidad.model.capacidad.Direccion;
import com.bootcamp.capacidad.model.exception.PaginaInvalidaException;
import com.bootcamp.capacidad.usecase.capacidadbootcamp.CapacidadBootcampUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CapacidadBootcampHandler {

    private static final String ID_BOOTCAMP_VARIABLE = "idBootcamp";
    private static final String IDS_BOOTCAMP_PARAM = "idsBootcamp";
    private static final String PAGE_PARAM = "page";
    private static final String SIZE_PARAM = "size";
    private static final String DIRECTION_PARAM = "direction";

    private final CapacidadBootcampUseCase capacidadBootcampUseCase;
    private final IBootcampCapacidadesResponseMapper bootcampCapacidadesResponseMapper;

    public Mono<ServerResponse> asociarCapacidades(ServerRequest serverRequest) {
        return Mono.fromCallable(() -> leerIdBootcamp(serverRequest))
                .flatMap(idBootcamp -> serverRequest.bodyToMono(CapacidadBootcampRequestDto.class)
                        .flatMap(request -> capacidadBootcampUseCase.asociar(idBootcamp, request.getIdsCapacidades())))
                .then(ServerResponse.status(201).build());
    }

    public Mono<ServerResponse> liberarCapacidades(ServerRequest serverRequest) {
        return Mono.fromCallable(() -> leerIdBootcamp(serverRequest))
                .flatMap(capacidadBootcampUseCase::liberar)
                .then(ServerResponse.noContent().build());
    }

    public Mono<ServerResponse> consultarCapacidadesPorBootcamps(ServerRequest serverRequest) {
        return Mono.fromCallable(() -> leerIdsBootcamp(serverRequest))
                .flatMapMany(capacidadBootcampUseCase::consultarPorBootcamps)
                .map(bootcampCapacidadesResponseMapper::toResponse)
                .collectList()
                .flatMap(respuesta -> ServerResponse.ok().bodyValue(respuesta));
    }

    public Mono<ServerResponse> consultarBootcampsOrdenadosPorCantidad(ServerRequest serverRequest) {
        return Mono.fromCallable(() -> Direccion.desde(serverRequest.queryParam(DIRECTION_PARAM).orElse("asc")))
                .flatMapMany(direccion -> capacidadBootcampUseCase.consultarOrdenadasPorCantidad(direccion,
                        leerEntero(serverRequest, PAGE_PARAM, "0"), leerEntero(serverRequest, SIZE_PARAM, "10")))
                .map(bootcampCapacidadesResponseMapper::toResponse)
                .collectList()
                .flatMap(respuesta -> ServerResponse.ok().bodyValue(respuesta));
    }

    private List<Long> leerIdsBootcamp(ServerRequest serverRequest) {
        String ids = serverRequest.queryParam(IDS_BOOTCAMP_PARAM).orElse("");
        if (ids.isBlank()) {
            return List.of();
        }
        try {
            return Arrays.stream(ids.split(",")).map(String::trim).map(Long::valueOf).toList();
        } catch (NumberFormatException e) {
            throw new ServerWebInputException(IDS_BOOTCAMP_PARAM);
        }
    }

    private int leerEntero(ServerRequest serverRequest, String nombre, String valorPorDefecto) {
        try {
            return Integer.parseInt(serverRequest.queryParam(nombre).orElse(valorPorDefecto));
        } catch (NumberFormatException e) {
            throw new PaginaInvalidaException();
        }
    }

    private Long leerIdBootcamp(ServerRequest serverRequest) {
        try {
            return Long.valueOf(serverRequest.pathVariable(ID_BOOTCAMP_VARIABLE));
        } catch (NumberFormatException e) {
            throw new ServerWebInputException(ID_BOOTCAMP_VARIABLE);
        }
    }
}
