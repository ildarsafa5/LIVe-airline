package com.technokratos.agona.controller;

import com.technokratos.agona.api.AircraftApi;
import com.technokratos.agona.dtos.request.AircraftRequest;
import com.technokratos.agona.dtos.response.AircraftResponse;
import com.technokratos.agona.mapper.AircraftMapper;
import com.technokratos.agona.service.AircraftService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AircraftController implements AircraftApi {

    private final AircraftService aircraftService;
    private final AircraftMapper aircraftMapper;

    @Override
    public ResponseEntity<List<AircraftResponse>> getAll() {
        return ResponseEntity.ok(
                aircraftService.getAll().stream()
                        .map(aircraftMapper::toResponse)
                        .toList()
        );
    }

    @Override
    public ResponseEntity<AircraftResponse> getById(UUID id) {
        return ResponseEntity.ok(aircraftMapper.toResponse(aircraftService.getById(id)));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AircraftResponse> create(AircraftRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(aircraftMapper.toResponse(aircraftService.create(request)));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(UUID id) {
        aircraftService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
