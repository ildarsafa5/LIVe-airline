package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.PassportRequest;
import com.technokratos.agona.dtos.response.PassportResponse;
import com.technokratos.agona.model.Passport;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PassportMapper {

    Passport toPassport(PassportRequest request);

    PassportResponse toResponse(Passport passport);
}
