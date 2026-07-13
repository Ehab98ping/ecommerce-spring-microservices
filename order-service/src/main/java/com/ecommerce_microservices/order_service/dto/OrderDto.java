package com.ecommerce_microservices.order_service.dto;

import com.ecommerce_microservices.order_service.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Projection for {@link com.ecommerce_microservices.order_service.entity.Order}
 */
public interface OrderDto {
    String getId();

    OrderStatus getOrderStatus();

    String getCustomerEmail();

    BigDecimal getTotalAmount();

    LocalDateTime getCreatedAt();

    List<OrderItemDto> getOrderItems();

    /**
     * Projection for {@link com.ecommerce_microservices.order_service.entity.OrderItem}
     */
    interface OrderItemDto {
        String getId();

        String getProductId();

        int getQuantity();

        BigDecimal getUnitPrice();
    }
}