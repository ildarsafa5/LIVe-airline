package com.technokratos.agona.api;

import com.technokratos.agona.dtos.request.AirportRequest;
import com.technokratos.agona.dtos.response.AirportResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Airports", description = "Airports management API")
@RequestMapping("/api/airports")
public interface AirportApi {

    @Operation(summary = "Get all airports")
    @ApiResponse(responseCode = "200", description = "List of airports")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @GetMapping
    ResponseEntity<List<AirportResponse>> getAll();

    @Operation(summary = "Get airport by ID")
    @ApiResponse(responseCode = "200", description = "Airport found")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Airport not found")
    @GetMapping("/{id}")
    ResponseEntity<AirportResponse> getById(@PathVariable UUID id);

    @Operation(summary = "Create airport", description = "ADMIN only")
    @ApiResponse(responseCode = "201", description = "Airport created")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not an ADMIN")
    @ApiResponse(responseCode = "409", description = "Airport with this code already exists")
    @PostMapping
    ResponseEntity<AirportResponse> create(@RequestBody @Valid AirportRequest request);

    @Operation(summary = "Update airport", description = "ADMIN only")
    @ApiResponse(responseCode = "200", description = "Airport updated")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not an ADMIN")
    @ApiResponse(responseCode = "404", description = "Airport not found")
    @PutMapping("/{id}")
    ResponseEntity<AirportResponse> update(@PathVariable UUID id, @RequestBody @Valid AirportRequest request);

    @Operation(summary = "Delete airport", description = "ADMIN only")
    @ApiResponse(responseCode = "204", description = "Airport deleted")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not an ADMIN")
    @ApiResponse(responseCode = "404", description = "Airport not found")
    @ApiResponse(responseCode = "409", description = "Airport is referenced by flights and cannot be deleted")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable UUID id);
}
