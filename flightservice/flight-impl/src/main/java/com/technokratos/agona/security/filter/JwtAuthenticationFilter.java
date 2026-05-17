package com.technokratos.agona.security.filter;

import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.util.HttpUtil;
import com.technokratos.agona.util.JwtUtil;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final SecretKey jwtSecret;

    public JwtAuthenticationFilter(String jwtSecret) {
        this.jwtSecret = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws IOException {
        String header = request.getHeader("Authorization");

        try {
            if (header == null || header.isEmpty()) {
                filterChain.doFilter(request, response);
                return;
            }
            String jwtToken = HttpUtil.getToken(header);
            JwtUtil.validateToken(jwtToken, jwtSecret);
            AccountResponse accountResponse = JwtUtil.extractUser(jwtToken, jwtSecret);
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    accountResponse,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + accountResponse.getRole().name()))
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            HttpUtil.putExceptionInResponse(request, response, e, HttpServletResponse.SC_UNAUTHORIZED);
        }
    }
}