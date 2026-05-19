package com.technokratos.agona.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.technokratos.agona.annotation.NoLogging;
import com.technokratos.agona.dtos.request.*;
import com.technokratos.agona.dtos.response.TokenCoupleResponse;
import com.technokratos.agona.enums.Role;
import com.technokratos.agona.exception.InvalidRefreshTokenException;
import com.technokratos.agona.exceptions.AuthenticationException;
import com.technokratos.agona.mapper.RegisterMapper;
import com.technokratos.agona.model.Account;
import com.technokratos.agona.model.RefreshToken;
import com.technokratos.agona.repository.AccountRepository;
import com.technokratos.agona.repository.RefreshTokenRepository;
import com.technokratos.agona.security.service.JwtService;
import com.technokratos.agona.security.userdetails.AccountUserDetails;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;


@Service
@NoLogging
public class AuthService {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final RegisterMapper registerMapper;
    private final OutboxEventService outboxEventService;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthService(RefreshTokenRepository refreshTokenRepository,JwtService jwtService, AuthenticationManager authenticationManager, AccountRepository accountRepository, PasswordEncoder passwordEncoder,OutboxEventService outboxEventService,RegisterMapper registerMapper) {
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.accountRepository = accountRepository;
        this.registerMapper = registerMapper;
        this.refreshTokenRepository = refreshTokenRepository;
        this.outboxEventService = outboxEventService;
    }

    public TokenCoupleResponse login(LoginRequest loginRequest) {
        String email = loginRequest.getEmail();
        String password = loginRequest.getPassword();
        UsernamePasswordAuthenticationToken authenticationToken = (UsernamePasswordAuthenticationToken) authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        AccountUserDetails userDetails = (AccountUserDetails) authenticationToken.getPrincipal();
        Role role = Enum.valueOf(Role.class, userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""));
        return new TokenCoupleResponse(jwtService.generateRefreshToken(userDetails.getUsername()), jwtService.generateAccessToken(userDetails.getEmail(),userDetails.getUsername(), role));
    }

    @Transactional
    public Account register(RegisterRequest registerRequest, Role role) {
        if (accountRepository.findByEmail(registerRequest.getEmail()).orElse(null) != null) {
            throw new IllegalArgumentException("Email already exists");
        }
        Account account = new Account();
        account.setEmail(registerRequest.getEmail());
        account.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        account.setCreatedAt(Instant.now());
        account.setRole(role);
        return accountRepository.save(account);
    }

    @Transactional
    public void registerClient(ClientRegisterRequest clientRegisterRequest) throws JsonProcessingException {
        Account account = register(clientRegisterRequest,Role.CLIENT);
        ClientRequest clientRequest = registerMapper.toClientRequest(clientRegisterRequest);
        clientRequest.setAccountId(account.getAccountId().toString());
        outboxEventService.saveClientRequest(clientRequest);
    }
//    @Transactional
//    public void registerCabbie(CabbieRegisterRequest clientRegisterRequest) {
//        Account account = register(clientRegisterRequest,Role.CLIENT);
//        CabbieRequest cabbieRequest = new CabbieRequest();
//        cabbieRequest.setAccountId(account.getAccountId());
//        //сетить поля таксиста
//        kafkaTemplate.send("cabbie-registration",cabbieRequest);
//    }

    @CacheEvict(value = "accounts",key = "#result")
    public UUID logout(RefreshTokenRequest refreshTokenRequest) {
        RefreshToken refreshToken = refreshTokenRepository.findById(refreshTokenRequest.getRefreshToken()).orElseThrow(() -> new InvalidRefreshTokenException("Refresh token not found"));
        UUID accountId = refreshToken.getAccountId();
        jwtService.deleteRefreshToken(refreshTokenRequest);
        return accountId;
    }
}
