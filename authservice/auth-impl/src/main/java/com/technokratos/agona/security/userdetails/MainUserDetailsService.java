package com.technokratos.agona.security.userdetails;

import com.technokratos.agona.exception.AccountNotFoundException;
import com.technokratos.agona.model.Account;
import com.technokratos.agona.repository.AccountRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

@Component
public class MainUserDetailsService implements UserDetailsService {

    private final AccountRepository  accountRepository;

    public MainUserDetailsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountUserDetails loadUserByUsername(String email) throws AccountNotFoundException {
        Account account = accountRepository.findByEmail(email).orElseThrow(() -> new AccountNotFoundException(String.format("Account with email %s not found", email)));
        return new AccountUserDetails(account.getRole(),account.getAccountId(),account.getEmail(),account.getPassword());
    }
}
