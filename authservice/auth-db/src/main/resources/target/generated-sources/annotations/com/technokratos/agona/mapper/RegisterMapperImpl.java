package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.ClientRegisterRequest;
import com.technokratos.agona.dtos.request.ClientRequest;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-20T22:07:12+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 24.0.1 (Oracle Corporation)"
)
@Component
public class RegisterMapperImpl implements RegisterMapper {

    @Override
    public ClientRequest toClientRequest(ClientRegisterRequest registerRequest) {
        if ( registerRequest == null ) {
            return null;
        }

        ClientRequest clientRequest = new ClientRequest();

        clientRequest.setLastName( registerRequest.getLastName() );
        clientRequest.setMiddleName( registerRequest.getMiddleName() );
        clientRequest.setDateOfBirth( registerRequest.getDateOfBirth() );
        clientRequest.setFirstName( registerRequest.getFirstName() );

        return clientRequest;
    }
}
