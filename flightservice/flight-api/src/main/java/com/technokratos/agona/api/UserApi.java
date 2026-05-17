package com.technokratos.agona.api;

import com.technokratos.agona.dtos.response.ClientResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Users")
@RequestMapping("/api/users")
public interface UserApi {

    @GetMapping("/me/passenger-profile")
    ResponseEntity<ClientResponse> getPassengerProfile();
}