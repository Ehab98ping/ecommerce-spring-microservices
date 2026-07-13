package com.ecommerce_microservices.inventory_service.dto;

/**
 * Projection for {@link com.ecommerce_microservices.inventory_service.entity.Stock}
 */
public interface StockDto {
    String getId();

    String getProductId();

    int getQuantityAvailable();

    int getQuantityReserved();
}