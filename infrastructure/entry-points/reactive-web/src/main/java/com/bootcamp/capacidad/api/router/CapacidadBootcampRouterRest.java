package com.bootcamp.capacidad.api.router;

import com.bootcamp.capacidad.api.dto.request.CapacidadBootcampRequestDto;
import com.bootcamp.capacidad.api.dto.response.ErrorResponseDto;
import com.bootcamp.capacidad.api.handler.CapacidadBootcampHandler;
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

import static com.bootcamp.capacidad.api.config.Constants.BOOTCAMP_CAPACIDADES_PATH;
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
                            }))
    })
    @Bean
    public RouterFunction<ServerResponse> capacidadBootcampRouterFunction(CapacidadBootcampHandler capacidadBootcampHandler) {
        return route(POST(BOOTCAMP_CAPACIDADES_PATH), capacidadBootcampHandler::asociarCapacidades);
    }
}
