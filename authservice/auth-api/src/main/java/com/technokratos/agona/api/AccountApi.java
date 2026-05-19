package com.technokratos.agona.api;

import com.technokratos.agona.dtos.request.EmailRequest;
import com.technokratos.agona.dtos.request.PasswordRequest;
import com.technokratos.agona.dtos.response.AccountResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Accounts")
@RequestMapping("/api/account")
public interface AccountApi {

    @GetMapping
    ResponseEntity<AccountResponse> getMe();

    @PutMapping("/password")
    ResponseEntity<Void> updatePassword(@Valid @RequestBody PasswordRequest passwordRequest);

    @PutMapping("/email")
    ResponseEntity<Void> updateEmail(@Valid @RequestBody EmailRequest emailRequest);
}
