package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.TravelPassportRequest;
import com.technokratos.agona.dtos.response.TravelPassportResponse;
import com.technokratos.agona.model.TravelPassport;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-20T22:53:54+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 24.0.1 (Oracle Corporation)"
)
@Component
public class TravelPassportMapperImpl implements TravelPassportMapper {

    @Override
    public TravelPassport toTravelPassport(TravelPassportRequest request) {
        if ( request == null ) {
            return null;
        }

        TravelPassport travelPassport = new TravelPassport();

        travelPassport.setNumber( request.getNumber() );
        travelPassport.setDateOfIssue( request.getDateOfIssue() );
        travelPassport.setSeries( request.getSeries() );
        travelPassport.setDateOfExpiry( request.getDateOfExpiry() );

        return travelPassport;
    }

    @Override
    public TravelPassportResponse toResponse(TravelPassport travelPassport) {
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
