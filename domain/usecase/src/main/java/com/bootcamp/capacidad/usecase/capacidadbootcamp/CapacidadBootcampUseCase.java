package com.bootcamp.capacidad.usecase.capacidadbootcamp;

import com.bootcamp.capacidad.model.capacidadbootcamp.CapacidadBootcamp;
import com.bootcamp.capacidad.model.capacidadbootcamp.gateways.CapacidadBootcampRepository;
import com.bootcamp.capacidad.model.exception.CapacidadesRequeridasException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;

@RequiredArgsConstructor
public class CapacidadBootcampUseCase {

    private final CapacidadBootcampRepository capacidadBootcampRepository;

    // HU04: guarda los vinculos de un bootcamp con sus capacidades
    public Mono<Void> asociar(Long idBootcamp, List<Long> idsCapacidades) {
        if (idsCapacidades == null || idsCapacidades.isEmpty()) {
            return Mono.error(new CapacidadesRequeridasException());
        }
        List<CapacidadBootcamp> vinculos = idsCapacidades.stream()
                .map(idCapacidad -> CapacidadBootcamp.builder()
                        .idCapacidad(idCapacidad)
                        .idBootcamp(idBootcamp)
                        .build())
                .toList();
        return capacidadBootcampRepository.saveAll(vinculos);
    }
}
