package com.bootcamp.capacidad.api.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"idBootcamp", "capacidades"})
public class BootcampCapacidadesResponseDto {
    private Long idBootcamp;
    private List<CapacidadResumenResponseDto> capacidades;
}
