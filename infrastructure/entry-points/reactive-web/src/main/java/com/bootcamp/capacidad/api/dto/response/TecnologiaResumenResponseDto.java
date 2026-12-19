package com.bootcamp.capacidad.api.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"id", "nombre"})
public class TecnologiaResumenResponseDto {
    private Long id;
    private String nombre;
}
