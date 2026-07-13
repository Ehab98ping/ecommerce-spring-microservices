package com.ecommerce_microservices.order_service.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderDeleveredEvent(String orderId, String customerEmail, BigDecimal totalAmount, List<OrderEventItem> items) {
}
