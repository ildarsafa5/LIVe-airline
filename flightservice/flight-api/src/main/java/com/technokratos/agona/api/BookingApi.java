package com.technokratos.agona.api;

import com.technokratos.agona.dtos.request.BookingCreateRequest;
import com.technokratos.agona.dtos.response.BookingResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Bookings", description = "Booking management API")
@RequestMapping("/api/bookings")
public interface BookingApi {

    @Operation(summary = "Create booking", description = "Create a booking for the current CLIENT on the chosen flight")
    @ApiResponse(responseCode = "201", description = "Booking created")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CLIENT")
    @ApiResponse(responseCode = "404", description = "Flight not found")
    @ApiResponse(responseCode = "409", description = "Flight unavailable or not enough seats")
    @PostMapping
    ResponseEntity<BookingResponse> create(@RequestBody @Valid BookingCreateRequest request);

    @Operation(summary = "Get my bookings", description = "Return all bookings created by the current CLIENT")
    @ApiResponse(responseCode = "200", description = "List of bookings for current user")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CLIENT")
    @GetMapping
    ResponseEntity<List<BookingResponse>> getMy();

    @Operation(summary = "Get booking by ID")
    @ApiResponse(responseCode = "200", description = "Booking found")
    @ApiResponse(responseCode = "404", description = "Booking not found")
    @GetMapping("/{id}")
    ResponseEntity<BookingResponse> getById(@PathVariable UUID id);

    @Operation(summary = "Get account booking by ID")
    @ApiResponse(responseCode = "200", description = "Booking found")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not the owner of this booking")
    @ApiResponse(responseCode = "404", description = "Booking not found")
    @GetMapping("/me/{id}")
    ResponseEntity<BookingResponse> getMyBooking(@PathVariable UUID id);

    @Operation(summary = "Cancel booking", description = "Cancel own booking and trigger refund if it was paid")
    @ApiResponse(responseCode = "200", description = "Booking cancelled")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not the owner of this booking")
    @ApiResponse(responseCode = "404", description = "Booking not found")
    @ApiResponse(responseCode = "409", description = "Booking cannot be cancelled in current status")
    @PatchMapping("/{id}/cancel")
    ResponseEntity<BookingResponse> cancel(@PathVariable UUID id);
}
