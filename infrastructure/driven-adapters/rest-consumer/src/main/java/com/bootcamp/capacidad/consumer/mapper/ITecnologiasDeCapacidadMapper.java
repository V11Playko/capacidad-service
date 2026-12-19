package com.bootcamp.capacidad.consumer.mapper;

import com.bootcamp.capacidad.consumer.dto.CapacidadTecnologiasResponse;
import com.bootcamp.capacidad.model.tecnologia.TecnologiasDeCapacidad;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ITecnologiasDeCapacidadMapper {

    TecnologiasDeCapacidad toTecnologiasDeCapacidad(CapacidadTecnologiasResponse response);
}
