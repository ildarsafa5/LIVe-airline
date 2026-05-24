package com.technokratos.agona.api;

import com.technokratos.agona.dtos.request.TransferCreateRequest;
import com.technokratos.agona.dtos.response.TransferResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Transfers", description = "Transfer management API")
@RequestMapping("/api/transfers")
public interface TransferApi {

    @Operation(summary = "Create transfer for a booking")
    @ApiResponse(responseCode = "201", description = "Transfer created")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CLIENT")
    @ApiResponse(responseCode = "404", description = "Booking, flight or cabbie's car not found")
    @ApiResponse(responseCode = "409", description = "Booking not confirmed, time passed, duplicate transfer or no available cabbie")
    @PostMapping
    ResponseEntity<TransferResponse> create(@RequestBody @Valid TransferCreateRequest request);

    @Operation(summary = "Get my transfers")
    @ApiResponse(responseCode = "200", description = "List of transfers for current user")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CLIENT")
    @GetMapping
    ResponseEntity<List<TransferResponse>> getMy();

    @Operation(summary = "Cancel transfer")
    @ApiResponse(responseCode = "200", description = "Transfer cancelled")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CLIENT or not the owner of this transfer")
    @ApiResponse(responseCode = "404", description = "Transfer not found")
    @ApiResponse(responseCode = "409", description = "Transfer cannot be cancelled in current status")
    @PatchMapping("/{id}/cancel")
    ResponseEntity<TransferResponse> cancel(@PathVariable UUID id);
}
