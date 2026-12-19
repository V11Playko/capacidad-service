package com.bootcamp.capacidad.r2dbc.repository;

import com.bootcamp.capacidad.r2dbc.entity.CapacidadBootcampEntity;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface CapacidadBootcampR2dbcRepository extends ReactiveCrudRepository<CapacidadBootcampEntity, Long>,
        ReactiveQueryByExampleExecutor<CapacidadBootcampEntity> {
}
