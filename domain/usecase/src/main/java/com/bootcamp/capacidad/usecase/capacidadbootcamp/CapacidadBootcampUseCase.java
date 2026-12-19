package com.bootcamp.capacidad.usecase.capacidadbootcamp;

import com.bootcamp.capacidad.model.capacidad.Capacidad;
import com.bootcamp.capacidad.model.capacidad.CapacidadConTecnologias;
import com.bootcamp.capacidad.model.capacidad.Direccion;
import com.bootcamp.capacidad.model.capacidad.gateways.CapacidadRepository;
import com.bootcamp.capacidad.model.capacidadbootcamp.BootcampCapacidades;
import com.bootcamp.capacidad.model.capacidadbootcamp.CapacidadBootcamp;
import com.bootcamp.capacidad.model.capacidadbootcamp.gateways.CapacidadBootcampRepository;
import com.bootcamp.capacidad.model.exception.CapacidadesRequeridasException;
import com.bootcamp.capacidad.model.exception.PaginaInvalidaException;
import com.bootcamp.capacidad.model.tecnologia.Tecnologia;
import com.bootcamp.capacidad.model.tecnologia.TecnologiasDeCapacidad;
import com.bootcamp.capacidad.model.tecnologia.gateways.TecnologiaGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class CapacidadBootcampUseCase {

    private final CapacidadBootcampRepository capacidadBootcampRepository;
    private final CapacidadRepository capacidadRepository;
    private final TecnologiaGateway tecnologiaGateway;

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

    // HU05: capacidades (con sus tecnologias) de los bootcamps pedidos, en el mismo orden de los ids
    public Flux<BootcampCapacidades> consultarPorBootcamps(List<Long> idsBootcamp) {
        if (idsBootcamp == null || idsBootcamp.isEmpty()) {
            return Flux.empty();
        }
        return capacidadBootcampRepository.findByBootcamps(idsBootcamp)
                .collectList()
                .flatMapMany(vinculos -> vinculos.isEmpty()
                        ? Flux.empty()
                        : armar(idsBootcamp, vinculos));
    }

    // HU05: pagina de bootcamps ordenada por cantidad de capacidades
    public Flux<BootcampCapacidades> consultarOrdenadasPorCantidad(Direccion direccion, int page, int size) {
        if (page < 0 || size < 1) {
            return Flux.error(new PaginaInvalidaException());
        }
        return capacidadBootcampRepository.findIdsBootcampOrdenadosPorCantidad(direccion, page, size)
                .collectList()
                .flatMapMany(this::consultarPorBootcamps);
    }

    private Flux<BootcampCapacidades> armar(List<Long> idsBootcamp, List<CapacidadBootcamp> vinculos) {
        List<Long> idsCapacidad = vinculos.stream().map(CapacidadBootcamp::getIdCapacidad).distinct().toList();
        Mono<Map<Long, Capacidad>> capacidades = capacidadRepository.findAllByIds(idsCapacidad)
                .collectMap(Capacidad::getId);
        Mono<Map<Long, List<Tecnologia>>> tecnologias =
                tecnologiaGateway.consultarPorCapacidades(idsCapacidad)
                        .collectMap(TecnologiasDeCapacidad::getIdCapacidad, TecnologiasDeCapacidad::getTecnologias);

        return Mono.zip(capacidades, tecnologias)
                .flatMapMany(datos -> Flux.fromIterable(idsBootcamp)
                        .map(idBootcamp -> new BootcampCapacidades(idBootcamp, vinculos.stream()
                                .filter(vinculo -> vinculo.getIdBootcamp().equals(idBootcamp))
                                .map(CapacidadBootcamp::getIdCapacidad)
                                .filter(datos.getT1()::containsKey)
                                .map(idCapacidad -> new CapacidadConTecnologias(datos.getT1().get(idCapacidad),
                                        datos.getT2().getOrDefault(idCapacidad, List.of())))
                                .toList()))
                        .filter(bootcamp -> !bootcamp.getCapacidades().isEmpty()));
    }
}
