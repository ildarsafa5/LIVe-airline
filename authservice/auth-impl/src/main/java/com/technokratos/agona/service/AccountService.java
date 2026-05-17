package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.EmailRequest;
import com.technokratos.agona.dtos.request.PasswordRequest;
import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.exception.AccountNotFoundException;
import com.technokratos.agona.exception.PasswordException;
import com.technokratos.agona.mapper.AccountMapper;
import com.technokratos.agona.model.Account;
import com.technokratos.agona.repository.AccountRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;


@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;


    public AccountService(AccountRepository accountRepository, AccountMapper accountMapper,PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Cacheable(value = "accounts",key = "#accountId")
    public AccountResponse findById(UUID accountId) {
        return accountMapper.toResponse(accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException(String.format("Account with id %s not found!", accountId))));
    }

    @Transactional
    @CachePut(value = "accounts",key = "#accountId")
    public void updatePassword(UUID accountId, PasswordRequest passwordRequest) {
        Account account = accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException(String.format("Account with id %s not found!", accountId)));
        if (!passwordEncoder.matches(passwordRequest.getCurrentPassword(),account.getPassword())) {
            throw new PasswordException("Wrong password");
        }
        account.setUpdatedAt(Instant.now());
        account.setPassword(passwordEncoder.encode(passwordRequest.getNewPassword()));
    }

    @Transactional
    @CachePut(value = "accounts",key = "#accountId")
    public void updateEmail(UUID accountId, EmailRequest emailRequest) {
        String email = emailRequest.getEmail();
        if (accountRepository.findByEmail(email).orElse(null) != null) {
            throw new IllegalArgumentException("Email already exists");
        }
        Account account = accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException(String.format("Account with id %s not found!", accountId)));
        account.setUpdatedAt(Instant.now());
        account.setEmail(email);
    }

}
