package com.ecommerce_microservices.product_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Projection for {@link com.ecommerce_microservices.product_service.entity.Product}
 */
public interface ProductDto {
    String getId();

    String getName();

    String getDescription();

    BigDecimal getPrice();

    boolean isActive();

    LocalDateTime getCreatedAt();

    CategoryDto getCategory();
}