package com.technokratos.agona.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.technokratos.agona.annotation.NoLogging;
import com.technokratos.agona.api.AuthApi;
import com.technokratos.agona.dtos.request.*;
import com.technokratos.agona.dtos.response.TokenCoupleResponse;
import com.technokratos.agona.security.service.JwtService;
import com.technokratos.agona.security.userdetails.AccountUserDetails;
import com.technokratos.agona.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@NoLogging
public class AuthController implements AuthApi {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    public ResponseEntity<TokenCoupleResponse> login(LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }

    public ResponseEntity<TokenCoupleResponse> refresh(RefreshTokenRequest refreshToken) {
        return ResponseEntity.ok(jwtService.refreshTokens(refreshToken));
    }

    public ResponseEntity<Void> logout(RefreshTokenRequest refreshToken) {
        authService.logout(refreshToken);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<Void> registerClient(ClientRegisterRequest clientRegisterRequest) throws JsonProcessingException {
        authService.registerClient(clientRegisterRequest);
        return ResponseEntity.ok().build();
    }

//    public ResponseEntity registerCabbie(@Valid CabbieRegisterRequest cabbieRegisterRequest) {
//        authService.registerCabbie(cabbieRegisterRequest);
//        return ResponseEntity.ok().build();
//    }

}
