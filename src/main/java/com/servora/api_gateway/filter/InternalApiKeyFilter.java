package com.servora.api_gateway.filter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class InternalApiKeyFilter implements GlobalFilter {

    @Value("${servora.security.internal-api-key}")
    private String internalApiKey;

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String requestId= UUID.randomUUID().toString();

        ServerWebExchange modifiedExchange = exchange.mutate()
                .request(exchange.getRequest().mutate()
                        .headers(headers -> {
                            headers.set("X-API-Key", internalApiKey);
                            headers.set("X-Request-ID", requestId);
                        })
                        .build())
                .build();

        modifiedExchange.getResponse()
                .getHeaders()
                .set("X-Request-ID", requestId);

        return chain.filter(modifiedExchange);
    }

}