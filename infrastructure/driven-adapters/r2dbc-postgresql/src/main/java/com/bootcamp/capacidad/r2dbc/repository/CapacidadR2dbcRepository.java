package com.bootcamp.capacidad.r2dbc.repository;

import com.bootcamp.capacidad.r2dbc.entity.CapacidadEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface CapacidadR2dbcRepository extends ReactiveCrudRepository<CapacidadEntity, Long>,
        ReactiveQueryByExampleExecutor<CapacidadEntity> {

    Flux<CapacidadEntity> findAllBy(Pageable pageable);
}
