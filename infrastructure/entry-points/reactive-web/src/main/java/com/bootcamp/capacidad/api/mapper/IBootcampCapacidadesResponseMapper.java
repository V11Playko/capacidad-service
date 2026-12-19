package com.bootcamp.capacidad.api.mapper;

import com.bootcamp.capacidad.api.dto.response.BootcampCapacidadesResponseDto;
import com.bootcamp.capacidad.api.dto.response.CapacidadResumenResponseDto;
import com.bootcamp.capacidad.model.capacidad.CapacidadConTecnologias;
import com.bootcamp.capacidad.model.capacidadbootcamp.BootcampCapacidades;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IBootcampCapacidadesResponseMapper {

    BootcampCapacidadesResponseDto toResponse(BootcampCapacidades bootcampCapacidades);

    @Mapping(target = "id", source = "capacidad.id")
    @Mapping(target = "nombre", source = "capacidad.nombre")
    CapacidadResumenResponseDto toCapacidadResumen(CapacidadConTecnologias capacidadConTecnologias);
}
