package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.request.PassportRequest;
import com.technokratos.agona.dtos.request.TravelPassportRequest;
import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.dtos.response.PassportResponse;
import com.technokratos.agona.dtos.response.TravelPassportResponse;
import com.technokratos.agona.model.Client;
import com.technokratos.agona.model.Passport;
import com.technokratos.agona.model.TravelPassport;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserMappersTest {

    private final ClientMapper clientMapper = new ClientMapperImpl();
    private final PassportMapper passportMapper = new PassportMapperImpl();
    private final TravelPassportMapper travelPassportMapper = new TravelPassportMapperImpl();

    @Test
    void clientMapper_roundTrip() {
        ClientRequest req = new ClientRequest();
        req.setAccountId(UUID.randomUUID().toString());
        req.setFirstName("Иван");
        req.setLastName("Иванов");
        req.setMiddleName("Иванович");
        req.setDateOfBirth(LocalDate.of(1990, 1, 1));

        Client model = clientMapper.toClient(req);
        assertThat(model.getFirstName()).isEqualTo("Иван");
        assertThat(model.getLastName()).isEqualTo("Иванов");
        assertThat(model.getMiddleName()).isEqualTo("Иванович");
        assertThat(model.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 1));

        Client client = new Client();
        client.setAccountId(UUID.randomUUID());
        client.setFirstName("A");
        client.setLastName("B");
        client.setDateOfBirth(LocalDate.of(2000, 5, 5));

        ClientResponse resp = clientMapper.toResponse(client);
        assertThat(resp.getFirstName()).isEqualTo("A");
        assertThat(resp.getLastName()).isEqualTo("B");
        assertThat(resp.getDateOfBirth()).isEqualTo(LocalDate.of(2000, 5, 5));

        List<ClientResponse> list = clientMapper.toResponseList(List.of(client));
        assertThat(list).hasSize(1).first()
                .satisfies(r -> assertThat(r.getFirstName()).isEqualTo("A"));
    }

    @Test
    void clientMapper_handlesNulls() {
        assertThat(clientMapper.toClient(null)).isNull();
        assertThat(clientMapper.toResponse(null)).isNull();
        assertThat(clientMapper.toResponseList(null)).isNull();
    }

    @Test
    void passportMapper_roundTrip() {
        PassportRequest req = new PassportRequest();
        req.setSeries("1111");
        req.setNumber("222222");
        req.setDateOfIssue(LocalDate.of(2015, 3, 1));

        Passport p = passportMapper.toPassport(req);
        assertThat(p.getSeries()).isEqualTo("1111");
        assertThat(p.getNumber()).isEqualTo("222222");
        assertThat(p.getDateOfIssue()).isEqualTo(LocalDate.of(2015, 3, 1));

        Passport entity = new Passport();
        entity.setPassportId(UUID.randomUUID());
        entity.setSeries("3333");
        entity.setNumber("444444");
        entity.setDateOfIssue(LocalDate.of(2010, 1, 1));

        PassportResponse resp = passportMapper.toResponse(entity);
        assertThat(resp.getSeries()).isEqualTo("3333");
        assertThat(resp.getNumber()).isEqualTo("444444");
        assertThat(resp.getDateOfIssue()).isEqualTo(LocalDate.of(2010, 1, 1));
    }

    @Test
    void passportMapper_handlesNulls() {
        assertThat(passportMapper.toPassport(null)).isNull();
        assertThat(passportMapper.toResponse(null)).isNull();
    }

    @Test
    void travelPassportMapper_roundTrip() {
        TravelPassportRequest req = new TravelPassportRequest();
        req.setSeries("11");
        req.setNumber("1234567");
        req.setDateOfIssue(LocalDate.of(2020, 1, 1));
        req.setDateOfExpiry(LocalDate.of(2030, 1, 1));

        TravelPassport t = travelPassportMapper.toTravelPassport(req);
        assertThat(t.getSeries()).isEqualTo("11");
        assertThat(t.getNumber()).isEqualTo("1234567");
        assertThat(t.getDateOfIssue()).isEqualTo(LocalDate.of(2020, 1, 1));
        assertThat(t.getDateOfExpiry()).isEqualTo(LocalDate.of(2030, 1, 1));

        TravelPassport entity = new TravelPassport();
        entity.setTPassportId(UUID.randomUUID());
        entity.setSeries("99");
        entity.setNumber("9999999");
        entity.setDateOfIssue(LocalDate.of(2018, 6, 1));
        entity.setDateOfExpiry(LocalDate.of(2028, 6, 1));

        TravelPassportResponse resp = travelPassportMapper.toResponse(entity);
        assertThat(resp.getSeries()).isEqualTo("99");
        assertThat(resp.getDateOfExpiry()).isEqualTo(LocalDate.of(2028, 6, 1));
    }

    @Test
    void travelPassportMapper_handlesNulls() {
        assertThat(travelPassportMapper.toTravelPassport(null)).isNull();
        assertThat(travelPassportMapper.toResponse(null)).isNull();
    }
}
