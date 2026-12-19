package com.bootcamp.capacidad.usecase.capacidad;

import com.bootcamp.capacidad.model.capacidad.Capacidad;
import com.bootcamp.capacidad.model.capacidad.gateways.CapacidadRepository;
import com.bootcamp.capacidad.model.exception.DescripcionObligatoriaException;
import com.bootcamp.capacidad.model.exception.NombreObligatorioException;
import com.bootcamp.capacidad.model.exception.TecnologiaNoExisteException;
import com.bootcamp.capacidad.model.exception.TecnologiaServicioNoDisponibleException;
import com.bootcamp.capacidad.model.exception.TecnologiasMaximasException;
import com.bootcamp.capacidad.model.exception.TecnologiasMinimasException;
import com.bootcamp.capacidad.model.exception.TecnologiasRepetidasException;
import com.bootcamp.capacidad.model.tecnologia.gateways.TecnologiaGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.stream.LongStream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CapacidadUseCaseTest {

    @Mock
    private CapacidadRepository capacidadRepository;

    @Mock
    private TecnologiaGateway tecnologiaGateway;

    @InjectMocks
    private CapacidadUseCase capacidadUseCase;

    private Capacidad capacidad(String nombre, String descripcion, List<Long> ids) {
        Capacidad capacidad = new Capacidad();
        capacidad.setNombre(nombre);
        capacidad.setDescripcion(descripcion);
        capacidad.setIdsTecnologias(ids);
        return capacidad;
    }

    private Capacidad capacidadValida() {
        return capacidad("Backend", "Servicios del lado del servidor", List.of(1L, 2L, 3L));
    }

    private Capacidad guardada(Long id) {
        Capacidad guardada = new Capacidad();
        guardada.setId(id);
        guardada.setNombre("Backend");
        guardada.setDescripcion("Servicios del lado del servidor");
        return guardada;
    }

    private List<Long> ids(int cantidad) {
        return LongStream.rangeClosed(1, cantidad).boxed().toList();
    }

    @Test
    void registrar_deberiaGuardarYAsociar_cuandoLosDatosSonValidos() {
        Capacidad capacidad = capacidadValida();
        Capacidad guardada = guardada(10L);
        when(tecnologiaGateway.existenTodas(List.of(1L, 2L, 3L))).thenReturn(Mono.just(true));
        when(capacidadRepository.save(capacidad)).thenReturn(Mono.just(guardada));
        when(tecnologiaGateway.asociar(10L, List.of(1L, 2L, 3L))).thenReturn(Mono.empty());

        StepVerifier.create(capacidadUseCase.registrar(capacidad))
                .expectNext(guardada)
                .verifyComplete();

        verify(tecnologiaGateway).asociar(10L, List.of(1L, 2L, 3L));
        verify(capacidadRepository, never()).deleteById(any());
    }

    @Test
    void registrar_deberiaBorrarLaCapacidad_cuandoNoSePuedenGuardarLosVinculos() {
        Capacidad capacidad = capacidadValida();
        when(tecnologiaGateway.existenTodas(List.of(1L, 2L, 3L))).thenReturn(Mono.just(true));
        when(capacidadRepository.save(capacidad)).thenReturn(Mono.just(guardada(10L)));
        when(tecnologiaGateway.asociar(10L, List.of(1L, 2L, 3L)))
                .thenReturn(Mono.error(new TecnologiaServicioNoDisponibleException()));
        when(capacidadRepository.deleteById(10L)).thenReturn(Mono.empty());

        StepVerifier.create(capacidadUseCase.registrar(capacidad))
                .expectError(TecnologiaServicioNoDisponibleException.class)
                .verify();

        verify(capacidadRepository).deleteById(10L);
    }

    @Test
    void registrar_deberiaAceptarLosLimites_cuandoTieneExactamente3Y20Tecnologias() {
        for (int cantidad : new int[]{3, 20}) {
            Capacidad capacidad = capacidad("Backend", "Descripcion", ids(cantidad));
            when(tecnologiaGateway.existenTodas(ids(cantidad))).thenReturn(Mono.just(true));
            when(capacidadRepository.save(capacidad)).thenReturn(Mono.just(guardada(1L)));
            when(tecnologiaGateway.asociar(1L, ids(cantidad))).thenReturn(Mono.empty());

            StepVerifier.create(capacidadUseCase.registrar(capacidad))
                    .expectNextCount(1)
                    .verifyComplete();
        }
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void registrar_deberiaFallar_cuandoElNombreEstaVacio(String nombre) {
        Capacidad capacidad = capacidad(nombre, "Descripcion", List.of(1L, 2L, 3L));

        StepVerifier.create(capacidadUseCase.registrar(capacidad))
                .expectError(NombreObligatorioException.class)
                .verify();

        verify(capacidadRepository, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void registrar_deberiaFallar_cuandoLaDescripcionEstaVacia(String descripcion) {
        Capacidad capacidad = capacidad("Backend", descripcion, List.of(1L, 2L, 3L));

        StepVerifier.create(capacidadUseCase.registrar(capacidad))
                .expectError(DescripcionObligatoriaException.class)
                .verify();

        verify(capacidadRepository, never()).save(any());
    }

    @Test
    void registrar_deberiaFallar_cuandoTieneMenosDe3Tecnologias() {
        Capacidad capacidad = capacidad("Backend", "Descripcion", List.of(1L, 2L));

        StepVerifier.create(capacidadUseCase.registrar(capacidad))
                .expectError(TecnologiasMinimasException.class)
                .verify();

        verify(capacidadRepository, never()).save(any());
    }

    @Test
    void registrar_deberiaFallar_cuandoNoSeEnviaLaListaDeTecnologias() {
        Capacidad capacidad = capacidad("Backend", "Descripcion", null);

        StepVerifier.create(capacidadUseCase.registrar(capacidad))
                .expectError(TecnologiasMinimasException.class)
                .verify();
    }

    @Test
    void registrar_deberiaFallar_cuandoTieneMasDe20Tecnologias() {
        Capacidad capacidad = capacidad("Backend", "Descripcion", ids(21));

        StepVerifier.create(capacidadUseCase.registrar(capacidad))
                .expectError(TecnologiasMaximasException.class)
                .verify();

        verify(capacidadRepository, never()).save(any());
    }

    @Test
    void registrar_deberiaFallar_cuandoHayTecnologiasRepetidas() {
        Capacidad capacidad = capacidad("Backend", "Descripcion", List.of(1L, 2L, 2L));

        StepVerifier.create(capacidadUseCase.registrar(capacidad))
                .expectError(TecnologiasRepetidasException.class)
                .verify();

        verify(capacidadRepository, never()).save(any());
    }

    @Test
    void registrar_deberiaFallar_cuandoAlgunaTecnologiaNoExiste() {
        Capacidad capacidad = capacidadValida();
        when(tecnologiaGateway.existenTodas(List.of(1L, 2L, 3L))).thenReturn(Mono.just(false));

        StepVerifier.create(capacidadUseCase.registrar(capacidad))
                .expectError(TecnologiaNoExisteException.class)
                .verify();

        verify(capacidadRepository, never()).save(any());
    }

    @Test
    void registrar_deberiaFallar_cuandoTecnologiaServiceNoResponde() {
        Capacidad capacidad = capacidadValida();
        when(tecnologiaGateway.existenTodas(List.of(1L, 2L, 3L)))
                .thenReturn(Mono.error(new TecnologiaServicioNoDisponibleException()));

        StepVerifier.create(capacidadUseCase.registrar(capacidad))
                .expectError(TecnologiaServicioNoDisponibleException.class)
                .verify();

        verify(capacidadRepository, never()).save(any());
    }
}
