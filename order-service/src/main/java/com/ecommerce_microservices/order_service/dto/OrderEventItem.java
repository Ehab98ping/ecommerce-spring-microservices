package com.ecommerce_microservices.order_service.dto;

public record OrderEventItem(String productId, int quantity) {
}
