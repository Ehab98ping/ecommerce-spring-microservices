package com.ecommerce_microservices.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {

        return builder.routes()
                .route("inventory-service", r -> r
                        .path("/inventory/api/v1/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(c -> c
                                .setName("inventory-service")
                                .setFallbackUri("forward:/fallback")))
                        .uri("lb://INVENTORY-SERVICE"))

                .route("notification-service", r -> r
                        .path("/notifications/api/v1/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(c -> c
                                .setName("notification-service")
                                .setFallbackUri("forward:/fallback")))
                        .uri("lb://NOTIFICATION-SERVICE"))

                .route("order-service", r -> r
                        .path("/orders/api/v1/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(c -> c
                                .setName("order-service")
                                .setFallbackUri("forward:/fallback")))
                        .uri("lb://ORDER-SERVICE"))

                .route("product-service", r -> r
                        .path("/product/api/v1/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(c -> c
                                        .setName("product-service")
                                        .setFallbackUri("forward:/fallback")))
                        .uri("lb://PRODUCT-SERVICE"))
                .build();
    }
}