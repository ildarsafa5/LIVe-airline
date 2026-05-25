package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.PassportRequest;
import com.technokratos.agona.dtos.response.PassportResponse;
import com.technokratos.agona.model.Passport;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-24T23:49:58+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 24.0.1 (Oracle Corporation)"
)
@Component
public class PassportMapperImpl implements PassportMapper {

    @Override
    public Passport toPassport(PassportRequest request) {
        if ( request == null ) {
            return null;
        }

        Passport passport = new Passport();

        passport.setNumber( request.getNumber() );
        passport.setSeries( request.getSeries() );
        passport.setDateOfIssue( request.getDateOfIssue() );

        return passport;
    }

    @Override
    public PassportResponse toResponse(Passport passport) {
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
}
