package com.bootcamp.capacidad.r2dbc.adapter;

import com.bootcamp.capacidad.model.capacidad.Capacidad;
import com.bootcamp.capacidad.model.capacidad.Direccion;
import com.bootcamp.capacidad.model.capacidad.gateways.CapacidadRepository;
import com.bootcamp.capacidad.r2dbc.entity.CapacidadEntity;
import com.bootcamp.capacidad.r2dbc.helper.ReactiveAdapterOperations;
import com.bootcamp.capacidad.r2dbc.repository.CapacidadR2dbcRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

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

    @Override
    public Mono<Void> deleteAllByIds(List<Long> ids) {
        return repository.deleteAllById(ids);
    }

    @Override
    public Flux<Capacidad> findPageOrdenadaPorNombre(int page, int size, Direccion direccion) {
        Sort orden = Sort.by(Sort.Direction.valueOf(direccion.name()), "nombre").and(Sort.by("id"));
        return repository.findAllBy(PageRequest.of(page, size, orden)).map(this::toEntity);
    }

    @Override
    public Flux<Capacidad> findAllByIds(List<Long> ids) {
        return repository.findAllById(ids).map(this::toEntity);
    }

    @Override
    public Flux<Long> findIdsExistentes(List<Long> ids) {
        return repository.findAllById(ids).map(CapacidadEntity::getId);
    }

    @Override
    public Mono<Long> count() {
        return repository.count();
    }
}
