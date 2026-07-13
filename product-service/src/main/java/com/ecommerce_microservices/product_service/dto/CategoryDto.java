package com.ecommerce_microservices.product_service.dto;

import java.time.LocalDateTime;

/**
 * Projection for {@link com.ecommerce_microservices.product_service.entity.Category}
 */
public interface CategoryDto {
    String getId();

    String getName();

    String getDescription();

    boolean isActive();

    LocalDateTime getCreatedAt();
}