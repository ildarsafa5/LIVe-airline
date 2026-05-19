package com.technokratos.agona.api;


import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.request.PassportRequest;
import com.technokratos.agona.dtos.request.TravelPassportRequest;
import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.dtos.response.PassportResponse;
import com.technokratos.agona.dtos.response.TravelPassportResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@Tag(name = "Clients")
@RequestMapping("/api/client")
public interface ClientApi {

    @GetMapping
    ResponseEntity<ClientResponse> getMe();

    @GetMapping("/{accountId}")
    ResponseEntity<ClientResponse> getById(@PathVariable UUID accountId);

    @PutMapping
    ResponseEntity<ClientResponse> update(@Valid @RequestBody ClientRequest client);

    @PostMapping("/passport")
    ResponseEntity<PassportResponse> addPassport(@Valid @RequestBody PassportRequest passport);

    @PostMapping("/travel-passport")
    ResponseEntity<TravelPassportResponse> addTravelPassport(@Valid @RequestBody TravelPassportRequest passport);

    @DeleteMapping("/passport")
    ResponseEntity<Void> deletePassport();

    @DeleteMapping("/travel-passport")
    ResponseEntity<Void> deleteTravelPassport();

    @PutMapping("/passport")
    ResponseEntity<PassportResponse> updatePassport(@Valid @RequestBody PassportRequest passport);

    @PutMapping("/travel-passport")
    ResponseEntity<TravelPassportResponse> updateTravelPassport(@Valid @RequestBody TravelPassportRequest passport);
}
