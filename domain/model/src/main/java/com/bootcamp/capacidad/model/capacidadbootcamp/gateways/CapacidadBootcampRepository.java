package com.bootcamp.capacidad.model.capacidadbootcamp.gateways;

import com.bootcamp.capacidad.model.capacidad.Direccion;
import com.bootcamp.capacidad.model.capacidadbootcamp.CapacidadBootcamp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CapacidadBootcampRepository {
    // Guarda todos los vinculos o ninguno
    Mono<Void> saveAll(List<CapacidadBootcamp> vinculos);

    // Vinculos de los bootcamps pedidos
    Flux<CapacidadBootcamp> findByBootcamps(List<Long> idsBootcamp);

    // Ids de bootcamp de una pagina ordenada por cantidad de capacidades
    Flux<Long> findIdsBootcampOrdenadosPorCantidad(Direccion direccion, int page, int size);

    // Borra los vinculos de un bootcamp
    Mono<Void> deleteByBootcamp(Long idBootcamp);

    // De las capacidades pedidas, las que todavia tienen algun bootcamp vinculado
    Flux<Long> findIdsCapacidadConVinculo(List<Long> idsCapacidad);
}
