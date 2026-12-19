package com.bootcamp.capacidad.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CapacidadRequestDto {
    @Schema(example = "Backend con Java")
    private String nombre;
    @Schema(example = "Desarrollo de servicios del lado del servidor")
    private String descripcion;
    @Schema(description = "Ids de tecnologias ya registradas. Entre 3 y 20, sin repetir", example = "[1, 2, 3]")
    private List<Long> idsTecnologias;
}
