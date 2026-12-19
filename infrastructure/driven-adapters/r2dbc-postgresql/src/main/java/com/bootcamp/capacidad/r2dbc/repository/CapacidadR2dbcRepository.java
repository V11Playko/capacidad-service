package com.bootcamp.capacidad.r2dbc.repository;

import com.bootcamp.capacidad.r2dbc.entity.CapacidadEntity;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface CapacidadR2dbcRepository extends ReactiveCrudRepository<CapacidadEntity, Long>,
        ReactiveQueryByExampleExecutor<CapacidadEntity> {
}
