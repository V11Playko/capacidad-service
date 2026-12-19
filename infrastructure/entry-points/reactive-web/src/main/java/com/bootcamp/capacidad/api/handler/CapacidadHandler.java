package com.bootcamp.capacidad.api.handler;

import com.bootcamp.capacidad.api.dto.request.CapacidadRequestDto;
import com.bootcamp.capacidad.api.mapper.ICapacidadRequestMapper;
import com.bootcamp.capacidad.api.mapper.ICapacidadResponseMapper;
import com.bootcamp.capacidad.model.capacidad.CampoOrden;
import com.bootcamp.capacidad.model.capacidad.ConsultaCapacidades;
import com.bootcamp.capacidad.model.capacidad.Direccion;
import com.bootcamp.capacidad.model.exception.PaginaInvalidaException;
import com.bootcamp.capacidad.usecase.capacidad.CapacidadUseCase;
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
public class CapacidadHandler {

    private static final String IDS_PARAM = "ids";
    private static final String PAGE_PARAM = "page";
    private static final String SIZE_PARAM = "size";
    private static final String SORT_BY_PARAM = "sortBy";
    private static final String DIRECTION_PARAM = "direction";
    private static final String PAGE_POR_DEFECTO = "0";
    private static final String SIZE_POR_DEFECTO = "10";
    private static final String SORT_BY_POR_DEFECTO = "nombre";
    private static final String DIRECTION_POR_DEFECTO = "asc";

    private final CapacidadUseCase capacidadUseCase;
    private final ICapacidadRequestMapper capacidadRequestMapper;
    private final ICapacidadResponseMapper capacidadResponseMapper;

    public Mono<ServerResponse> registrarCapacidad(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(CapacidadRequestDto.class)
                .map(capacidadRequestMapper::toCapacidad)
                .flatMap(capacidadUseCase::registrar)
                .then(ServerResponse.status(201).build());
    }

    public Mono<ServerResponse> listarCapacidades(ServerRequest serverRequest) {
        return Mono.fromCallable(() -> leerConsulta(serverRequest))
                .flatMap(capacidadUseCase::listar)
                .map(capacidadResponseMapper::toPaginaResponse)
                .flatMap(pagina -> ServerResponse.ok().bodyValue(pagina));
    }

    public Mono<ServerResponse> consultarCapacidadesExistentes(ServerRequest serverRequest) {
        return Mono.fromCallable(() -> leerIds(serverRequest))
                .flatMapMany(capacidadUseCase::consultarExistentes)
                .collectList()
                .flatMap(existentes -> ServerResponse.ok().bodyValue(existentes));
    }

    private List<Long> leerIds(ServerRequest serverRequest) {
        String ids = serverRequest.queryParam(IDS_PARAM)
                .orElseThrow(() -> new ServerWebInputException(IDS_PARAM));
        try {
            return Arrays.stream(ids.split(",")).map(String::trim).map(Long::valueOf).toList();
        } catch (NumberFormatException e) {
            throw new ServerWebInputException(IDS_PARAM);
        }
    }

    private ConsultaCapacidades leerConsulta(ServerRequest serverRequest) {
        return ConsultaCapacidades.builder()
                .page(leerEntero(serverRequest, PAGE_PARAM, PAGE_POR_DEFECTO))
                .size(leerEntero(serverRequest, SIZE_PARAM, SIZE_POR_DEFECTO))
                .campoOrden(CampoOrden.desde(serverRequest.queryParam(SORT_BY_PARAM).orElse(SORT_BY_POR_DEFECTO)))
                .direccion(Direccion.desde(serverRequest.queryParam(DIRECTION_PARAM).orElse(DIRECTION_POR_DEFECTO)))
                .build();
    }

    private int leerEntero(ServerRequest serverRequest, String nombre, String valorPorDefecto) {
        try {
            return Integer.parseInt(serverRequest.queryParam(nombre).orElse(valorPorDefecto));
        } catch (NumberFormatException e) {
            throw new PaginaInvalidaException();
        }
    }
}
