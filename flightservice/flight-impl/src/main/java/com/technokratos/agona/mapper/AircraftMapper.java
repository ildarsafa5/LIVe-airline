package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.AircraftResponse;
import com.technokratos.agona.model.Aircraft;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AircraftMapper {

    AircraftResponse toResponse(Aircraft aircraft);
}
