package com.bootcamp.capacidad.model.capacidad;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultaCapacidades {
    private int page;
    private int size;
    private CampoOrden campoOrden;
    private Direccion direccion;
}
