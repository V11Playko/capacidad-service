package com.bootcamp.capacidad.usecase.capacidadbootcamp;

import com.bootcamp.capacidad.model.capacidadbootcamp.CapacidadBootcamp;
import com.bootcamp.capacidad.model.capacidadbootcamp.gateways.CapacidadBootcampRepository;
import com.bootcamp.capacidad.model.exception.CapacidadesRequeridasException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CapacidadBootcampUseCaseTest {

    @Mock
    private CapacidadBootcampRepository capacidadBootcampRepository;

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
}
