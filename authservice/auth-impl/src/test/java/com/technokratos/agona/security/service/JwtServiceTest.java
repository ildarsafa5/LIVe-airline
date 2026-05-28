package com.technokratos.agona.security.service;

import com.technokratos.agona.dtos.request.RefreshTokenRequest;
import com.technokratos.agona.dtos.response.TokenCoupleResponse;
import com.technokratos.agona.enums.Role;
import com.technokratos.agona.exception.AccountNotFoundException;
import com.technokratos.agona.exception.InvalidRefreshTokenException;
import com.technokratos.agona.model.Account;
import com.technokratos.agona.model.RefreshToken;
import com.technokratos.agona.repository.AccountRepository;
import com.technokratos.agona.repository.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private static Path privateKeyPath;
    private static Path publicKeyPath;
    private static KeyPair keyPair;

    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private AccountRepository accountRepository;

    private JwtService jwtService;

    @BeforeAll
    static void generateKeys(@TempDir Path tempDir) throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        keyPair = kpg.generateKeyPair();

        String privatePem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(keyPair.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";
        String publicPem = "-----BEGIN PUBLIC KEY-----\n"
                + Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(keyPair.getPublic().getEncoded())
                + "\n-----END PUBLIC KEY-----";

        privateKeyPath = tempDir.resolve("private.pem");
        publicKeyPath = tempDir.resolve("public.pem");
        Files.writeString(privateKeyPath, privatePem);
        Files.writeString(publicKeyPath, publicPem);
    }

    @BeforeEach
    void setUp() throws Exception {
        jwtService = new JwtService(
                "auth-key-1",
                privateKeyPath.toString(),
                publicKeyPath.toString(),
                7L * 24 * 3600 * 1000,    // refresh: 7 days
                3600L * 1000,             // access: 1 hour
                refreshTokenRepository,
                accountRepository
        );
    }

    @Test
    void generateAccessTokenProducesVerifiableJwtWithClaims() {
        UUID accountId = UUID.randomUUID();
        String token = jwtService.generateAccessToken("user@x.ru", accountId.toString(), Role.CLIENT);

        Jws<Claims> parsed = Jwts.parser()
                .verifyWith(jwtService.getPublicKey())
                .build()
                .parseSignedClaims(token);

        assertThat(parsed.getHeader().getKeyId()).isEqualTo("auth-key-1");
        assertThat(parsed.getPayload().getSubject()).isEqualTo(accountId.toString());
        assertThat(parsed.getPayload().get("role", String.class)).isEqualTo("CLIENT");
        assertThat(parsed.getPayload().get("email", String.class)).isEqualTo("user@x.ru");
        assertThat(parsed.getPayload().getExpiration()).isAfter(parsed.getPayload().getIssuedAt());
    }

    @Test
    void generateRefreshTokenSavesUuidWithExpiration() {
        UUID accountId = UUID.randomUUID();

        String token = jwtService.generateRefreshToken(accountId.toString());

        assertThat(token).matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
        verify(refreshTokenRepository).save(argThat(rt ->
                rt.getToken().equals(token)
                        && rt.getAccountId().equals(accountId)
                        && rt.getIssuedAt() != null
                        && rt.getExpiresAt().isAfter(Instant.now())
        ));
    }

    @Test
    void deleteRefreshTokenCallsRepository() {
        RefreshTokenRequest req = new RefreshTokenRequest();
        req.setRefreshToken("tok-1");

        jwtService.deleteRefreshToken(req);

        verify(refreshTokenRepository).deleteById("tok-1");
    }

    @Test
    void refreshTokensIssuesNewAccessTokenForValidRefresh() {
        UUID accountId = UUID.randomUUID();
        RefreshToken refresh = new RefreshToken();
        refresh.setToken("tok-1");
        refresh.setAccountId(accountId);
        refresh.setIssuedAt(Instant.now().minusSeconds(60));
        refresh.setExpiresAt(Instant.now().plusSeconds(3600));
        refresh.setRevoked(false);

        Account account = new Account();
        account.setAccountId(accountId);
        account.setEmail("u@x.ru");
        account.setRole(Role.CLIENT);

        RefreshTokenRequest req = new RefreshTokenRequest();
        req.setRefreshToken("tok-1");

        when(refreshTokenRepository.findById("tok-1")).thenReturn(Optional.of(refresh));
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        TokenCoupleResponse result = jwtService.refreshTokens(req);

        assertThat(result.getRefreshToken()).isEqualTo("tok-1");
        assertThat(result.getAccessToken()).isNotBlank();

        Jws<Claims> parsed = Jwts.parser()
                .verifyWith(jwtService.getPublicKey())
                .build()
                .parseSignedClaims(result.getAccessToken());
        assertThat(parsed.getPayload().getSubject()).isEqualTo(accountId.toString());
    }

    @Test
    void refreshTokensRejectsMissingToken() {
        RefreshTokenRequest req = new RefreshTokenRequest();
        req.setRefreshToken("nope");
        when(refreshTokenRepository.findById("nope")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jwtService.refreshTokens(req))
                .isInstanceOf(InvalidRefreshTokenException.class);
    }

    @Test
    void refreshTokensRejectsExpiredAndDeletesIt() {
        RefreshToken expired = new RefreshToken();
        expired.setToken("old");
        expired.setAccountId(UUID.randomUUID());
        expired.setIssuedAt(Instant.now().minusSeconds(7200));
        expired.setExpiresAt(Instant.now().minusSeconds(60));
        RefreshTokenRequest req = new RefreshTokenRequest();
        req.setRefreshToken("old");
        when(refreshTokenRepository.findById("old")).thenReturn(Optional.of(expired));

        assertThatThrownBy(() -> jwtService.refreshTokens(req))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessageContaining("expired");
        verify(refreshTokenRepository).delete(expired);
    }

    @Test
    void refreshTokensRejectsRevoked() {
        RefreshToken revoked = new RefreshToken();
        revoked.setToken("r");
        revoked.setAccountId(UUID.randomUUID());
        revoked.setExpiresAt(Instant.now().plusSeconds(3600));
        revoked.setRevoked(true);
        RefreshTokenRequest req = new RefreshTokenRequest();
        req.setRefreshToken("r");
        when(refreshTokenRepository.findById("r")).thenReturn(Optional.of(revoked));

        assertThatThrownBy(() -> jwtService.refreshTokens(req))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessageContaining("revoked");
    }

    @Test
    void refreshTokensThrowsWhenAccountMissing() {
        RefreshToken refresh = new RefreshToken();
        refresh.setToken("tok");
        refresh.setAccountId(UUID.randomUUID());
        refresh.setExpiresAt(Instant.now().plusSeconds(3600));
        refresh.setRevoked(false);
        RefreshTokenRequest req = new RefreshTokenRequest();
        req.setRefreshToken("tok");
        when(refreshTokenRepository.findById("tok")).thenReturn(Optional.of(refresh));
        when(accountRepository.findById(refresh.getAccountId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jwtService.refreshTokens(req))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void publicKeyAndKidExposedForJwksEndpoint() {
        assertThat(jwtService.getKeyId()).isEqualTo("auth-key-1");
        assertThat(jwtService.getPublicKey()).isNotNull();
        assertThat(jwtService.getPublicKey().getAlgorithm()).isEqualTo("RSA");
    }
}
