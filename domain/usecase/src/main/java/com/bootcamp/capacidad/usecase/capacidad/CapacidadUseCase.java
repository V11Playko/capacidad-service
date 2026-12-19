package com.bootcamp.capacidad.usecase.capacidad;

import com.bootcamp.capacidad.model.capacidad.Capacidad;
import com.bootcamp.capacidad.model.capacidad.gateways.CapacidadRepository;
import com.bootcamp.capacidad.model.exception.DescripcionObligatoriaException;
import com.bootcamp.capacidad.model.exception.NombreObligatorioException;
import com.bootcamp.capacidad.model.exception.TecnologiaNoExisteException;
import com.bootcamp.capacidad.model.exception.TecnologiasMaximasException;
import com.bootcamp.capacidad.model.exception.TecnologiasMinimasException;
import com.bootcamp.capacidad.model.exception.TecnologiasRepetidasException;
import com.bootcamp.capacidad.model.tecnologia.gateways.TecnologiaGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;

@RequiredArgsConstructor
public class CapacidadUseCase {

    private static final int MIN_TECNOLOGIAS = 3;
    private static final int MAX_TECNOLOGIAS = 20;

    private final CapacidadRepository capacidadRepository;
    private final TecnologiaGateway tecnologiaGateway;

    public Mono<Capacidad> registrar(Capacidad capacidad) {
        return Mono.fromCallable(() -> validar(capacidad))
                .flatMap(valida -> tecnologiaGateway.existenTodas(valida.getIdsTecnologias())
                        .flatMap(existen -> Boolean.TRUE.equals(existen)
                                ? guardarYAsociar(valida)
                                : Mono.error(new TecnologiaNoExisteException())));
    }

    private Mono<Capacidad> guardarYAsociar(Capacidad capacidad) {
        return capacidadRepository.save(capacidad)
                .flatMap(guardada -> tecnologiaGateway.asociar(guardada.getId(), capacidad.getIdsTecnologias())
                        .thenReturn(guardada)
                        .onErrorResume(error -> capacidadRepository.deleteById(guardada.getId())
                                .then(Mono.error(error))));
    }

    private Capacidad validar(Capacidad capacidad) {
        String nombre = capacidad.getNombre() == null ? "" : capacidad.getNombre().trim();
        String descripcion = capacidad.getDescripcion() == null ? "" : capacidad.getDescripcion().trim();
        List<Long> ids = capacidad.getIdsTecnologias() == null ? List.of() : capacidad.getIdsTecnologias();

        if (nombre.isEmpty()) {
            throw new NombreObligatorioException();
        }
        if (descripcion.isEmpty()) {
            throw new DescripcionObligatoriaException();
        }
        if (ids.size() < MIN_TECNOLOGIAS) {
            throw new TecnologiasMinimasException();
        }
        if (ids.size() > MAX_TECNOLOGIAS) {
            throw new TecnologiasMaximasException();
        }
        if (ids.stream().distinct().count() != ids.size()) {
            throw new TecnologiasRepetidasException();
        }
        capacidad.setNombre(nombre);
        capacidad.setDescripcion(descripcion);
        return capacidad;
    }
}
