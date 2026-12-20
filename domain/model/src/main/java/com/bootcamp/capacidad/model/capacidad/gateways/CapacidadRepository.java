package com.bootcamp.capacidad.model.capacidad.gateways;

import com.bootcamp.capacidad.model.capacidad.Capacidad;
import com.bootcamp.capacidad.model.capacidad.Direccion;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CapacidadRepository {
    Mono<Capacidad> save(Capacidad capacidad);

    Mono<Void> deleteById(Long id);

    Mono<Void> deleteAllByIds(List<Long> ids);

    Flux<Capacidad> findPageOrdenadaPorNombre(int page, int size, Direccion direccion);

    Flux<Capacidad> findAllByIds(List<Long> ids);

    Flux<Long> findIdsExistentes(List<Long> ids);

    Mono<Long> count();
}
