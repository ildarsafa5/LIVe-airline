package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.request.PassportRequest;
import com.technokratos.agona.dtos.request.TravelPassportRequest;
import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.dtos.response.PassportResponse;
import com.technokratos.agona.dtos.response.TravelPassportResponse;
import com.technokratos.agona.exception.ClientNotFoundException;
import com.technokratos.agona.exception.PassportNotFoundException;
import com.technokratos.agona.exceptions.ValidationException;
import com.technokratos.agona.mapper.ClientMapper;
import com.technokratos.agona.mapper.PassportMapper;
import com.technokratos.agona.mapper.TravelPassportMapper;
import com.technokratos.agona.model.Client;
import com.technokratos.agona.model.Passport;
import com.technokratos.agona.model.TravelPassport;
import com.technokratos.agona.repository.ClientRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final PassportService  passportService;
    private final TravelPassportService travelPassportService;
    private final ClientMapper clientMapper;
    private final PassportMapper passportMapper;
    private final TravelPassportMapper travelPassportMapper;

    public ClientService(ClientMapper clientMapper,ClientRepository clientRepository, PassportService passportService, TravelPassportService travelPassportService, PassportMapper passportMapper, TravelPassportMapper travelPassportMapper) {
        this.clientMapper = clientMapper;
        this.clientRepository = clientRepository;
        this.passportService = passportService;
        this.travelPassportService = travelPassportService;
        this.passportMapper = passportMapper;
        this.travelPassportMapper = travelPassportMapper;
    }

    @Cacheable(value = "clients",key = "#accountId")
    public ClientResponse findByIdWithPassports(UUID accountId) {
        return clientMapper.toResponse(clientRepository.findById(accountId).orElseThrow(() -> new ClientNotFoundException(String.format("Client with id %s not created",accountId))));
    }

    private Client findById(UUID accountId) {
        return clientRepository.findById(accountId).orElseThrow(() -> new ClientNotFoundException(String.format("Client with id %s not created",accountId)));
    }


    public ClientResponse save(ClientRequest clientRequest) {
        Client client = clientMapper.toClient(clientRequest);
        if (client.getAccountId() == null) {
            throw new IllegalArgumentException("Client account id is null");
        }
        Client client1 = clientRepository.findById(client.getAccountId()).orElse(null);
        if (client1!=null) {
            throw new IllegalArgumentException(String.format("Client account with id %s already exists",client.getAccountId()));
        }
        client.setCreatedAt(Instant.now());
        return clientMapper.toResponse(clientRepository.save(client));
    }

    @Transactional
    @CacheEvict(value = "clients",key = "#accountId")
    public PassportResponse addPassport(UUID accountId, PassportRequest passportRequest) {
        Passport passport = passportMapper.toPassport(passportRequest);
        Client client = findById(accountId);
        passport = passportService.save(passport);
        client.setPassport(passport);
        return passportMapper.toResponse(passport);
    }

    @Transactional
    @CacheEvict(value = "clients",key = "#accountId")
    public TravelPassportResponse addTravelPassport(UUID accountId, TravelPassportRequest travelPassportRequest) {
        TravelPassport travelPassport = travelPassportMapper.toTravelPassport(travelPassportRequest);
        Client client = findById(accountId);
        travelPassport = travelPassportService.save(travelPassport);
        client.setTravelPassport(travelPassport);
        return travelPassportMapper.toResponse(travelPassport);
    }

    @Transactional
    @CacheEvict(value = "clients",key = "#accountId")
    public void deletePassport(UUID accountId) {
        Client client = findById(accountId);
        Passport passport = client.getPassport();
        if (passport == null) {
            throw new PassportNotFoundException(String.format("Client with id %s has not passport",accountId));
        }
        client.setPassport(null);
        passportService.delete(passport.getPassportId());
    }

    @Transactional
    @CacheEvict(value = "clients",key = "#accountId")
    public void deleteTravelPassport(UUID accountId) {
        Client client = findById(accountId);
        TravelPassport passport = client.getTravelPassport();
        if (passport == null) {
            throw new PassportNotFoundException(String.format("Client with id %s has not travel passport",accountId));
        }
        client.setTravelPassport(null);
        travelPassportService.delete(passport.getTPassportId());
    }

    @Transactional
    @CacheEvict(value = "clients",key = "#accountId")
    public PassportResponse changePassport(UUID accountId, PassportRequest passportRequest) {
        Passport passport = passportMapper.toPassport(passportRequest);
        Client client = findById(accountId);
        if (client.getPassport() == null) {
            throw new PassportNotFoundException(String.format("Client with id %s has not passport",accountId));
        }
        passport = passportService.update(client.getPassport(), passport);
        return passportMapper.toResponse(passport);
    }

    @Transactional
    @CacheEvict(value = "clients",key = "#accountId")
    public TravelPassportResponse changeTravelPassport(UUID accountId, TravelPassportRequest travelPassportRequest) {
        TravelPassport travelPassport = travelPassportMapper.toTravelPassport(travelPassportRequest);
        if (travelPassportRequest.getDateOfExpiry().isBefore(travelPassport.getDateOfExpiry())) {
            throw new ValidationException("Date of expiry is not valid");
        }
        Client client = findById(accountId);
        if (client.getTravelPassport() == null) {
            throw new PassportNotFoundException(String.format("Client with id %s has not travel passport",accountId));
        }
        travelPassport = travelPassportService.update(client.getTravelPassport(),travelPassport);
        return travelPassportMapper.toResponse(travelPassport);
    }

    @Transactional
    @CachePut(value = "clients",key = "#accountId")
    public ClientResponse update(UUID accountId,ClientRequest client) {
        Client client1 = findById(accountId);
        client1.setMiddleName(client.getMiddleName());
        client1.setFirstName(client.getFirstName());
        client1.setLastName(client.getLastName());
        client1.setDateOfBirth(client.getDateOfBirth());
        client1.setUpdatedAt(Instant.now());
        return clientMapper.toResponse(client1);
    }

}
