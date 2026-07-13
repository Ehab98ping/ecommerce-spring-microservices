package com.ecommerce_microservices.order_service.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductDto(@NotNull BigDecimal price) {
}
