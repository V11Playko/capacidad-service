package com.bootcamp.capacidad.usecase.capacidad;

import com.bootcamp.capacidad.model.capacidad.CampoOrden;
import com.bootcamp.capacidad.model.capacidad.Capacidad;
import com.bootcamp.capacidad.model.capacidad.ConsultaCapacidades;
import com.bootcamp.capacidad.model.capacidad.Direccion;
import com.bootcamp.capacidad.model.capacidad.gateways.CapacidadRepository;
import com.bootcamp.capacidad.model.exception.CampoOrdenInvalidoException;
import com.bootcamp.capacidad.model.exception.DescripcionObligatoriaException;
import com.bootcamp.capacidad.model.exception.DireccionInvalidaException;
import com.bootcamp.capacidad.model.exception.NombreObligatorioException;
import com.bootcamp.capacidad.model.exception.PaginaInvalidaException;
import com.bootcamp.capacidad.model.exception.TecnologiaNoExisteException;
import com.bootcamp.capacidad.model.exception.TecnologiaServicioNoDisponibleException;
import com.bootcamp.capacidad.model.exception.TecnologiasMaximasException;
import com.bootcamp.capacidad.model.exception.TecnologiasMinimasException;
import com.bootcamp.capacidad.model.exception.TecnologiasRepetidasException;
import com.bootcamp.capacidad.model.tecnologia.Tecnologia;
import com.bootcamp.capacidad.model.tecnologia.TecnologiasDeCapacidad;
import com.bootcamp.capacidad.model.tecnologia.gateways.TecnologiaGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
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

    private Capacidad capacidadGuardada(Long id, String nombre) {
        Capacidad capacidad = new Capacidad();
        capacidad.setId(id);
        capacidad.setNombre(nombre);
        capacidad.setDescripcion("Descripcion " + nombre);
        return capacidad;
    }

    private TecnologiasDeCapacidad tecnologiasDe(Long idCapacidad, String... nombres) {
        List<Tecnologia> tecnologias = new java.util.ArrayList<>();
        for (int i = 0; i < nombres.length; i++) {
            tecnologias.add(new Tecnologia((long) (i + 1), nombres[i]));
        }
        return new TecnologiasDeCapacidad(idCapacidad, tecnologias);
    }

    private ConsultaCapacidades consulta(CampoOrden campo, Direccion direccion, int page, int size) {
        return new ConsultaCapacidades(page, size, campo, direccion);
    }

    @Test
    void listar_deberiaOrdenarPorNombreEnLaBdYTraerLasTecnologias() {
        Capacidad backend = capacidadGuardada(1L, "Backend");
        Capacidad frontend = capacidadGuardada(2L, "Frontend");
        when(capacidadRepository.findPageOrdenadaPorNombre(0, 2, Direccion.ASC)).thenReturn(Flux.just(backend, frontend));
        when(capacidadRepository.count()).thenReturn(Mono.just(5L));
        when(tecnologiaGateway.consultarPorCapacidades(List.of(1L, 2L)))
                .thenReturn(Flux.just(tecnologiasDe(1L, "Java", "Spring"), tecnologiasDe(2L, "React")));

        StepVerifier.create(capacidadUseCase.listar(consulta(CampoOrden.NOMBRE, Direccion.ASC, 0, 2)))
                .assertNext(pagina -> {
                    assertEquals(2, pagina.getContent().size());
                    assertEquals("Backend", pagina.getContent().get(0).getCapacidad().getNombre());
                    assertEquals(2, pagina.getContent().get(0).getTecnologias().size());
                    assertEquals("React", pagina.getContent().get(1).getTecnologias().get(0).getNombre());
                    assertEquals(5L, pagina.getTotalElements());
                    assertEquals(3, pagina.getTotalPages());
                })
                .verifyComplete();

        verify(tecnologiaGateway, never()).consultarOrdenadasPorCantidad(any(), anyInt(), anyInt());
    }

    @Test
    void listar_deberiaOrdenarPorCantidadSegunTecnologiaYRespetarEseOrden() {
        when(tecnologiaGateway.consultarOrdenadasPorCantidad(Direccion.DESC, 0, 10))
                .thenReturn(Flux.just(tecnologiasDe(2L, "Java", "Spring", "Docker", "Kafka"), tecnologiasDe(1L, "React", "Vue", "Angular")));
        when(capacidadRepository.findAllByIds(List.of(2L, 1L)))
                .thenReturn(Flux.just(capacidadGuardada(1L, "Frontend"), capacidadGuardada(2L, "Backend")));
        when(capacidadRepository.count()).thenReturn(Mono.just(2L));

        StepVerifier.create(capacidadUseCase.listar(consulta(CampoOrden.CANTIDAD_TECNOLOGIAS, Direccion.DESC, 0, 10)))
                .assertNext(pagina -> {
                    assertEquals(List.of("Backend", "Frontend"),
                            pagina.getContent().stream().map(item -> item.getCapacidad().getNombre()).toList());
                    assertEquals(4, pagina.getContent().get(0).getTecnologias().size());
                    assertEquals(1, pagina.getTotalPages());
                })
                .verifyComplete();

        verify(capacidadRepository, never()).findPageOrdenadaPorNombre(anyInt(), anyInt(), any());
    }

    @Test
    void listar_deberiaIgnorarLasCapacidadesQueTecnologiaConoceYYaNoExisten() {
        when(tecnologiaGateway.consultarOrdenadasPorCantidad(Direccion.ASC, 0, 10))
                .thenReturn(Flux.just(tecnologiasDe(7L, "Java"), tecnologiasDe(1L, "React")));
        when(capacidadRepository.findAllByIds(List.of(7L, 1L))).thenReturn(Flux.just(capacidadGuardada(1L, "Frontend")));
        when(capacidadRepository.count()).thenReturn(Mono.just(1L));

        StepVerifier.create(capacidadUseCase.listar(consulta(CampoOrden.CANTIDAD_TECNOLOGIAS, Direccion.ASC, 0, 10)))
                .assertNext(pagina -> assertEquals(1, pagina.getContent().size()))
                .verifyComplete();
    }

    @Test
    void listar_deberiaDevolverPaginaVaciaSinLlamarATecnologia_cuandoNoHayCapacidades() {
        when(capacidadRepository.findPageOrdenadaPorNombre(0, 10, Direccion.ASC)).thenReturn(Flux.empty());
        when(capacidadRepository.count()).thenReturn(Mono.just(0L));

        StepVerifier.create(capacidadUseCase.listar(consulta(CampoOrden.NOMBRE, Direccion.ASC, 0, 10)))
                .assertNext(pagina -> {
                    assertTrue(pagina.getContent().isEmpty());
                    assertEquals(0, pagina.getTotalPages());
                })
                .verifyComplete();

        verify(tecnologiaGateway, never()).consultarPorCapacidades(any());
    }

    @Test
    void listar_deberiaDevolverListaVaciaDeTecnologias_cuandoTecnologiaNoConoceLaCapacidad() {
        when(capacidadRepository.findPageOrdenadaPorNombre(0, 10, Direccion.ASC)).thenReturn(Flux.just(capacidadGuardada(1L, "Backend")));
        when(capacidadRepository.count()).thenReturn(Mono.just(1L));
        when(tecnologiaGateway.consultarPorCapacidades(List.of(1L))).thenReturn(Flux.empty());

        StepVerifier.create(capacidadUseCase.listar(consulta(CampoOrden.NOMBRE, Direccion.ASC, 0, 10)))
                .assertNext(pagina -> assertTrue(pagina.getContent().get(0).getTecnologias().isEmpty()))
                .verifyComplete();
    }

    @Test
    void listar_deberiaFallar_cuandoLaPaginaOElTamanoNoSonValidos() {
        StepVerifier.create(capacidadUseCase.listar(consulta(CampoOrden.NOMBRE, Direccion.ASC, -1, 10)))
                .expectError(PaginaInvalidaException.class)
                .verify();
        StepVerifier.create(capacidadUseCase.listar(consulta(CampoOrden.NOMBRE, Direccion.ASC, 0, 0)))
                .expectError(PaginaInvalidaException.class)
                .verify();

        verify(capacidadRepository, never()).findPageOrdenadaPorNombre(anyInt(), anyInt(), any());
    }

    @Test
    void listar_deberiaFallar_cuandoTecnologiaServiceNoResponde() {
        when(capacidadRepository.findPageOrdenadaPorNombre(0, 10, Direccion.ASC)).thenReturn(Flux.just(capacidadGuardada(1L, "Backend")));
        when(capacidadRepository.count()).thenReturn(Mono.just(1L));
        when(tecnologiaGateway.consultarPorCapacidades(List.of(1L)))
                .thenReturn(Flux.error(new TecnologiaServicioNoDisponibleException()));

        StepVerifier.create(capacidadUseCase.listar(consulta(CampoOrden.NOMBRE, Direccion.ASC, 0, 10)))
                .expectError(TecnologiaServicioNoDisponibleException.class)
                .verify();
    }

    @Test
    void campoOrdenYDireccion_deberianFallarConUnValorDesconocido() {
        assertEquals(CampoOrden.NOMBRE, CampoOrden.desde("NOMBRE"));
        assertEquals(CampoOrden.CANTIDAD_TECNOLOGIAS, CampoOrden.desde("cantidadTecnologias"));
        assertEquals(Direccion.DESC, Direccion.desde("desc"));
        assertThrows(CampoOrdenInvalidoException.class, () -> CampoOrden.desde("precio"));
        assertThrows(DireccionInvalidaException.class, () -> Direccion.desde("arriba"));
    }

    @Test
    void consultarExistentes_deberiaDevolverLosIdsQueExisten() {
        when(capacidadRepository.findIdsExistentes(List.of(1L, 2L, 99L))).thenReturn(Flux.just(1L, 2L));

        StepVerifier.create(capacidadUseCase.consultarExistentes(List.of(1L, 2L, 99L)))
                .expectNext(1L, 2L)
                .verifyComplete();
    }
}
