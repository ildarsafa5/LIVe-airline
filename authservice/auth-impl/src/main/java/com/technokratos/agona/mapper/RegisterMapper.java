package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.ClientRegisterRequest;
import com.technokratos.agona.dtos.request.ClientRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RegisterMapper {
    ClientRequest toClientRequest(ClientRegisterRequest registerRequest);
}
