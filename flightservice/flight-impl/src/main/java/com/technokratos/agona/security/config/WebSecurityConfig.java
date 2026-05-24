package com.technokratos.agona.security.config;

import com.technokratos.agona.security.filter.JwtAuthenticationFilter;
import com.technokratos.agona.security.userdetails.JwtUserDetailsService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationProvider;

import java.security.interfaces.RSAPublicKey;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    private final RSAPublicKey publicKey;
    private final JwtUserDetailsService jwtUserDetailsService;

    public WebSecurityConfig(RSAPublicKey publicKey,JwtUserDetailsService jwtUserDetailsService) {
        this.jwtUserDetailsService = jwtUserDetailsService;
        this.publicKey = publicKey;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/flights/search",
                                "/api/flights/{id}/seats",
                                "/api/flights/{id}",
                                "/api/bookings/{id}"
                        ).permitAll()
                        .requestMatchers("/api/flights/**").hasRole("SCHEDULER")
                        .requestMatchers("/api/aircrafts/**",
                                "/api/airports/**").hasRole("ADMIN")
                        .requestMatchers("/api/bookings/**",
                                "/api/tickets" ).hasRole("CLIENT")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        ProviderManager providerManager = new ProviderManager(jwtAuthenticationProvider());
        return providerManager;
    }

    @Bean
    public AuthenticationProvider jwtAuthenticationProvider() {
        PreAuthenticatedAuthenticationProvider preAuthenticatedAuthenticationProvider = new PreAuthenticatedAuthenticationProvider();
        preAuthenticatedAuthenticationProvider.setPreAuthenticatedUserDetailsService(jwtUserDetailsService);
        preAuthenticatedAuthenticationProvider.setThrowExceptionWhenTokenRejected(false);
        return preAuthenticatedAuthenticationProvider;
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(publicKey,authenticationManager());
    }
}
