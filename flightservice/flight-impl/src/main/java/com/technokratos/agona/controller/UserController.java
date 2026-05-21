package com.technokratos.agona.controller;

import com.technokratos.agona.api.UserApi;
import com.technokratos.agona.client.UserServiceClient;
import com.technokratos.agona.dtos.response.ClientResponse;
import com.technokratos.agona.security.userdetails.AccountUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;


@RestController
@RequiredArgsConstructor
public class UserController implements UserApi {

    private final UserServiceClient userServiceClient;

    @Override
    public ResponseEntity<ClientResponse> getPassengerProfile() {
        AccountUserDetails accountResponse = (AccountUserDetails)
                SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(userServiceClient.getClientProfile(UUID.fromString(accountResponse.getUsername())));
    }
}
