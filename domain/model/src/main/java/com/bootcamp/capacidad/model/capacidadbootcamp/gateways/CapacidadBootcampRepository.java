package com.bootcamp.capacidad.model.capacidadbootcamp.gateways;

import com.bootcamp.capacidad.model.capacidadbootcamp.CapacidadBootcamp;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CapacidadBootcampRepository {
    // Guarda todos los vinculos o ninguno
    Mono<Void> saveAll(List<CapacidadBootcamp> vinculos);
}
