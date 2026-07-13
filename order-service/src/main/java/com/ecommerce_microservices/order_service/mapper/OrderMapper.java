package com.ecommerce_microservices.order_service.mapper;

import com.ecommerce_microservices.order_service.dto.OrderDto;
import com.ecommerce_microservices.order_service.entity.Order;
import com.ecommerce_microservices.order_service.entity.OrderItem;
import com.ecommerce_microservices.order_service.entity.OrderStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class OrderMapper {
    public static OrderDto toDto(Order entity) {
        if (entity == null) {
            return null;
        }
        return new OrderDto() {

            @Override
            public String getId() {
                return entity.getId();
            }

            @Override
            public OrderStatus getOrderStatus() {
                return entity.getOrderStatus();
            }

            @Override
            public String getCustomerEmail() {
                return entity.getCustomerEmail();
            }

            @Override
            public BigDecimal getTotalAmount() {
                return entity.getTotalAmount();
            }

            @Override
            public LocalDateTime getCreatedAt() {
                return entity.getCreatedAt();
            }

            @Override
            public List<OrderItemDto> getOrderItems() {
                return entity.getOrderItems().stream().map(OrderItemMapper::toDto).toList();
            }
        };
    }
    @Component
    public static class OrderItemMapper{
        public static OrderDto.OrderItemDto toDto(OrderItem entity){
            if (entity == null) {
                return null;
            }
            return new OrderDto.OrderItemDto() {
                @Override
                public String getId() {
                    return entity.getId();
                }

                @Override
                public String getProductId() {
                    return entity.getProductId();
                }

                @Override
                public int getQuantity() {
                    return entity.getQuantity();
                }

                @Override
                public BigDecimal getUnitPrice() {
                    return entity.getUnitPrice();
                }
            };
        }
    }
}
