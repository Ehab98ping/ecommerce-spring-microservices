package com.ecommerce_microservices.inventory_service.dto;

import java.util.List;

public record OrderDeleveredEvent(String orderId, List<OrderEventItem> items) {
}
