package com.bootcamp.capacidad.model.transaccion.gateways;

import reactor.core.publisher.Mono;

public interface TransaccionGateway {
    // Ejecuta la operacion completa en una transaccion: si falla, se revierte todo
    <T> Mono<T> ejecutar(Mono<T> operacion);
}
