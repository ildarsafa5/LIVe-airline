package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.CabbieRegisterRequest;
import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.request.ClientRegisterRequest;
import com.technokratos.agona.dtos.request.ClientRequest;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-25T00:48:46+0300",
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

    @Override
    public CabbieRequest toCabbieRequest(CabbieRegisterRequest cabbieRequest) {
        if ( cabbieRequest == null ) {
            return null;
        }

        CabbieRequest cabbieRequest1 = new CabbieRequest();

        cabbieRequest1.setPrice( cabbieRequest.getPrice() );
        cabbieRequest1.setLastName( cabbieRequest.getLastName() );
        cabbieRequest1.setFirstName( cabbieRequest.getFirstName() );
        cabbieRequest1.setMiddleName( cabbieRequest.getMiddleName() );
        cabbieRequest1.setPhone( cabbieRequest.getPhone() );
        cabbieRequest1.setCity( cabbieRequest.getCity() );

        return cabbieRequest1;
    }
}
