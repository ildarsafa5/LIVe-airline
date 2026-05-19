package com.technokratos.agona.security.filter;


import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.exceptions.InvalidAccessTokenException;
import com.technokratos.agona.util.HttpUtil;
import com.technokratos.agona.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;
import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;


public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final SecretKey jwtSecret;
    private final AuthenticationManager authenticationManager;
    private final List<String> publicPaths = List.of("/swagger-ui", "/v3/api-docs", "/swagger-ui.html","/error");

    public JwtAuthenticationFilter(String jwtSecret, AuthenticationManager authenticationManager) {
        this.jwtSecret = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        this.authenticationManager = authenticationManager;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return publicPaths.stream().anyMatch(request.getServletPath()::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws IOException {
        try {
            String header = request.getHeader("Authorization");
            String jwtToken = HttpUtil.getToken(header);
            Claims claims = JwtUtil.validateToken(jwtToken,jwtSecret);
            if (checkIssuer(claims,request)) {
                filterChain.doFilter(request,response);
                return;
            }
            AccountResponse accountResponse = JwtUtil.extractUser(jwtToken,jwtSecret);
            PreAuthenticatedAuthenticationToken authentication = new PreAuthenticatedAuthenticationToken(accountResponse,jwtToken);
            SecurityContextHolder.getContext().setAuthentication(authenticationManager.authenticate(authentication));
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            HttpUtil.putExceptionInResponse(request,response,e, HttpServletResponse.SC_UNAUTHORIZED);
        }
    }


    private boolean checkIssuer(Claims claims, HttpServletRequest request) {
        if ("GET".equals(request.getMethod()) && request.getServletPath().startsWith("/client/") && request.getServletPath().length() > "/client/".length()) {
            if (!"flight-service".equals(claims.getIssuer())) {
                throw new InvalidAccessTokenException("Invalid token");
            }
            return true;
        }
        return false;
    }

}
