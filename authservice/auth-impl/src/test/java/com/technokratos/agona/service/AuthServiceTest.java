package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.ClientRegisterRequest;
import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.dtos.request.RefreshTokenRequest;
import com.technokratos.agona.dtos.request.RegisterRequest;
import com.technokratos.agona.enums.Role;
import com.technokratos.agona.exception.InvalidRefreshTokenException;
import com.technokratos.agona.mapper.RegisterMapper;
import com.technokratos.agona.model.Account;
import com.technokratos.agona.model.RefreshToken;
import com.technokratos.agona.repository.AccountRepository;
import com.technokratos.agona.repository.RefreshTokenRepository;
import com.technokratos.agona.security.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private AccountRepository accountRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private OutboxEventService outboxEventService;
    @Mock
    private RegisterMapper registerMapper;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(refreshTokenRepository, jwtService, authenticationManager,
                accountRepository, passwordEncoder, outboxEventService, registerMapper);
    }

    @Test
    void registerCreatesAccountWithEncodedPasswordAndRole() {
        RegisterRequest request = registerRequest("client@test.local", "raw-password");
        when(accountRepository.findByEmail("client@test.local")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("raw-password")).thenReturn("encoded");
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Account account = authService.register(request, Role.CLIENT);

        assertThat(account.getEmail()).isEqualTo("client@test.local");
        assertThat(account.getPassword()).isEqualTo("encoded");
        assertThat(account.getRole()).isEqualTo(Role.CLIENT);
        assertThat(account.getCreatedAt()).isNotNull();
    }

    @Test
    void registerRejectsDuplicateEmail() {
        RegisterRequest request = registerRequest("client@test.local", "raw-password");
        when(accountRepository.findByEmail("client@test.local")).thenReturn(Optional.of(new Account()));

        assertThatThrownBy(() -> authService.register(request, Role.CLIENT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already exists");
        verify(accountRepository, never()).save(any());
    }

    @Test
    void registerClientCreatesAccountAndOutboxClientRequest() {
        UUID accountId = UUID.randomUUID();
        ClientRegisterRequest request = new ClientRegisterRequest();
        request.setEmail("client@test.local");
        request.setPassword("raw-password");
        request.setFirstName("Ivan");
        request.setLastName("Ivanov");
        request.setDateOfBirth(LocalDate.of(1990, 1, 1));
        ClientRequest clientRequest = new ClientRequest();
        when(accountRepository.findByEmail("client@test.local")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("raw-password")).thenReturn("encoded");
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            account.setAccountId(accountId);
            return account;
        });
        when(registerMapper.toClientRequest(request)).thenReturn(clientRequest);

        authService.registerClient(request);

        assertThat(clientRequest.getAccountId()).isEqualTo(accountId.toString());
        verify(outboxEventService).saveClientRequest(clientRequest);
    }

    @Test
    void logoutDeletesStoredRefreshTokenAndReturnsAccountId() {
        UUID accountId = UUID.randomUUID();
        RefreshToken token = new RefreshToken();
        token.setToken("refresh-token");
        token.setAccountId(accountId);
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("refresh-token");
        when(refreshTokenRepository.findById("refresh-token")).thenReturn(Optional.of(token));

        UUID result = authService.logout(request);

        assertThat(result).isEqualTo(accountId);
        verify(jwtService).deleteRefreshToken(request);
    }

    @Test
    void logoutRejectsMissingRefreshToken() {
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("missing");
        when(refreshTokenRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.logout(request))
                .isInstanceOf(InvalidRefreshTokenException.class);
    }

    private static RegisterRequest registerRequest(String email, String password) {
        RegisterRequest request = new RegisterRequest();
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }
}
