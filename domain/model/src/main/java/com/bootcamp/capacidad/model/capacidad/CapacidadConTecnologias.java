package com.bootcamp.capacidad.model.capacidad;

import com.bootcamp.capacidad.model.tecnologia.Tecnologia;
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
public class CapacidadConTecnologias {
    private Capacidad capacidad;
    private List<Tecnologia> tecnologias;
}
