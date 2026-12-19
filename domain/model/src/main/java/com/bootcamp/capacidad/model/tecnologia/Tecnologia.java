package com.bootcamp.capacidad.model.tecnologia;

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
public class Tecnologia {
    private Long id;
    private String nombre;
}
