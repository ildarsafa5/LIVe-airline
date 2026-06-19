package com.technokratos.agona.controller;

import com.technokratos.agona.api.ClientApi;
import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.request.PassportRequest;
import com.technokratos.agona.dtos.request.TravelPassportRequest;
import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.dtos.response.PassportResponse;
import com.technokratos.agona.dtos.response.TravelPassportResponse;
import com.technokratos.agona.security.userdetails.AccountUserDetails;
import com.technokratos.agona.service.ClientService;
import jakarta.validation.Valid;
import org.hibernate.validator.cfg.defs.UUIDDef;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
public class ClientController implements ClientApi {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    public ResponseEntity<ClientResponse> getMe() {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(clientService.findByIdWithPassports(UUID.fromString(userDetails.getUsername())));
    }

    public ResponseEntity<ClientResponse> getById(UUID accountId) {
        return ResponseEntity.ok(clientService.findByIdWithPassports(accountId));
    }

    public ResponseEntity<ClientResponse> update(ClientRequest client) {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(clientService.update(UUID.fromString(userDetails.getUsername()),client));
    }

    public ResponseEntity<PassportResponse> addPassport(PassportRequest passport) {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(clientService.addPassport(UUID.fromString(userDetails.getUsername()), passport));
    }

    public ResponseEntity<TravelPassportResponse> addTravelPassport(TravelPassportRequest passport) {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(clientService.addTravelPassport(UUID.fromString(userDetails.getUsername()),passport));
    }

    public ResponseEntity<Void> deletePassport() {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        clientService.deletePassport(UUID.fromString(userDetails.getUsername()));
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<Void> deleteTravelPassport() {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        clientService.deleteTravelPassport(UUID.fromString(userDetails.getUsername()));
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<PassportResponse> updatePassport(PassportRequest passport) {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(clientService.changePassport(UUID.fromString(userDetails.getUsername()),passport));
    }

    public ResponseEntity<TravelPassportResponse> updateTravelPassport(TravelPassportRequest passport) {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(clientService.changeTravelPassport(UUID.fromString(userDetails.getUsername()), passport));
    }
}
