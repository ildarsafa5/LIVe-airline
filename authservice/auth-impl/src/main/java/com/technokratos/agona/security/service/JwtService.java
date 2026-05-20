package com.technokratos.agona.security.service;


import com.technokratos.agona.annotation.NoLogging;
import com.technokratos.agona.dtos.request.RefreshTokenRequest;
import com.technokratos.agona.dtos.response.TokenCoupleResponse;
import com.technokratos.agona.enums.Role;
import com.technokratos.agona.exception.AccountNotFoundException;
import com.technokratos.agona.exception.InvalidRefreshTokenException;
import com.technokratos.agona.model.Account;
import com.technokratos.agona.model.RefreshToken;
import com.technokratos.agona.repository.AccountRepository;
import com.technokratos.agona.repository.RefreshTokenRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;


@Service
@NoLogging
public class JwtService {

    private final SecretKey secretKey;
    private final Long accessTokenExpirationTime;
    private final Long refreshTokenExpirationTime;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AccountRepository accountRepository;

    public JwtService( @Value("${jwt.secret}") String jwtSecret,
                       @Value("${jwt.refreshtokenexpirationtime}") Long refreshTokenExpirationTime,
                       @Value("${jwt.accesstokenexpirationtime}") Long accessTokenExpirationTime,
                       RefreshTokenRepository refreshTokenRepository, AccountRepository accountRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.accessTokenExpirationTime = accessTokenExpirationTime;
        this.refreshTokenExpirationTime = refreshTokenExpirationTime;
        this.secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        this.accountRepository = accountRepository;
    }

    public String generateAccessToken(String email,String accountId, Role role) {
        Instant now = Instant.now();
        Date issuedAt = Date.from(now);
        Date expiration = Date.from(now.plusMillis(accessTokenExpirationTime));

        return Jwts.builder()
                .subject(accountId)
                .claim("role", role.name())
                .claim("email",email)
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String generateRefreshToken(String accountId) {
        String token = UUID.randomUUID().toString();
        RefreshToken refreshJwtToken = new RefreshToken();
        refreshJwtToken.setToken(token);
        refreshJwtToken.setAccountId(UUID.fromString(accountId));
        refreshJwtToken.setIssuedAt(Instant.now());
        refreshJwtToken.setExpiresAt(Instant.now().plusMillis(refreshTokenExpirationTime));
        refreshTokenRepository.save(refreshJwtToken);
        return token;
    }

    public void deleteRefreshToken(RefreshTokenRequest refreshToken) {
        refreshTokenRepository.deleteById(refreshToken.getRefreshToken());
    }

    public TokenCoupleResponse refreshTokens(RefreshTokenRequest refreshTokenRequest) {
        String refreshToken = refreshTokenRequest.getRefreshToken();
        RefreshToken refreshJwtToken = refreshTokenRepository.findById(refreshToken).orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));
        if (refreshJwtToken.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshJwtToken);
            throw new InvalidRefreshTokenException("Refresh token expired");
        }
        if (refreshJwtToken.isRevoked()) {
            throw new InvalidRefreshTokenException("Refresh token is revoked");
        }
        Account account = accountRepository.findById(refreshJwtToken.getAccountId()).orElseThrow(() -> new AccountNotFoundException(String.format("Account with id %s not found!", refreshJwtToken.getAccountId())));
        String accessToken = generateAccessToken(account.getEmail(),account.getAccountId().toString(), account.getRole());
        return new TokenCoupleResponse(refreshToken, accessToken);
    }

}
