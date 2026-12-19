package com.bootcamp.capacidad.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CapacidadBootcampRequestDto {
    @Schema(description = "Ids de las capacidades del bootcamp", example = "[1, 2]")
    private List<Long> idsCapacidades;
}
