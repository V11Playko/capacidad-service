package com.bootcamp.capacidad.usecase.capacidad;

import com.bootcamp.capacidad.model.capacidad.CampoOrden;
import com.bootcamp.capacidad.model.capacidad.Capacidad;
import com.bootcamp.capacidad.model.capacidad.CapacidadConTecnologias;
import com.bootcamp.capacidad.model.capacidad.ConsultaCapacidades;
import com.bootcamp.capacidad.model.capacidad.gateways.CapacidadRepository;
import com.bootcamp.capacidad.model.exception.DescripcionObligatoriaException;
import com.bootcamp.capacidad.model.exception.NombreObligatorioException;
import com.bootcamp.capacidad.model.exception.PaginaInvalidaException;
import com.bootcamp.capacidad.model.exception.TecnologiaNoExisteException;
import com.bootcamp.capacidad.model.exception.TecnologiasMaximasException;
import com.bootcamp.capacidad.model.exception.TecnologiasMinimasException;
import com.bootcamp.capacidad.model.exception.TecnologiasRepetidasException;
import com.bootcamp.capacidad.model.pagina.Pagina;
import com.bootcamp.capacidad.model.tecnologia.Tecnologia;
import com.bootcamp.capacidad.model.tecnologia.TecnologiasDeCapacidad;
import com.bootcamp.capacidad.model.tecnologia.gateways.TecnologiaGateway;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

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

    // HU04: ids que existen entre los pedidos
    public Flux<Long> consultarExistentes(List<Long> ids) {
        return capacidadRepository.findIdsExistentes(ids);
    }

    public Mono<Pagina<CapacidadConTecnologias>> listar(ConsultaCapacidades consulta) {
        return Mono.fromCallable(() -> validarConsulta(consulta))
                .flatMap(valida -> Mono.zip(buscarPagina(valida), capacidadRepository.count())
                        .map(resultado -> armarPagina(resultado.getT1(), resultado.getT2(), valida)));
    }

    private Mono<List<CapacidadConTecnologias>> buscarPagina(ConsultaCapacidades consulta) {
        return consulta.getCampoOrden() == CampoOrden.NOMBRE
                ? ordenadasPorNombre(consulta)
                : ordenadasPorCantidad(consulta);
    }

    private Mono<List<CapacidadConTecnologias>> ordenadasPorNombre(ConsultaCapacidades consulta) {
        return capacidadRepository.findPageOrdenadaPorNombre(consulta.getPage(), consulta.getSize(), consulta.getDireccion())
                .collectList()
                .flatMap(capacidades -> capacidades.isEmpty()
                        ? Mono.just(List.<CapacidadConTecnologias>of())
                        : tecnologiaGateway.consultarPorCapacidades(capacidades.stream().map(Capacidad::getId).toList())
                                .collectMap(TecnologiasDeCapacidad::getIdCapacidad, TecnologiasDeCapacidad::getTecnologias)
                                .map(tecnologias -> capacidades.stream()
                                        .map(capacidad -> conTecnologias(capacidad, tecnologias.get(capacidad.getId())))
                                        .toList()));
    }

    private Mono<List<CapacidadConTecnologias>> ordenadasPorCantidad(ConsultaCapacidades consulta) {
        return tecnologiaGateway.consultarOrdenadasPorCantidad(consulta.getDireccion(), consulta.getPage(), consulta.getSize())
                .collectList()
                .flatMap(orden -> orden.isEmpty()
                        ? Mono.just(List.<CapacidadConTecnologias>of())
                        : capacidadRepository.findAllByIds(orden.stream().map(TecnologiasDeCapacidad::getIdCapacidad).toList())
                                .collectMap(Capacidad::getId)
                                .map(capacidades -> armarEnOrden(orden, capacidades)));
    }

    private List<CapacidadConTecnologias> armarEnOrden(List<TecnologiasDeCapacidad> orden, Map<Long, Capacidad> capacidades) {
        return orden.stream()
                .filter(item -> capacidades.containsKey(item.getIdCapacidad()))
                .map(item -> conTecnologias(capacidades.get(item.getIdCapacidad()), item.getTecnologias()))
                .toList();
    }

    private CapacidadConTecnologias conTecnologias(Capacidad capacidad, List<Tecnologia> tecnologias) {
        return new CapacidadConTecnologias(capacidad, tecnologias == null ? List.of() : tecnologias);
    }

    private Pagina<CapacidadConTecnologias> armarPagina(List<CapacidadConTecnologias> contenido, long total, ConsultaCapacidades consulta) {
        int totalPaginas = (int) Math.ceil((double) total / consulta.getSize());
        return new Pagina<>(contenido, consulta.getPage(), consulta.getSize(), total, totalPaginas);
    }

    private ConsultaCapacidades validarConsulta(ConsultaCapacidades consulta) {
        if (consulta.getPage() < 0 || consulta.getSize() < 1) {
            throw new PaginaInvalidaException();
        }
        return consulta;
    }
}
