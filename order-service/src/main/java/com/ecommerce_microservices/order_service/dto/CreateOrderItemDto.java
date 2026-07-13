package com.ecommerce_microservices.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateOrderItemDto(

        @NotBlank
        String productId,

        @Min(1)
        int quantity

) {
}