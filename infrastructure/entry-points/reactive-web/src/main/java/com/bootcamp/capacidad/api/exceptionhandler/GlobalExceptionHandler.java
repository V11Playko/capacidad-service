package com.bootcamp.capacidad.api.exceptionhandler;

import com.bootcamp.capacidad.api.dto.response.ErrorResponseDto;
import com.bootcamp.capacidad.model.exception.CapacidadesRequeridasException;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.HttpMessageWriter;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerStrategies;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.reactive.result.view.ViewResolver;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.bootcamp.capacidad.api.config.Constants.CAMPO_ORDEN_INVALIDO_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.CAPACIDADES_REQUERIDAS_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.DESCRIPCION_OBLIGATORIA_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.DIRECCION_INVALIDA_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.ERROR_INTERNO_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.NOMBRE_OBLIGATORIO_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.PAGINA_INVALIDA_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.PETICION_INVALIDA_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.TECNOLOGIAS_MAXIMAS_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.TECNOLOGIAS_MINIMAS_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.TECNOLOGIAS_REPETIDAS_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.TECNOLOGIA_NO_EXISTE_MESSAGE;
import static com.bootcamp.capacidad.api.config.Constants.TECNOLOGIA_SERVICIO_NO_DISPONIBLE_MESSAGE;

@Slf4j
@Component
@Order(-2)
public class GlobalExceptionHandler implements WebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable error) {
        ErrorResponseDto body = construir(exchange, error);
        return ServerResponse.status(body.getStatus())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .flatMap(response -> response.writeTo(exchange, new ServerResponse.Context() {
                    @Override
                    public List<HttpMessageWriter<?>> messageWriters() {
                        return HandlerStrategies.withDefaults().messageWriters();
                    }

                    @Override
                    public List<ViewResolver> viewResolvers() {
                        return List.of();
                    }
                }));
    }

    private ErrorResponseDto construir(ServerWebExchange exchange, Throwable error) {
        return switch (error) {
            case NombreObligatorioException e -> respuesta(HttpStatus.BAD_REQUEST, NOMBRE_OBLIGATORIO_MESSAGE);
            case DescripcionObligatoriaException e -> respuesta(HttpStatus.BAD_REQUEST, DESCRIPCION_OBLIGATORIA_MESSAGE);
            case TecnologiasMinimasException e -> respuesta(HttpStatus.BAD_REQUEST, TECNOLOGIAS_MINIMAS_MESSAGE);
            case TecnologiasMaximasException e -> respuesta(HttpStatus.BAD_REQUEST, TECNOLOGIAS_MAXIMAS_MESSAGE);
            case TecnologiasRepetidasException e -> respuesta(HttpStatus.BAD_REQUEST, TECNOLOGIAS_REPETIDAS_MESSAGE);
            case TecnologiaNoExisteException e -> respuesta(HttpStatus.BAD_REQUEST, TECNOLOGIA_NO_EXISTE_MESSAGE);
            case CapacidadesRequeridasException e -> respuesta(HttpStatus.BAD_REQUEST, CAPACIDADES_REQUERIDAS_MESSAGE);
            case PaginaInvalidaException e -> respuesta(HttpStatus.BAD_REQUEST, PAGINA_INVALIDA_MESSAGE);
            case CampoOrdenInvalidoException e -> respuesta(HttpStatus.BAD_REQUEST, CAMPO_ORDEN_INVALIDO_MESSAGE);
            case DireccionInvalidaException e -> respuesta(HttpStatus.BAD_REQUEST, DIRECCION_INVALIDA_MESSAGE);
            case TecnologiaServicioNoDisponibleException e ->
                    respuesta(HttpStatus.SERVICE_UNAVAILABLE, TECNOLOGIA_SERVICIO_NO_DISPONIBLE_MESSAGE);
            case ResponseStatusException e when e.getStatusCode().is4xxClientError() ->
                    respuesta(HttpStatus.valueOf(e.getStatusCode().value()), PETICION_INVALIDA_MESSAGE);
            default -> {
                log.error("Error no controlado en {} {}", exchange.getRequest().getMethod(),
                        exchange.getRequest().getURI().getPath(), error);
                yield respuesta(HttpStatus.INTERNAL_SERVER_ERROR, ERROR_INTERNO_MESSAGE + ": " + detalle(error));
            }
        };
    }

    private String detalle(Throwable error) {
        return error.getClass().getSimpleName() + " - " + error.getMessage();
    }

    private ErrorResponseDto respuesta(HttpStatus status, String message) {
        return new ErrorResponseDto(status.value(), message);
    }
}
