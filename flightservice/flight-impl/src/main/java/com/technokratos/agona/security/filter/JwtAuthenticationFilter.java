package com.technokratos.agona.security.filter;

import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.util.HttpUtil;
import com.technokratos.agona.util.JwtUtil;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.bouncycastle.jcajce.provider.asymmetric.RSA;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;
import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.interfaces.RSAPublicKey;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final RSAPublicKey publicKey;
    private final AuthenticationManager authenticationManager;

    public JwtAuthenticationFilter(RSAPublicKey publicKey, AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
        this.publicKey = publicKey;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();

        return path.startsWith("/error") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs") ||
                path.equals("/swagger-ui.html") ||
                ("GET".equals(method) && (
                        path.equals("/api/flights/search") ||
                                path.matches("/api/(flights|bookings|airports)/[^/]+(/seats)?") ||
                                path.equals("/api/airports")
                ));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws IOException {

        try {
            String header = request.getHeader("Authorization");
            String jwtToken = HttpUtil.getToken(header);
            JwtUtil.validateToken(jwtToken, publicKey);
            AccountResponse accountResponse = JwtUtil.extractUser(jwtToken, publicKey);
            PreAuthenticatedAuthenticationToken authentication = new PreAuthenticatedAuthenticationToken(
                    accountResponse,
                    jwtToken
            );
            SecurityContextHolder.getContext().setAuthentication(authenticationManager.authenticate(authentication));
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            HttpUtil.putExceptionInResponse(request, response, e, HttpServletResponse.SC_UNAUTHORIZED);
        }
    }
}