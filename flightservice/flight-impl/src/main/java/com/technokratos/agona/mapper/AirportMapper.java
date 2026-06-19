package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.AirportResponse;
import com.technokratos.agona.model.Airport;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AirportMapper  {
    AirportResponse toResponse(Airport airport);
}
