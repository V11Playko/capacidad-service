package com.bootcamp.capacidad.usecase.capacidadbootcamp;

import com.bootcamp.capacidad.model.capacidad.Capacidad;
import com.bootcamp.capacidad.model.capacidad.Direccion;
import com.bootcamp.capacidad.model.capacidad.gateways.CapacidadRepository;
import com.bootcamp.capacidad.model.capacidadbootcamp.CapacidadBootcamp;
import com.bootcamp.capacidad.model.capacidadbootcamp.gateways.CapacidadBootcampRepository;
import com.bootcamp.capacidad.model.exception.CapacidadesRequeridasException;
import com.bootcamp.capacidad.model.exception.PaginaInvalidaException;
import com.bootcamp.capacidad.model.exception.TecnologiaServicioNoDisponibleException;
import com.bootcamp.capacidad.model.tecnologia.Tecnologia;
import com.bootcamp.capacidad.model.tecnologia.TecnologiasDeCapacidad;
import com.bootcamp.capacidad.model.tecnologia.gateways.TecnologiaGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CapacidadBootcampUseCaseTest {

    @Mock
    private CapacidadBootcampRepository capacidadBootcampRepository;

    @Mock
    private CapacidadRepository capacidadRepository;

    @Mock
    private TecnologiaGateway tecnologiaGateway;

    @InjectMocks
    private CapacidadBootcampUseCase capacidadBootcampUseCase;

    @Captor
    private ArgumentCaptor<List<CapacidadBootcamp>> vinculosCaptor;

    @Test
    void asociar_deberiaGuardarUnVinculoPorCapacidad() {
        when(capacidadBootcampRepository.saveAll(any())).thenReturn(Mono.empty());

        StepVerifier.create(capacidadBootcampUseCase.asociar(7L, List.of(1L, 2L)))
                .verifyComplete();

        verify(capacidadBootcampRepository).saveAll(vinculosCaptor.capture());
        List<CapacidadBootcamp> vinculos = vinculosCaptor.getValue();
        assertEquals(2, vinculos.size());
        assertEquals(7L, vinculos.get(0).getIdBootcamp());
        assertEquals(List.of(1L, 2L), vinculos.stream().map(CapacidadBootcamp::getIdCapacidad).toList());
    }

    @Test
    void asociar_deberiaFallar_sinGuardar_cuandoNoHayCapacidades() {
        StepVerifier.create(capacidadBootcampUseCase.asociar(7L, List.of()))
                .expectError(CapacidadesRequeridasException.class)
                .verify();
        StepVerifier.create(capacidadBootcampUseCase.asociar(7L, null))
                .expectError(CapacidadesRequeridasException.class)
                .verify();

        verify(capacidadBootcampRepository, never()).saveAll(any());
    }

    private CapacidadBootcamp vinculo(Long idCapacidad, Long idBootcamp) {
        return CapacidadBootcamp.builder().idCapacidad(idCapacidad).idBootcamp(idBootcamp).build();
    }

    private Capacidad capacidad(Long id, String nombre) {
        return Capacidad.builder().id(id).nombre(nombre).descripcion("desc " + nombre).build();
    }

    private TecnologiasDeCapacidad tecnologias(Long idCapacidad, String... nombres) {
        List<Tecnologia> lista = new ArrayList<>();
        for (int i = 0; i < nombres.length; i++) {
            lista.add(new Tecnologia((long) (i + 1), nombres[i]));
        }
        return new TecnologiasDeCapacidad(idCapacidad, lista);
    }

    @Test
    void consultarPorBootcamps_deberiaAgruparLasCapacidadesYTecnologiasPorBootcampEnElOrdenPedido() {
        when(capacidadBootcampRepository.findByBootcamps(List.of(20L, 10L)))
                .thenReturn(Flux.just(vinculo(1L, 10L), vinculo(2L, 10L), vinculo(2L, 20L)));
        when(capacidadRepository.findAllByIds(List.of(1L, 2L)))
                .thenReturn(Flux.just(capacidad(1L, "Backend"), capacidad(2L, "Frontend")));
        when(tecnologiaGateway.consultarPorCapacidades(List.of(1L, 2L)))
                .thenReturn(Flux.just(tecnologias(1L, "Java", "Spring"), tecnologias(2L, "React")));

        StepVerifier.create(capacidadBootcampUseCase.consultarPorBootcamps(List.of(20L, 10L)))
                .assertNext(bootcamp -> {
                    assertEquals(20L, bootcamp.getIdBootcamp());
                    assertEquals(1, bootcamp.getCapacidades().size());
                    assertEquals("Frontend", bootcamp.getCapacidades().get(0).getCapacidad().getNombre());
                })
                .assertNext(bootcamp -> {
                    assertEquals(10L, bootcamp.getIdBootcamp());
                    assertEquals(2, bootcamp.getCapacidades().size());
                    assertEquals(2, bootcamp.getCapacidades().get(0).getTecnologias().size());
                })
                .verifyComplete();
    }

    @Test
    void consultarPorBootcamps_deberiaDevolverVacio_sinConsultarNada_cuandoNoHayIds() {
        StepVerifier.create(capacidadBootcampUseCase.consultarPorBootcamps(List.of())).verifyComplete();
        StepVerifier.create(capacidadBootcampUseCase.consultarPorBootcamps(null)).verifyComplete();

        verify(capacidadBootcampRepository, never()).findByBootcamps(any());
    }

    @Test
    void consultarPorBootcamps_deberiaDevolverVacio_cuandoNoHayVinculos() {
        when(capacidadBootcampRepository.findByBootcamps(List.of(10L))).thenReturn(Flux.empty());

        StepVerifier.create(capacidadBootcampUseCase.consultarPorBootcamps(List.of(10L))).verifyComplete();

        verify(tecnologiaGateway, never()).consultarPorCapacidades(any());
    }

    @Test
    void consultarPorBootcamps_deberiaIgnorarCapacidadesBorradasYDejarTecnologiasVacias_cuandoNoHayDatos() {
        when(capacidadBootcampRepository.findByBootcamps(List.of(10L))).thenReturn(Flux.just(vinculo(1L, 10L), vinculo(99L, 10L)));
        when(capacidadRepository.findAllByIds(List.of(1L, 99L))).thenReturn(Flux.just(capacidad(1L, "Backend")));
        when(tecnologiaGateway.consultarPorCapacidades(List.of(1L, 99L))).thenReturn(Flux.empty());

        StepVerifier.create(capacidadBootcampUseCase.consultarPorBootcamps(List.of(10L)))
                .assertNext(bootcamp -> {
                    assertEquals(1, bootcamp.getCapacidades().size());
                    assertTrue(bootcamp.getCapacidades().get(0).getTecnologias().isEmpty());
                })
                .verifyComplete();
    }

    @Test
    void consultarPorBootcamps_deberiaPropagarElError_cuandoTecnologiaServiceNoResponde() {
        when(capacidadBootcampRepository.findByBootcamps(List.of(10L))).thenReturn(Flux.just(vinculo(1L, 10L)));
        when(capacidadRepository.findAllByIds(List.of(1L))).thenReturn(Flux.just(capacidad(1L, "Backend")));
        when(tecnologiaGateway.consultarPorCapacidades(List.of(1L)))
                .thenReturn(Flux.error(new TecnologiaServicioNoDisponibleException()));

        StepVerifier.create(capacidadBootcampUseCase.consultarPorBootcamps(List.of(10L)))
                .expectError(TecnologiaServicioNoDisponibleException.class)
                .verify();
    }

    @Test
    void consultarOrdenadasPorCantidad_deberiaRespetarElOrdenDelRepositorio() {
        when(capacidadBootcampRepository.findIdsBootcampOrdenadosPorCantidad(Direccion.DESC, 0, 10))
                .thenReturn(Flux.just(30L, 10L));
        when(capacidadBootcampRepository.findByBootcamps(List.of(30L, 10L)))
                .thenReturn(Flux.just(vinculo(1L, 10L), vinculo(1L, 30L), vinculo(2L, 30L)));
        when(capacidadRepository.findAllByIds(List.of(1L, 2L)))
                .thenReturn(Flux.just(capacidad(1L, "Backend"), capacidad(2L, "Frontend")));
        when(tecnologiaGateway.consultarPorCapacidades(List.of(1L, 2L))).thenReturn(Flux.empty());

        StepVerifier.create(capacidadBootcampUseCase.consultarOrdenadasPorCantidad(Direccion.DESC, 0, 10))
                .assertNext(bootcamp -> assertEquals(30L, bootcamp.getIdBootcamp()))
                .assertNext(bootcamp -> assertEquals(10L, bootcamp.getIdBootcamp()))
                .verifyComplete();
    }

    @Test
    void consultarOrdenadasPorCantidad_deberiaFallar_cuandoLaPaginaOElTamanoNoSonValidos() {
        StepVerifier.create(capacidadBootcampUseCase.consultarOrdenadasPorCantidad(Direccion.ASC, -1, 10))
                .expectError(PaginaInvalidaException.class).verify();
        StepVerifier.create(capacidadBootcampUseCase.consultarOrdenadasPorCantidad(Direccion.ASC, 0, 0))
                .expectError(PaginaInvalidaException.class).verify();

        verify(capacidadBootcampRepository, never()).findIdsBootcampOrdenadosPorCantidad(any(), anyInt(), anyInt());
    }
}
