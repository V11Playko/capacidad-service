package com.bootcamp.capacidad.model.capacidadbootcamp.gateways;

import com.bootcamp.capacidad.model.capacidad.Direccion;
import com.bootcamp.capacidad.model.capacidadbootcamp.CapacidadBootcamp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CapacidadBootcampRepository {
    // Guarda todos los vinculos o ninguno
    Mono<Void> saveAll(List<CapacidadBootcamp> vinculos);

    Flux<CapacidadBootcamp> findByBootcamps(List<Long> idsBootcamp);

    Flux<Long> findIdsBootcampOrdenadosPorCantidad(Direccion direccion, int page, int size);

    Mono<Void> deleteByBootcamp(Long idBootcamp);

    Flux<Long> findIdsCapacidadConVinculo(List<Long> idsCapacidad);
}
