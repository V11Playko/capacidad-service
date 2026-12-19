package com.bootcamp.capacidad.model.capacidad.gateways;

import com.bootcamp.capacidad.model.capacidad.Capacidad;
import reactor.core.publisher.Mono;

public interface CapacidadRepository {
    Mono<Capacidad> save(Capacidad capacidad);

    Mono<Void> deleteById(Long id);
}
