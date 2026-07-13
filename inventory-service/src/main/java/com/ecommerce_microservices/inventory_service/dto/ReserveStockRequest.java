package com.ecommerce_microservices.inventory_service.dto;

import jakarta.validation.constraints.Min;

public record ReserveStockRequest(
        @Min(1)
        int amount
) {
}
