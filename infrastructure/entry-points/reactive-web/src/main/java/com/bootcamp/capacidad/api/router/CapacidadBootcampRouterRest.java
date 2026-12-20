package com.bootcamp.capacidad.api.router;

import com.bootcamp.capacidad.api.dto.request.CapacidadBootcampRequestDto;
import com.bootcamp.capacidad.api.dto.response.BootcampCapacidadesResponseDto;
import com.bootcamp.capacidad.api.dto.response.ErrorResponseDto;
import com.bootcamp.capacidad.api.handler.CapacidadBootcampHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static com.bootcamp.capacidad.api.config.Constants.BOOTCAMPS_CAPACIDADES_ORDENADAS_PATH;
import static com.bootcamp.capacidad.api.config.Constants.BOOTCAMPS_CAPACIDADES_PATH;
import static com.bootcamp.capacidad.api.config.Constants.BOOTCAMP_CAPACIDADES_PATH;
import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class CapacidadBootcampRouterRest {

    @RouterOperations({
            @RouterOperation(
                    path = BOOTCAMP_CAPACIDADES_PATH,
                    method = RequestMethod.POST,
                    beanClass = CapacidadBootcampHandler.class,
                    beanMethod = "asociarCapacidades",
                    operation = @Operation(
                            operationId = "asociarCapacidades",
                            summary = "Guardar las capacidades de un bootcamp",
                            parameters = @Parameter(name = "idBootcamp", in = ParameterIn.PATH, required = true),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = CapacidadBootcampRequestDto.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Vinculos guardados"),
                                    @ApiResponse(responseCode = "400", description = "Datos invalidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            })),
            @RouterOperation(
                    path = BOOTCAMPS_CAPACIDADES_PATH,
                    method = RequestMethod.GET,
                    beanClass = CapacidadBootcampHandler.class,
                    beanMethod = "consultarCapacidadesPorBootcamps",
                    operation = @Operation(
                            operationId = "consultarCapacidadesPorBootcamps",
                            summary = "Capacidades (con sus tecnologias) de varios bootcamps",
                            parameters = @Parameter(name = "idsBootcamp", in = ParameterIn.QUERY, description = "Ids separados por coma", example = "1,2"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Capacidades por bootcamp",
                                            content = @Content(array = @ArraySchema(schema = @Schema(implementation = BootcampCapacidadesResponseDto.class)))),
                                    @ApiResponse(responseCode = "400", description = "Ids invalidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
                                    @ApiResponse(responseCode = "503", description = "Servicio de tecnologias no disponible",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            })),
            @RouterOperation(
                    path = BOOTCAMPS_CAPACIDADES_ORDENADAS_PATH,
                    method = RequestMethod.GET,
                    beanClass = CapacidadBootcampHandler.class,
                    beanMethod = "consultarBootcampsOrdenadosPorCantidad",
                    operation = @Operation(
                            operationId = "consultarBootcampsOrdenadosPorCantidad",
                            summary = "Pagina de bootcamps ordenada por cantidad de capacidades",
                            parameters = {
                                    @Parameter(name = "direction", in = ParameterIn.QUERY, description = "asc o desc", example = "asc"),
                                    @Parameter(name = "page", in = ParameterIn.QUERY, description = "Pagina, desde 0", example = "0"),
                                    @Parameter(name = "size", in = ParameterIn.QUERY, description = "Elementos por pagina", example = "10")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Bootcamps con sus capacidades en orden",
                                            content = @Content(array = @ArraySchema(schema = @Schema(implementation = BootcampCapacidadesResponseDto.class)))),
                                    @ApiResponse(responseCode = "400", description = "Parametros invalidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
                                    @ApiResponse(responseCode = "503", description = "Servicio de tecnologias no disponible",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            })),
            @RouterOperation(
                    path = BOOTCAMP_CAPACIDADES_PATH,
                    method = RequestMethod.DELETE,
                    beanClass = CapacidadBootcampHandler.class,
                    beanMethod = "liberarCapacidades",
                    operation = @Operation(
                            operationId = "liberarCapacidades",
                            summary = "Desvincular un bootcamp y borrar las capacidades que ningun otro bootcamp usa",
                            parameters = @Parameter(name = "idBootcamp", in = ParameterIn.PATH, required = true),
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Capacidades liberadas"),
                                    @ApiResponse(responseCode = "503", description = "Servicio de tecnologias no disponible",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            }))
    })
    @Bean
    public RouterFunction<ServerResponse> capacidadBootcampRouterFunction(CapacidadBootcampHandler capacidadBootcampHandler) {
        return route(POST(BOOTCAMP_CAPACIDADES_PATH), capacidadBootcampHandler::asociarCapacidades)
                .andRoute(GET(BOOTCAMPS_CAPACIDADES_ORDENADAS_PATH), capacidadBootcampHandler::consultarBootcampsOrdenadosPorCantidad)
                .andRoute(GET(BOOTCAMPS_CAPACIDADES_PATH), capacidadBootcampHandler::consultarCapacidadesPorBootcamps)
                .andRoute(DELETE(BOOTCAMP_CAPACIDADES_PATH), capacidadBootcampHandler::liberarCapacidades);
    }
}
