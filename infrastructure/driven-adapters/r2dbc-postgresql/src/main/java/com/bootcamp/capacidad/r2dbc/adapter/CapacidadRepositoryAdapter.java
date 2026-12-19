package com.bootcamp.capacidad.r2dbc.adapter;

import com.bootcamp.capacidad.model.capacidad.Capacidad;
import com.bootcamp.capacidad.model.capacidad.gateways.CapacidadRepository;
import com.bootcamp.capacidad.r2dbc.entity.CapacidadEntity;
import com.bootcamp.capacidad.r2dbc.helper.ReactiveAdapterOperations;
import com.bootcamp.capacidad.r2dbc.repository.CapacidadR2dbcRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class CapacidadRepositoryAdapter extends ReactiveAdapterOperations<Capacidad, CapacidadEntity, Long, CapacidadR2dbcRepository>
        implements CapacidadRepository {

    public CapacidadRepositoryAdapter(CapacidadR2dbcRepository repository, ObjectMapper mapper) {
        super(repository, mapper, entity -> mapper.map(entity, Capacidad.class));
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return repository.deleteById(id);
    }
}
