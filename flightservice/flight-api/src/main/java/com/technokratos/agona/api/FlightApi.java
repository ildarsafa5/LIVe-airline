package com.technokratos.agona.api;

import com.technokratos.agona.dtos.request.FlightCreateRequest;
import com.technokratos.agona.dtos.request.FlightSearchRequest;
import com.technokratos.agona.dtos.request.FlightUpdateRequest;
import com.technokratos.agona.dtos.response.FlightResponse;
import com.technokratos.agona.dtos.response.FlightSearchResponse;
import com.technokratos.agona.dtos.response.FlightSeatResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Flights", description = "Flights management API")
@RequestMapping("/api/flights")
public interface FlightApi {

    @Operation(summary = "Search available flights", description = "Search by origin, destination, date, seat class and passenger count")
    @ApiResponse(responseCode = "200", description = "Flights found successfully")
    @ApiResponse(responseCode = "400", description = "Invalid search parameters")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Departure or arrival airport not found")
    @GetMapping("/search")
    ResponseEntity<List<FlightSearchResponse>> search(@ModelAttribute @Valid FlightSearchRequest flightSearchRequest);

    @Operation(summary = "Get flight by id")
    @ApiResponse(responseCode = "200", description = "Flight retrieved successfully")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @GetMapping("/{id}")
    ResponseEntity<FlightResponse> getById(@PathVariable UUID id);

    @Operation(summary = "Get seats for a flight", description = "Return the seat map of a flight with availability")
    @ApiResponse(responseCode = "200", description = "Seats retrieved successfully")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @GetMapping("/{id}/seats")
    ResponseEntity<List<FlightSeatResponse>> getSeats(@PathVariable UUID id);

    @Operation(summary = "Create flight", description = "SCHEDULER only")
    @ApiResponse(responseCode = "201", description = "Flight created")
    @ApiResponse(responseCode = "400", description = "Invalid request body or departure/arrival airports identical")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a SCHEDULER")
    @ApiResponse(responseCode = "404", description = "Airport or aircraft not found")
    @PostMapping
    ResponseEntity<FlightResponse> create(@RequestBody @Valid FlightCreateRequest request);

    @Operation(summary = "Update flight", description = "SCHEDULER only — change times or other fields of a SCHEDULED flight")
    @ApiResponse(responseCode = "200", description = "Flight updated")
    @ApiResponse(responseCode = "400", description = "Invalid request body or arrival not after departure")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a SCHEDULER")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight is not in SCHEDULED status")
    @PatchMapping("/{id}")
    ResponseEntity<FlightResponse> update(@PathVariable UUID id, @RequestBody @Valid FlightUpdateRequest request);

    @Operation(summary = "Cancel flight", description = "SCHEDULER only — cancel a flight and trigger refunds for confirmed bookings")
    @ApiResponse(responseCode = "200", description = "Flight cancelled")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a SCHEDULER")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight already cancelled or already completed")
    @PatchMapping("/{id}/cancel")
    ResponseEntity<FlightResponse> cancel(@PathVariable UUID id);
}
