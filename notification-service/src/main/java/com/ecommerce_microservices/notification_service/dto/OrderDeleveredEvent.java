package com.ecommerce_microservices.notification_service.dto;

import java.math.BigDecimal;

public record OrderDeleveredEvent(String orderId, String customerEmail, BigDecimal totalAmount) {
}
