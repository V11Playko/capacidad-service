package com.bootcamp.capacidad.model.transaccion.gateways;

import reactor.core.publisher.Mono;

public interface TransaccionGateway {
    <T> Mono<T> ejecutar(Mono<T> operacion);
}
