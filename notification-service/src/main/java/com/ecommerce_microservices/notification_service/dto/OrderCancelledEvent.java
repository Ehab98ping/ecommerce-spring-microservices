package com.ecommerce_microservices.notification_service.dto;


public record OrderCancelledEvent(String orderId, String customerEmail) {
}
