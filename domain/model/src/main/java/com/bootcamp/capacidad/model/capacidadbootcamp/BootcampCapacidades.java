package com.bootcamp.capacidad.model.capacidadbootcamp;

import com.bootcamp.capacidad.model.capacidad.CapacidadConTecnologias;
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
public class BootcampCapacidades {
    private Long idBootcamp;
    private List<CapacidadConTecnologias> capacidades;
}
