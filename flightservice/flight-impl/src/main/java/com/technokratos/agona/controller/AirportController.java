package com.technokratos.agona.controller;

import com.technokratos.agona.api.AirportApi;
import com.technokratos.agona.dtos.request.AirportRequest;
import com.technokratos.agona.dtos.response.AirportResponse;
import com.technokratos.agona.mapper.AirportMapper;
import com.technokratos.agona.service.AirportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AirportController implements AirportApi {

    private final AirportService airportService;
    private final AirportMapper airportMapper;

    @Override
    public ResponseEntity<List<AirportResponse>> getAll() {
        return ResponseEntity.ok(
                airportService.getAll().stream()
                        .map(airportMapper::toResponse)
                        .toList()
        );
    }

    @Override
    public ResponseEntity<AirportResponse> getById(UUID id) {
        return ResponseEntity.ok(airportMapper.toResponse(airportService.getById(id)));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AirportResponse> create(AirportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                airportMapper.toResponse(airportService.create(request))
        );
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AirportResponse> update(UUID id, AirportRequest request) {
        return ResponseEntity.ok(airportMapper.toResponse(airportService.update(id, request)));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(UUID id) {
        airportService.delete(id);
        return ResponseEntity.noContent().build();
    }
}