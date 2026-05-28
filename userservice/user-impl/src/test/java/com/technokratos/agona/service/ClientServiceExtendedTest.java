package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.request.PassportRequest;
import com.technokratos.agona.dtos.request.TravelPassportRequest;
import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.dtos.response.PassportResponse;
import com.technokratos.agona.dtos.response.TravelPassportResponse;
import com.technokratos.agona.exception.PassportNotFoundException;
import com.technokratos.agona.mapper.ClientMapper;
import com.technokratos.agona.mapper.PassportMapper;
import com.technokratos.agona.mapper.TravelPassportMapper;
import com.technokratos.agona.model.Client;
import com.technokratos.agona.model.Passport;
import com.technokratos.agona.model.TravelPassport;
import com.technokratos.agona.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceExtendedTest {

    @Mock private ClientRepository clientRepository;
    @Mock private PassportService passportService;
    @Mock private TravelPassportService travelPassportService;
    @Mock private ClientMapper clientMapper;
    @Mock private PassportMapper passportMapper;
    @Mock private TravelPassportMapper travelPassportMapper;

    private ClientService service;

    @BeforeEach
    void setUp() {
        service = new ClientService(clientMapper, clientRepository, passportService,
                travelPassportService, passportMapper, travelPassportMapper);
    }

    @Test
    void findByIdWithPassportsReturnsMappedResponse() {
        UUID id = UUID.randomUUID();
        Client client = new Client();
        client.setAccountId(id);
        ClientResponse resp = new ClientResponse();
        resp.setAccountId(id);
        when(clientRepository.findById(id)).thenReturn(Optional.of(client));
        when(clientMapper.toResponse(client)).thenReturn(resp);

        assertThat(service.findByIdWithPassports(id)).isSameAs(resp);
    }

    @Test
    void updateChangesNamesAndSetsUpdatedAt() {
        UUID id = UUID.randomUUID();
        Client client = new Client();
        client.setAccountId(id);
        client.setFirstName("Old");
        client.setLastName("Surname");
        when(clientRepository.findById(id)).thenReturn(Optional.of(client));

        ClientRequest req = new ClientRequest();
        req.setFirstName("Иван");
        req.setLastName("Иванов");
        req.setMiddleName("Иванович");
        req.setDateOfBirth(LocalDate.of(1990, 5, 15));
        ClientResponse resp = new ClientResponse();
        when(clientMapper.toResponse(client)).thenReturn(resp);

        ClientResponse result = service.update(id, req);

        assertThat(result).isSameAs(resp);
        assertThat(client.getFirstName()).isEqualTo("Иван");
        assertThat(client.getLastName()).isEqualTo("Иванов");
        assertThat(client.getMiddleName()).isEqualTo("Иванович");
        assertThat(client.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 5, 15));
        assertThat(client.getUpdatedAt()).isNotNull();
    }

    @Test
    void addTravelPassportLinksToClient() {
        UUID id = UUID.randomUUID();
        TravelPassportRequest req = new TravelPassportRequest();
        TravelPassport mapped = new TravelPassport();
        TravelPassport saved = new TravelPassport();
        Client client = new Client();
        TravelPassportResponse resp = new TravelPassportResponse();

        when(clientRepository.findById(id)).thenReturn(Optional.of(client));
        when(travelPassportMapper.toTravelPassport(req)).thenReturn(mapped);
        when(travelPassportService.save(mapped)).thenReturn(saved);
        when(travelPassportMapper.toResponse(saved)).thenReturn(resp);

        TravelPassportResponse result = service.addTravelPassport(id, req);

        assertThat(result).isSameAs(resp);
        assertThat(client.getTravelPassport()).isSameAs(saved);
    }

    @Test
    void changePassportUpdatesExistingOne() {
        UUID id = UUID.randomUUID();
        Passport existing = new Passport();
        existing.setPassportId(UUID.randomUUID());
        Client client = new Client();
        client.setPassport(existing);
        Passport mapped = new Passport();
        Passport updated = new Passport();
        PassportResponse resp = new PassportResponse();
        PassportRequest req = new PassportRequest();

        when(clientRepository.findById(id)).thenReturn(Optional.of(client));
        when(passportMapper.toPassport(req)).thenReturn(mapped);
        when(passportService.update(existing, mapped)).thenReturn(updated);
        when(passportMapper.toResponse(updated)).thenReturn(resp);

        PassportResponse result = service.changePassport(id, req);

        assertThat(result).isSameAs(resp);
    }

    @Test
    void changePassportRejectsWhenNoPassport() {
        UUID id = UUID.randomUUID();
        Client client = new Client();
        when(clientRepository.findById(id)).thenReturn(Optional.of(client));
        when(passportMapper.toPassport(any())).thenReturn(new Passport());

        assertThatThrownBy(() -> service.changePassport(id, new PassportRequest()))
                .isInstanceOf(PassportNotFoundException.class);
    }

    @Test
    void deletePassportRemovesAssignment() {
        UUID id = UUID.randomUUID();
        Passport p = new Passport();
        p.setPassportId(UUID.randomUUID());
        Client client = new Client();
        client.setPassport(p);
        when(clientRepository.findById(id)).thenReturn(Optional.of(client));

        service.deletePassport(id);

        assertThat(client.getPassport()).isNull();
        verify(passportService).delete(p.getPassportId());
    }

    @Test
    void deleteTravelPassportRemovesAssignment() {
        UUID id = UUID.randomUUID();
        TravelPassport tp = new TravelPassport();
        tp.setTPassportId(UUID.randomUUID());
        Client client = new Client();
        client.setTravelPassport(tp);
        when(clientRepository.findById(id)).thenReturn(Optional.of(client));

        service.deleteTravelPassport(id);

        assertThat(client.getTravelPassport()).isNull();
        verify(travelPassportService).delete(tp.getTPassportId());
    }

    @Test
    void deleteTravelPassportRejectsWhenAbsent() {
        UUID id = UUID.randomUUID();
        Client client = new Client();
        when(clientRepository.findById(id)).thenReturn(Optional.of(client));

        assertThatThrownBy(() -> service.deleteTravelPassport(id))
                .isInstanceOf(PassportNotFoundException.class);
        verifyNoInteractions(travelPassportService);
    }
}
