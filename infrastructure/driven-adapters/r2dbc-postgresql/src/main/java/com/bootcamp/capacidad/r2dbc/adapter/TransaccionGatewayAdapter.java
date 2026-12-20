package com.bootcamp.capacidad.r2dbc.adapter;

import com.bootcamp.capacidad.model.transaccion.gateways.TransaccionGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class TransaccionGatewayAdapter implements TransaccionGateway {

    private final TransactionalOperator transactionalOperator;

    @Override
    public <T> Mono<T> ejecutar(Mono<T> operacion) {
        return transactionalOperator.transactional(operacion);
    }
}
