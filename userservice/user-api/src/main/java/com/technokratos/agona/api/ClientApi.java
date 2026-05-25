package com.technokratos.agona.api;


import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.request.PassportRequest;
import com.technokratos.agona.dtos.request.TravelPassportRequest;
import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.dtos.response.PassportResponse;
import com.technokratos.agona.dtos.response.TravelPassportResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Clients", description = "Client profile and passport management")
@RequestMapping("/api/client")
public interface ClientApi {

    @Operation(summary = "Get my profile", description = "Return profile of the currently authenticated client")
    @ApiResponse(responseCode = "200", description = "Profile returned")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Client profile not found")
    @GetMapping
    ResponseEntity<ClientResponse> getMe();

    @Operation(summary = "Get client by account id", description = "Internal endpoint used by other services")
    @ApiResponse(responseCode = "200", description = "Client returned")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Client not found")
    @GetMapping("/{accountId}")
    ResponseEntity<ClientResponse> getById(@PathVariable UUID accountId);

    @Operation(summary = "Update my profile", description = "Update name, date of birth and other fields of the current client")
    @ApiResponse(responseCode = "200", description = "Profile updated")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Client profile not found")
    @PutMapping
    ResponseEntity<ClientResponse> update(@Valid @RequestBody ClientRequest client);

    @Operation(summary = "Add internal passport", description = "Attach a Russian internal passport to the current client")
    @ApiResponse(responseCode = "200", description = "Passport added")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "409", description = "Passport already exists")
    @PostMapping("/passport")
    ResponseEntity<PassportResponse> addPassport(@Valid @RequestBody PassportRequest passport);

    @Operation(summary = "Add travel passport", description = "Attach an international travel passport to the current client")
    @ApiResponse(responseCode = "200", description = "Travel passport added")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "409", description = "Travel passport already exists")
    @PostMapping("/travel-passport")
    ResponseEntity<TravelPassportResponse> addTravelPassport(@Valid @RequestBody TravelPassportRequest passport);

    @Operation(summary = "Delete internal passport")
    @ApiResponse(responseCode = "200", description = "Passport deleted")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Passport not found")
    @DeleteMapping("/passport")
    ResponseEntity<Void> deletePassport();

    @Operation(summary = "Delete travel passport")
    @ApiResponse(responseCode = "200", description = "Travel passport deleted")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Travel passport not found")
    @DeleteMapping("/travel-passport")
    ResponseEntity<Void> deleteTravelPassport();

    @Operation(summary = "Update internal passport")
    @ApiResponse(responseCode = "200", description = "Passport updated")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Passport not found")
    @PutMapping("/passport")
    ResponseEntity<PassportResponse> updatePassport(@Valid @RequestBody PassportRequest passport);

    @Operation(summary = "Update travel passport")
    @ApiResponse(responseCode = "200", description = "Travel passport updated")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Travel passport not found")
    @PutMapping("/travel-passport")
    ResponseEntity<TravelPassportResponse> updateTravelPassport(@Valid @RequestBody TravelPassportRequest passport);
}
