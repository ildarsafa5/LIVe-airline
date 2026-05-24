package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.dtos.response.PassportResponse;
import com.technokratos.agona.dtos.response.TravelPassportResponse;
import com.technokratos.agona.model.Client;
import com.technokratos.agona.model.Passport;
import com.technokratos.agona.model.TravelPassport;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-20T22:53:53+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 24.0.1 (Oracle Corporation)"
)
@Component
public class ClientMapperImpl implements ClientMapper {

    @Override
    public Client toClient(ClientRequest request) {
        if ( request == null ) {
            return null;
        }

        Client client = new Client();

        client.setFirstName( request.getFirstName() );
        client.setLastName( request.getLastName() );
        client.setMiddleName( request.getMiddleName() );
        client.setDateOfBirth( request.getDateOfBirth() );
        if ( request.getAccountId() != null ) {
            client.setAccountId( UUID.fromString( request.getAccountId() ) );
        }

        return client;
    }

    @Override
    public ClientResponse toResponse(Client client) {
        if ( client == null ) {
            return null;
        }

        ClientResponse clientResponse = new ClientResponse();

        clientResponse.setAccountId( client.getAccountId() );
        clientResponse.setLastName( client.getLastName() );
        clientResponse.setMiddleName( client.getMiddleName() );
        clientResponse.setDateOfBirth( client.getDateOfBirth() );
        clientResponse.setPassport( passportToPassportResponse( client.getPassport() ) );
        clientResponse.setTravelPassport( travelPassportToTravelPassportResponse( client.getTravelPassport() ) );
        clientResponse.setFirstName( client.getFirstName() );

        return clientResponse;
    }

    @Override
    public List<ClientResponse> toResponseList(List<Client> clients) {
        if ( clients == null ) {
            return null;
        }

        List<ClientResponse> list = new ArrayList<ClientResponse>( clients.size() );
        for ( Client client : clients ) {
            list.add( toResponse( client ) );
        }

        return list;
    }

    protected PassportResponse passportToPassportResponse(Passport passport) {
        if ( passport == null ) {
            return null;
        }

        PassportResponse passportResponse = new PassportResponse();

        passportResponse.setPassportId( passport.getPassportId() );
        passportResponse.setDateOfIssue( passport.getDateOfIssue() );
        passportResponse.setSeries( passport.getSeries() );
        passportResponse.setNumber( passport.getNumber() );

        return passportResponse;
    }

    protected TravelPassportResponse travelPassportToTravelPassportResponse(TravelPassport travelPassport) {
        if ( travelPassport == null ) {
            return null;
        }

        TravelPassportResponse travelPassportResponse = new TravelPassportResponse();

        travelPassportResponse.setTPassportId( travelPassport.getTPassportId() );
        travelPassportResponse.setSeries( travelPassport.getSeries() );
        travelPassportResponse.setNumber( travelPassport.getNumber() );
        travelPassportResponse.setDateOfIssue( travelPassport.getDateOfIssue() );
        travelPassportResponse.setDateOfExpiry( travelPassport.getDateOfExpiry() );

        return travelPassportResponse;
    }
}
