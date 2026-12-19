package com.bootcamp.capacidad.api.mapper;

import com.bootcamp.capacidad.api.dto.request.CapacidadRequestDto;
import com.bootcamp.capacidad.model.capacidad.Capacidad;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ICapacidadRequestMapper {

    Capacidad toCapacidad(CapacidadRequestDto capacidadRequestDto);
}
