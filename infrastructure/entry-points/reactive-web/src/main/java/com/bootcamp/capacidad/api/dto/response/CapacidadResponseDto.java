package com.bootcamp.capacidad.api.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"id", "nombre", "descripcion", "tecnologias"})
public class CapacidadResponseDto {
    private Long id;
    private String nombre;
    private String descripcion;
    private List<TecnologiaResumenResponseDto> tecnologias;
}
