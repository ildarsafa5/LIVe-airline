package com.technokratos.agona.api;

import com.technokratos.agona.dtos.request.AircraftRequest;
import com.technokratos.agona.dtos.response.AircraftResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Aircraft", description = "Aircraft management API")
@RequestMapping("/api/aircrafts")
public interface AircraftApi {

    @Operation(summary = "Get all aircrafts")
    @ApiResponse(responseCode = "200", description = "List of aircrafts")
    @GetMapping
    ResponseEntity<List<AircraftResponse>> getAll();

    @Operation(summary = "Get aircraft by ID")
    @ApiResponse(responseCode = "200", description = "Aircraft found")
    @ApiResponse(responseCode = "404", description = "Aircraft not found")
    @GetMapping("/{id}")
    ResponseEntity<AircraftResponse> getById(@PathVariable UUID id);

    @Operation(summary = "Create aircraft")
    @ApiResponse(responseCode = "201", description = "Aircraft created")
    @PostMapping
    ResponseEntity<AircraftResponse> create(@RequestBody @Valid AircraftRequest request);

    @Operation(summary = "Delete aircraft")
    @ApiResponse(responseCode = "204", description = "Aircraft deleted")
    @ApiResponse(responseCode = "404", description = "Aircraft not found")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable UUID id);
}
