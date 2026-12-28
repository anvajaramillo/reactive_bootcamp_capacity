package com.reactive.bootcamp.capacity.infrastructure.adapters.webclientadapter.technology.config;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TechnologyResilienceConfig {

    public static final String TECHNOLOGY_INSTANCE = "technology";

    @Bean
    public CircuitBreaker technologyCircuitBreaker(CircuitBreakerRegistry circuitBreakerRegistry) {
        return circuitBreakerRegistry.circuitBreaker(TECHNOLOGY_INSTANCE);
    }

    @Bean
    public Bulkhead technologyBulkhead(BulkheadRegistry bulkheadRegistry) {
        return bulkheadRegistry.bulkhead(TECHNOLOGY_INSTANCE);
    }
}