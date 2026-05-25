package com.technokratos.agona.api;

import com.technokratos.agona.dtos.request.EmailRequest;
import com.technokratos.agona.dtos.request.PasswordRequest;
import com.technokratos.agona.dtos.response.AccountResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Accounts", description = "Authenticated account management")
@RequestMapping("/api/account")
public interface AccountApi {

    @Operation(summary = "Get my account", description = "Return account info for the currently authenticated user")
    @ApiResponse(responseCode = "200", description = "Account returned")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @GetMapping
    ResponseEntity<AccountResponse> getMe();

    @Operation(summary = "Change password", description = "Update password for the current account")
    @ApiResponse(responseCode = "200", description = "Password updated")
    @ApiResponse(responseCode = "400", description = "Invalid request body or weak password")
    @ApiResponse(responseCode = "401", description = "Not authenticated or current password incorrect")
    @PutMapping("/password")
    ResponseEntity<Void> updatePassword(@Valid @RequestBody PasswordRequest passwordRequest);

    @Operation(summary = "Change email", description = "Update email for the current account")
    @ApiResponse(responseCode = "200", description = "Email updated")
    @ApiResponse(responseCode = "400", description = "Invalid request body or invalid email")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "409", description = "Email already used by another account")
    @PutMapping("/email")
    ResponseEntity<Void> updateEmail(@Valid @RequestBody EmailRequest emailRequest);
}
