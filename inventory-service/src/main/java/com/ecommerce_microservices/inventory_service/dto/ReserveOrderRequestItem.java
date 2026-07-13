package com.ecommerce_microservices.inventory_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ReserveOrderRequestItem(
        @NotBlank
        String productId,
        @Min(1)
        int quantity
) {
}
