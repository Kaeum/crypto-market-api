package com.cryptomarket.exchange.common;

import com.cryptomarket.domain.market.Exchange;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.function.Supplier;

@Component
public class ExchangeCircuitBreaker {

    private static final Logger log = LoggerFactory.getLogger(ExchangeCircuitBreaker.class);

    private final CircuitBreakerRegistry registry;

    public ExchangeCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .permittedNumberOfCallsInHalfOpenState(3)
                .build();
        this.registry = CircuitBreakerRegistry.of(config);
    }

    public <T> T execute(Exchange exchange, Supplier<T> supplier) {
        CircuitBreaker cb = registry.circuitBreaker(exchange.name());
        return cb.executeSupplier(supplier);
    }

    public void execute(Exchange exchange, Runnable runnable) {
        CircuitBreaker cb = registry.circuitBreaker(exchange.name());
        cb.executeRunnable(runnable);
    }

    public CircuitBreaker.State getState(Exchange exchange) {
        return registry.circuitBreaker(exchange.name()).getState();
    }
}
