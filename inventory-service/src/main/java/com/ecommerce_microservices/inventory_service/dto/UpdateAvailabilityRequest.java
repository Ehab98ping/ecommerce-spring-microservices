package com.ecommerce_microservices.inventory_service.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateAvailabilityRequest(
        @NotNull
        int amount
) {
}
