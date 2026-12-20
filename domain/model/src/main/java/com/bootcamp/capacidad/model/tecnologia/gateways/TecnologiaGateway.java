package com.bootcamp.capacidad.model.tecnologia.gateways;

import com.bootcamp.capacidad.model.capacidad.Direccion;
import com.bootcamp.capacidad.model.tecnologia.TecnologiasDeCapacidad;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface TecnologiaGateway {
    Mono<Boolean> existenTodas(List<Long> idsTecnologias);

    Mono<Void> asociar(Long idCapacidad, List<Long> idsTecnologias);

    Flux<TecnologiasDeCapacidad> consultarPorCapacidades(List<Long> idsCapacidad);

    // Quita los vinculos de las capacidades borradas y elimina las tecnologias que quedan sin uso
    Mono<Void> liberar(List<Long> idsCapacidad);

    Flux<TecnologiasDeCapacidad> consultarOrdenadasPorCantidad(Direccion direccion, int page, int size);
}
