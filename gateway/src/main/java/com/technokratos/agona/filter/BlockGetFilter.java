package com.technokratos.agona.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import java.util.List;


@Component
public class BlockGetFilter implements GlobalFilter {

    private final List<String> blockedPatterns = List.of(
        "/api/client/{accountId}",
        "/api/bookings/{id}",
        "/api/flights/{id}"
    );
    
    private final AntPathMatcher matcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();
        
        if ("GET".equals(method)) {
            for (String pattern : blockedPatterns) {
                if (matcher.match(pattern, path)) {
                    exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                    return exchange.getResponse().setComplete();
                }
            }
        }
        return chain.filter(exchange);
    }
}