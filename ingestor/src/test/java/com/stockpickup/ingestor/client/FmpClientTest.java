package com.stockpickup.ingestor.client;

import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.io.IOException;

class FmpClientTest {

    private MockWebServer mockWebServer;
    private FmpClient fmpClient;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        WebClient.Builder webClientBuilder = WebClient.builder();
        RateLimiterRegistry registry = RateLimiterRegistry.ofDefaults();
        
        fmpClient = new FmpClient(
                webClientBuilder,
                mockWebServer.url("/").toString(),
                "test-api-key",
                registry
        );
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void testGetQuote() {
        mockWebServer.enqueue(new MockResponse()
                .setBody("[{\"symbol\":\"AAPL\", \"price\": 150.0}]")
                .addHeader("Content-Type", "application/json"));

        StepVerifier.create(fmpClient.getQuote("AAPL"))
                .expectNext("[{\"symbol\":\"AAPL\", \"price\": 150.0}]")
                .verifyComplete();
    }
}
