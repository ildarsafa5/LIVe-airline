package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.FlightSeatResponse;
import com.technokratos.agona.model.FlightSeat;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FlightSeatMapper {

    @Mapping(target = "seatNumber", source = "aircraftSeat.seatNumber")
    @Mapping(target = "seatClass", source = "aircraftSeat.seatClass")
    FlightSeatResponse toResponse(FlightSeat flightSeat);
}
