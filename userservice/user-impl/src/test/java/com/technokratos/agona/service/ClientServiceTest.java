package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.request.PassportRequest;
import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.dtos.response.PassportResponse;
import com.technokratos.agona.exception.ClientNotFoundException;
import com.technokratos.agona.exception.PassportNotFoundException;
import com.technokratos.agona.mapper.ClientMapper;
import com.technokratos.agona.mapper.PassportMapper;
import com.technokratos.agona.mapper.TravelPassportMapper;
import com.technokratos.agona.model.Client;
import com.technokratos.agona.model.Passport;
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
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private PassportService passportService;
    @Mock
    private TravelPassportService travelPassportService;
    @Mock
    private ClientMapper clientMapper;
    @Mock
    private PassportMapper passportMapper;
    @Mock
    private TravelPassportMapper travelPassportMapper;

    private ClientService clientService;

    @BeforeEach
    void setUp() {
        clientService = new ClientService(clientMapper, clientRepository, passportService,
                travelPassportService, passportMapper, travelPassportMapper);
    }

    @Test
    void saveRejectsClientWithoutAccountId() {
        ClientRequest request = clientRequest(UUID.randomUUID());
        Client mapped = new Client();
        mapped.setAccountId(null);
        when(clientMapper.toClient(request)).thenReturn(mapped);

        assertThatThrownBy(() -> clientService.save(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("account id is null");
    }

    @Test
    void saveRejectsDuplicateClient() {
        UUID accountId = UUID.randomUUID();
        ClientRequest request = clientRequest(accountId);
        Client mapped = new Client();
        mapped.setAccountId(accountId);
        when(clientMapper.toClient(request)).thenReturn(mapped);
        when(clientRepository.findById(accountId)).thenReturn(Optional.of(new Client()));

        assertThatThrownBy(() -> clientService.save(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void savePersistsClientWithCreatedAt() {
        UUID accountId = UUID.randomUUID();
        ClientRequest request = clientRequest(accountId);
        Client mapped = new Client();
        mapped.setAccountId(accountId);
        ClientResponse response = new ClientResponse();
        response.setAccountId(accountId);
        when(clientMapper.toClient(request)).thenReturn(mapped);
        when(clientRepository.findById(accountId)).thenReturn(Optional.empty());
        when(clientRepository.save(mapped)).thenReturn(mapped);
        when(clientMapper.toResponse(mapped)).thenReturn(response);

        ClientResponse result = clientService.save(request);

        assertThat(result.getAccountId()).isEqualTo(accountId);
        assertThat(mapped.getCreatedAt()).isNotNull();
        verify(clientRepository).save(mapped);
    }

    @Test
    void addPassportLinksSavedPassportToClient() {
        UUID accountId = UUID.randomUUID();
        PassportRequest request = new PassportRequest();
        Passport mapped = new Passport();
        Passport saved = new Passport();
        saved.setPassportId(UUID.randomUUID());
        Client client = new Client();
        client.setAccountId(accountId);
        PassportResponse response = new PassportResponse();
        when(clientRepository.findById(accountId)).thenReturn(Optional.of(client));
        when(passportMapper.toPassport(request)).thenReturn(mapped);
        when(passportService.save(mapped)).thenReturn(saved);
        when(passportMapper.toResponse(saved)).thenReturn(response);

        PassportResponse result = clientService.addPassport(accountId, request);

        assertThat(result).isSameAs(response);
        assertThat(client.getPassport()).isSameAs(saved);
    }

    @Test
    void deletePassportRejectsClientWithoutPassport() {
        UUID accountId = UUID.randomUUID();
        Client client = new Client();
        when(clientRepository.findById(accountId)).thenReturn(Optional.of(client));

        assertThatThrownBy(() -> clientService.deletePassport(accountId))
                .isInstanceOf(PassportNotFoundException.class);
        verifyNoInteractions(passportService);
    }

    @Test
    void findByIdWithPassportsRejectsMissingClient() {
        UUID accountId = UUID.randomUUID();
        when(clientRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.findByIdWithPassports(accountId))
                .isInstanceOf(ClientNotFoundException.class);
    }

    private static ClientRequest clientRequest(UUID accountId) {
        ClientRequest request = new ClientRequest();
        request.setAccountId(accountId.toString());
        request.setFirstName("Ivan");
        request.setLastName("Ivanov");
        request.setDateOfBirth(LocalDate.of(1990, 1, 1));
        return request;
    }
}
