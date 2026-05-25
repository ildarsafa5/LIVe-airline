package com.technokratos.agona.api;

import com.technokratos.agona.dtos.request.CabbieRegisterRequest;
import com.technokratos.agona.dtos.request.ClientRegisterRequest;
import com.technokratos.agona.dtos.request.LoginRequest;
import com.technokratos.agona.dtos.request.RefreshTokenRequest;
import com.technokratos.agona.dtos.response.TokenCoupleResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@Tag(name = "Auth", description = "Authentication and registration")
@RequestMapping("/auth")
public interface AuthApi {

    @Operation(summary = "Log in", description = "Exchange email and password for access and refresh tokens")
    @ApiResponse(responseCode = "200", description = "Tokens issued")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Wrong email or password")
    @PostMapping("/login")
    ResponseEntity<TokenCoupleResponse> login(@Valid @RequestBody LoginRequest loginRequest);

    @Operation(summary = "Refresh tokens", description = "Issue a new access/refresh token pair using a valid refresh token")
    @ApiResponse(responseCode = "200", description = "New tokens issued")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Refresh token is missing, expired or revoked")
    @GetMapping("/refresh")
    ResponseEntity<TokenCoupleResponse> refresh(@Valid @RequestBody RefreshTokenRequest refreshToken);

    @Operation(summary = "Log out", description = "Revoke the refresh token so it cannot be used again")
    @ApiResponse(responseCode = "200", description = "Token revoked")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Refresh token is invalid")
    @DeleteMapping("/logout")
    ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest refreshToken);

    @Operation(summary = "Register a client account", description = "Create a new CLIENT account and profile (first/last/middle name, date of birth)")
    @ApiResponse(responseCode = "200", description = "Client registered")
    @ApiResponse(responseCode = "400", description = "Invalid request body (bad email, weak password, missing fields)")
    @ApiResponse(responseCode = "409", description = "Account with this email already exists")
    @PostMapping("/register/client")
    ResponseEntity<Void> registerClient(@Valid @RequestBody ClientRegisterRequest clientRegisterRequest);

    @Operation(summary = "Register a cabbie account", description = "Create a new CABBIE account and profile (first/last/middle name, phone, city)")
    @ApiResponse(responseCode = "200", description = "Cabbie registered")
    @ApiResponse(responseCode = "400", description = "Invalid request body (bad email, weak password, missing fields)")
    @ApiResponse(responseCode = "409", description = "Account with this email already exists")
    @PostMapping("/register/cabbie")
    ResponseEntity<Void> registerCabbie(@Valid @RequestBody CabbieRegisterRequest cabbieRegisterRequest);

}
