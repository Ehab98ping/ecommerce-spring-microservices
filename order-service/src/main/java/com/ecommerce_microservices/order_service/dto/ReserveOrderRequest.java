package com.ecommerce_microservices.order_service.dto;

import java.util.List;

public record ReserveOrderRequest(
        List<ReserveOrderRequestItem> items
) {
}
