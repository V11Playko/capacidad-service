package com.bootcamp.capacidad.consumer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CapacidadTecnologiasResponse {
    private Long idCapacidad;
    private List<TecnologiaResponse> tecnologias;
}
