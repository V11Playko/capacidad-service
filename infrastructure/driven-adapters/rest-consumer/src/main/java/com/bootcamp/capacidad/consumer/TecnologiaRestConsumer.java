package com.bootcamp.capacidad.consumer;

import com.bootcamp.capacidad.consumer.dto.AsociarTecnologiasRequest;
import com.bootcamp.capacidad.model.exception.TecnologiaServicioNoDisponibleException;
import com.bootcamp.capacidad.model.tecnologia.gateways.TecnologiaGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TecnologiaRestConsumer implements TecnologiaGateway {

    private static final String EXISTENTES_PATH = "/api/v1/tecnologias/existentes";
    private static final String ASOCIAR_PATH = "/api/v1/capacidades/{idCapacidad}/tecnologias";

    private final WebClient client;

    @Override
    public Mono<Boolean> existenTodas(List<Long> idsTecnologias) {
        String ids = idsTecnologias.stream().map(String::valueOf).collect(Collectors.joining(","));
        return client.get()
                .uri(uri -> uri.path(EXISTENTES_PATH).queryParam("ids", ids).build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Long>>() { })
                .map(existentes -> existentes.size() == idsTecnologias.size())
                .doOnError(error -> log.error("Fallo al consultar las tecnologias existentes en tecnologia-service", error))
                .onErrorMap(WebClientException.class, error -> new TecnologiaServicioNoDisponibleException());
    }

    @Override
    public Mono<Void> asociar(Long idCapacidad, List<Long> idsTecnologias) {
        return client.post()
                .uri(ASOCIAR_PATH, idCapacidad)
                .bodyValue(new AsociarTecnologiasRequest(idsTecnologias))
                .retrieve()
                .toBodilessEntity()
                .then()
                .doOnError(error -> log.error("Fallo al guardar los vinculos de la capacidad en tecnologia-service", error))
                .onErrorMap(WebClientException.class, error -> new TecnologiaServicioNoDisponibleException());
    }
}
