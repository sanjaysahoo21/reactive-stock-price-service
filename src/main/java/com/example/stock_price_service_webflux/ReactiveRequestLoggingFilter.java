package com.example.stock_price_service_webflux;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class ReactiveRequestLoggingFilter implements WebFilter {
    private static final Logger log = LoggerFactory.getLogger(ReactiveRequestLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        long startTime = System.currentTimeMillis();
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();
        
        // Only log for /api/**
        if (path.startsWith("/api/")) {
            return chain.filter(exchange).doFinally(signalType -> {
                long duration = System.currentTimeMillis() - startTime;
                log.info("Request: {} {}, Duration: {}ms", request.getMethod().name(), path, duration);
            });
        }
        return chain.filter(exchange);
    }
}