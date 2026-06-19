package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.model.Client;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    Client toClient(ClientRequest request);

    ClientResponse toResponse(Client client);

    List<ClientResponse> toResponseList(List<Client> clients);
}
