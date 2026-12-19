package com.bootcamp.capacidad.api.router;

import com.bootcamp.capacidad.api.dto.request.CapacidadRequestDto;
import com.bootcamp.capacidad.api.dto.response.ErrorResponseDto;
import com.bootcamp.capacidad.api.dto.response.PaginaResponseDto;
import com.bootcamp.capacidad.api.handler.CapacidadHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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

import static com.bootcamp.capacidad.api.config.Constants.CAPACIDADES_EXISTENTES_PATH;
import static com.bootcamp.capacidad.api.config.Constants.CAPACIDADES_PATH;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class CapacidadRouterRest {

    @RouterOperations({
            @RouterOperation(
                    path = CAPACIDADES_PATH,
                    method = RequestMethod.POST,
                    beanClass = CapacidadHandler.class,
                    beanMethod = "registrarCapacidad",
                    operation = @Operation(
                            operationId = "registrarCapacidad",
                            summary = "Registrar una capacidad con sus tecnologias",
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = CapacidadRequestDto.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Capacidad creada"),
                                    @ApiResponse(responseCode = "400", description = "Datos invalidos o tecnologias que no existen",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
                                    @ApiResponse(responseCode = "503", description = "Servicio de tecnologias no disponible",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            })),
            @RouterOperation(
                    path = CAPACIDADES_EXISTENTES_PATH,
                    method = RequestMethod.GET,
                    beanClass = CapacidadHandler.class,
                    beanMethod = "consultarCapacidadesExistentes",
                    operation = @Operation(
                            operationId = "consultarCapacidadesExistentes",
                            summary = "Ids que existen entre las capacidades pedidas",
                            parameters = @Parameter(name = "ids", in = ParameterIn.QUERY, required = true, description = "Ids separados por coma", example = "1,2,3"),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Ids existentes"),
                                    @ApiResponse(responseCode = "400", description = "Ids invalidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            })),
            @RouterOperation(
                    path = CAPACIDADES_PATH,
                    method = RequestMethod.GET,
                    beanClass = CapacidadHandler.class,
                    beanMethod = "listarCapacidades",
                    operation = @Operation(
                            operationId = "listarCapacidades",
                            summary = "Listar capacidades paginadas con sus tecnologias",
                            parameters = {
                                    @Parameter(name = "page", in = ParameterIn.QUERY, description = "Pagina, desde 0", example = "0"),
                                    @Parameter(name = "size", in = ParameterIn.QUERY, description = "Elementos por pagina", example = "10"),
                                    @Parameter(name = "sortBy", in = ParameterIn.QUERY, description = "nombre o cantidadTecnologias", example = "nombre"),
                                    @Parameter(name = "direction", in = ParameterIn.QUERY, description = "asc o desc", example = "asc")
                            },
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Pagina de capacidades",
                                            content = @Content(schema = @Schema(implementation = PaginaResponseDto.class))),
                                    @ApiResponse(responseCode = "400", description = "Parametros invalidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))),
                                    @ApiResponse(responseCode = "503", description = "Servicio de tecnologias no disponible",
                                            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
                            }))
    })
    @Bean
    public RouterFunction<ServerResponse> capacidadRouterFunction(CapacidadHandler capacidadHandler) {
        return route(POST(CAPACIDADES_PATH), capacidadHandler::registrarCapacidad)
                .andRoute(GET(CAPACIDADES_EXISTENTES_PATH), capacidadHandler::consultarCapacidadesExistentes)
                .andRoute(GET(CAPACIDADES_PATH), capacidadHandler::listarCapacidades);
    }
}
