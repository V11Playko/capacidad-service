package com.bootcamp.capacidad.model.tecnologia;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TecnologiasDeCapacidad {
    private Long idCapacidad;
    private List<Tecnologia> tecnologias;
}
