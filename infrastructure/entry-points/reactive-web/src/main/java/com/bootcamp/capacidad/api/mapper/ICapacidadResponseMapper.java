package com.bootcamp.capacidad.api.mapper;

import com.bootcamp.capacidad.api.dto.response.CapacidadResponseDto;
import com.bootcamp.capacidad.api.dto.response.PaginaResponseDto;
import com.bootcamp.capacidad.model.capacidad.CapacidadConTecnologias;
import com.bootcamp.capacidad.model.pagina.Pagina;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ICapacidadResponseMapper {

    PaginaResponseDto<CapacidadResponseDto> toPaginaResponse(Pagina<CapacidadConTecnologias> pagina);

    @Mapping(target = "id", source = "capacidad.id")
    @Mapping(target = "nombre", source = "capacidad.nombre")
    @Mapping(target = "descripcion", source = "capacidad.descripcion")
    CapacidadResponseDto toCapacidadResponse(CapacidadConTecnologias capacidadConTecnologias);
}
