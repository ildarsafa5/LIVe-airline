package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.TravelPassportRequest;
import com.technokratos.agona.dtos.response.TravelPassportResponse;
import com.technokratos.agona.model.TravelPassport;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TravelPassportMapper {

    TravelPassport toTravelPassport(TravelPassportRequest request);

    TravelPassportResponse toResponse(TravelPassport travelPassport);
}
