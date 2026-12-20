package com.bootcamp.capacidad.r2dbc.adapter;

import com.bootcamp.capacidad.model.capacidad.Direccion;
import com.bootcamp.capacidad.model.capacidadbootcamp.CapacidadBootcamp;
import com.bootcamp.capacidad.model.capacidadbootcamp.gateways.CapacidadBootcampRepository;
import com.bootcamp.capacidad.r2dbc.entity.CapacidadBootcampEntity;
import com.bootcamp.capacidad.r2dbc.helper.ReactiveAdapterOperations;
import com.bootcamp.capacidad.r2dbc.repository.CapacidadBootcampR2dbcRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
public class CapacidadBootcampRepositoryAdapter extends ReactiveAdapterOperations<CapacidadBootcamp, CapacidadBootcampEntity, Long, CapacidadBootcampR2dbcRepository>
        implements CapacidadBootcampRepository {

    private final TransactionalOperator transactionalOperator;

    public CapacidadBootcampRepositoryAdapter(CapacidadBootcampR2dbcRepository repository, ObjectMapper mapper,
                                              TransactionalOperator transactionalOperator) {
        super(repository, mapper, entity -> mapper.map(entity, CapacidadBootcamp.class));
        this.transactionalOperator = transactionalOperator;
    }

    // En una transaccion: si falla un vinculo no queda ninguno guardado
    @Override
    public Mono<Void> saveAll(List<CapacidadBootcamp> vinculos) {
        return transactionalOperator.transactional(saveAllEntities(Flux.fromIterable(vinculos)).then());
    }

    @Override
    public Mono<Void> deleteByBootcamp(Long idBootcamp) {
        return repository.deleteByBootcamp(idBootcamp).then();
    }

    @Override
    public Flux<Long> findIdsCapacidadConVinculo(List<Long> idsCapacidad) {
        return repository.findIdsCapacidadConVinculo(idsCapacidad);
    }

    @Override
    public Flux<CapacidadBootcamp> findByBootcamps(List<Long> idsBootcamp) {
        return repository.findByIdBootcampIn(idsBootcamp).map(this::toEntity);
    }

    @Override
    public Flux<Long> findIdsBootcampOrdenadosPorCantidad(Direccion direccion, int page, int size) {
        long offset = (long) page * size;
        return direccion == Direccion.ASC
                ? repository.findIdsBootcampOrdenadosPorCantidadAsc(size, offset)
                : repository.findIdsBootcampOrdenadosPorCantidadDesc(size, offset);
    }
}
