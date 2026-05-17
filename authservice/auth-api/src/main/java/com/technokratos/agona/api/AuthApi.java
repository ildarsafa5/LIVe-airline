package com.technokratos.agona.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.technokratos.agona.dtos.request.ClientRegisterRequest;
import com.technokratos.agona.dtos.request.LoginRequest;
import com.technokratos.agona.dtos.request.RefreshTokenRequest;
import com.technokratos.agona.dtos.response.TokenCoupleResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@Tag(name = "Auth")
@RequestMapping("/auth")
public interface AuthApi {

    @PostMapping("/login")
    ResponseEntity<TokenCoupleResponse> login(@Valid @RequestBody LoginRequest loginRequest);

    @GetMapping("/refresh")
    ResponseEntity<TokenCoupleResponse> refresh(@Valid @RequestBody RefreshTokenRequest refreshToken);

    @DeleteMapping("/logout")
    ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest refreshToken);

    @PostMapping("/register/client")
    ResponseEntity<Void> registerClient(@Valid @RequestBody ClientRegisterRequest clientRegisterRequest) throws JsonProcessingException;

//    @PostMapping("/register/cabbie")
//    ResponseEntity registerCabbie(@RequestBody CabbieRegisterRequest cabbieRegisterRequest);

}
