package com.bootcamp.capacidad.model.tecnologia.gateways;

import reactor.core.publisher.Mono;

import java.util.List;

public interface TecnologiaGateway {
    Mono<Boolean> existenTodas(List<Long> idsTecnologias);

    Mono<Void> asociar(Long idCapacidad, List<Long> idsTecnologias);
}
