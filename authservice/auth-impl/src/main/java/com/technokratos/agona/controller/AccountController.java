package com.technokratos.agona.controller;

import com.technokratos.agona.api.AccountApi;
import com.technokratos.agona.dtos.request.EmailRequest;
import com.technokratos.agona.dtos.request.PasswordRequest;
import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.security.userdetails.AccountUserDetails;
import com.technokratos.agona.security.userdetails.MainUserDetailsService;
import com.technokratos.agona.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;


@RestController
public class AccountController implements AccountApi {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }


    public ResponseEntity<AccountResponse> getMe() {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(accountService.findById(UUID.fromString(userDetails.getUsername())));
    }

    public ResponseEntity<Void> updatePassword(PasswordRequest passwordRequest) {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        accountService.updatePassword(UUID.fromString(userDetails.getUsername()),passwordRequest);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<Void> updateEmail(EmailRequest emailRequest) {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        accountService.updateEmail(UUID.fromString(userDetails.getUsername()),emailRequest);
        return ResponseEntity.ok().build();
    }

}
