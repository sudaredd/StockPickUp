package com.stockpickup.ingestor.client;

import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.reactor.ratelimiter.operator.RateLimiterOperator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class FmpClient {

    private final WebClient webClient;
    private final io.github.resilience4j.ratelimiter.RateLimiter rateLimiter;

    public FmpClient(
            WebClient.Builder webClientBuilder,
            @Value("${fmp.api.base-url}") String baseUrl,
            @Value("${fmp.api.key}") String apiKey,
            RateLimiterRegistry rateLimiterRegistry) {
        
        this.webClient = webClientBuilder
                .baseUrl(baseUrl)
                .filter((request, next) -> {
                    java.net.URI uri = org.springframework.web.util.UriComponentsBuilder.fromUri(request.url())
                            .queryParam("apikey", apiKey)
                            .build(true)
                            .toUri();
                    return next.exchange(org.springframework.web.reactive.function.client.ClientRequest.from(request).url(uri).build());
                })
                .build();
        this.rateLimiter = rateLimiterRegistry.rateLimiter("fmpRateLimiter");
    }

    public Mono<String> getQuote(String symbol) {
        return webClient.get()
                .uri("/quote/{symbol}", symbol)
                .retrieve()
                .bodyToMono(String.class)
                .transformDeferred(RateLimiterOperator.of(rateLimiter));
    }

    public Mono<String> getIncomeStatement(String symbol) {
        return webClient.get()
                .uri("/income-statement/{symbol}?period=annual", symbol)
                .retrieve()
                .bodyToMono(String.class)
                .transformDeferred(RateLimiterOperator.of(rateLimiter));
    }
}
