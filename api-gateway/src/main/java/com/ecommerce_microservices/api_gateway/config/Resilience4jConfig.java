package com.ecommerce_microservices.api_gateway.config;


import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4jBulkheadProvider;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4jBulkheadConfigurationBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class Resilience4jConfig {

    @Bean
    public Customizer<ReactiveResilience4JCircuitBreakerFactory> defaultCircuitBreakerCustomizer() {
        return factory -> factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
                .circuitBreakerConfig(CircuitBreakerConfig.ofDefaults())
                .timeLimiterConfig(TimeLimiterConfig.custom()
                        .timeoutDuration(Duration.ofSeconds(5))
                        .build())
                .build());
    }

    @Bean
    public Customizer<ReactiveResilience4jBulkheadProvider> inventoryBulkheadCustomizer() {
        return provider -> provider.configure(builder -> builder
                        .bulkheadConfig(BulkheadConfig.custom()
                                .maxConcurrentCalls(20)
                                .maxWaitDuration(Duration.ofMillis(500))
                                .build()),
                "inventory-service");
    }

    @Bean
    public Customizer<ReactiveResilience4jBulkheadProvider> notificationBulkheadCustomizer() {
        return provider -> provider.configure(builder -> builder
                        .bulkheadConfig(BulkheadConfig.custom()
                                .maxConcurrentCalls(100)
                                .maxWaitDuration(Duration.ofMillis(200))
                                .build()),
                "notification-service");
    }

    @Bean
    public Customizer<ReactiveResilience4jBulkheadProvider> orderBulkheadCustomizer() {
        return provider -> provider.configure(builder -> builder
                        .bulkheadConfig(BulkheadConfig.custom()
                                .maxConcurrentCalls(30)
                                .maxWaitDuration(Duration.ofMillis(500))
                                .build()),
                "order-service");
    }

    @Bean
    public Customizer<ReactiveResilience4jBulkheadProvider> productBulkheadCustomizer() {
        return provider -> provider.configure(builder -> builder
                        .bulkheadConfig(BulkheadConfig.custom()
                                .maxConcurrentCalls(50)
                                .maxWaitDuration(Duration.ofMillis(500))
                                .build()),
                "product-service");
    }
}