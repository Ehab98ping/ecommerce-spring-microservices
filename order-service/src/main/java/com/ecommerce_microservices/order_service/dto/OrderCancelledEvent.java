package com.ecommerce_microservices.order_service.dto;

import java.util.List;

public record OrderCancelledEvent(String orderId, String customerEmail, List<OrderEventItem> items) {
}
