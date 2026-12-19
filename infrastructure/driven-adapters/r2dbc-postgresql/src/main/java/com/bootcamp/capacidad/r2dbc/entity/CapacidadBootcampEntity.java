package com.bootcamp.capacidad.r2dbc.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("capacidad_bootcamp")
public class CapacidadBootcampEntity {
    @Id
    private Long id;
    private Long idCapacidad;
    private Long idBootcamp;
}
