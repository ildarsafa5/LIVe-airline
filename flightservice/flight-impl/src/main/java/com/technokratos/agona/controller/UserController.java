package com.technokratos.agona.controller;

import com.technokratos.agona.api.UserApi;
import com.technokratos.agona.client.UserServiceClient;
import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.dtos.response.ClientResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@RestController
@RequiredArgsConstructor
public class UserController implements UserApi {

    private final UserServiceClient userServiceClient;

    @Override
    public ResponseEntity<ClientResponse> getPassengerProfile() {
        HttpServletRequest request = ((ServletRequestAttributes)
                RequestContextHolder.getRequestAttributes()).getRequest();
        String auth = request.getHeader("Authorization");
        AccountResponse accountResponse = (AccountResponse)
                SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(userServiceClient.getClientProfile(auth, accountResponse.getAccountId()));
    }
}
