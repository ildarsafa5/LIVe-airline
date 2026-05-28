package com.technokratos.agona.filter;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class BlockGetFilterTest {

    private final BlockGetFilter filter = new BlockGetFilter();

    @Test
    void blocksGetRequestsForSensitiveResourcePaths() {
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        MockServerWebExchange exchange = exchange(HttpMethod.GET, "/api/bookings/123e4567-e89b-12d3-a456-426614174000");

        filter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        verifyNoInteractions(chain);
    }

    @Test
    void allowsNonGetRequestsForSensitiveResourcePaths() {
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(Mono.empty());
        MockServerWebExchange exchange = exchange(HttpMethod.POST, "/api/bookings/123e4567-e89b-12d3-a456-426614174000");

        filter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    @Test
    void allowsGetRequestsForOtherPaths() {
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(Mono.empty());
        MockServerWebExchange exchange = exchange(HttpMethod.GET, "/api/flights/search");

        filter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    private static MockServerWebExchange exchange(HttpMethod method, String path) {
        return MockServerWebExchange.from(MockServerHttpRequest.method(method, path).build());
    }
}
