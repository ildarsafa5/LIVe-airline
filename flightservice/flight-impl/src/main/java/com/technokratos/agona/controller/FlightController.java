package com.technokratos.agona.controller;

import com.technokratos.agona.api.FlightApi;
import com.technokratos.agona.dtos.request.FlightCreateRequest;
import com.technokratos.agona.dtos.request.FlightSearchRequest;
import com.technokratos.agona.dtos.request.FlightUpdateRequest;
import com.technokratos.agona.dtos.response.FlightResponse;
import com.technokratos.agona.dtos.response.FlightSearchResponse;
import com.technokratos.agona.dtos.response.FlightSeatResponse;
import com.technokratos.agona.mapper.FlightMapper;
import com.technokratos.agona.mapper.FlightSeatMapper;
import com.technokratos.agona.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class FlightController implements FlightApi {

    private final FlightService flightService;
    private final FlightMapper flightMapper;
    private final FlightSeatMapper flightSeatMapper;

    @Override
    public ResponseEntity<List<FlightSearchResponse>> search(FlightSearchRequest request) {
        return ResponseEntity.ok(
                flightService.searchFlights(request).stream()
                        .map(flight -> flightMapper.toSearchResponse(
                                        flight,
                                        request.getSeatClass(),
                                        request.getPassengers()))
                        .toList()
        );
    }

    @Override
    public ResponseEntity<FlightResponse> getById(UUID id) {
        return ResponseEntity.ok(flightMapper.toResponse(flightService.findById(id)));
    }

    @Override
    public ResponseEntity<List<FlightSeatResponse>> getSeats(UUID id) {
        return ResponseEntity.ok(
                flightService.getFlightSeats(id).stream()
                        .map(flightSeatMapper::toResponse)
                        .toList()
        );
    }

    @Override
    @PreAuthorize("hasRole('SCHEDULER')")
    public ResponseEntity<FlightResponse> create(FlightCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(flightMapper.toResponse(flightService.create(request)));
    }

    @Override
    @PreAuthorize("hasRole('SCHEDULER')")
    public ResponseEntity<FlightResponse> update(UUID id, FlightUpdateRequest request) {
        return ResponseEntity.ok(flightMapper.toResponse(flightService.update(id, request)));
    }

    @Override
    @PreAuthorize("hasRole('SCHEDULER')")
    public ResponseEntity<FlightResponse> cancel(UUID id) {
        return ResponseEntity.ok(flightMapper.toResponse(flightService.cancel(id)));
    }
}
