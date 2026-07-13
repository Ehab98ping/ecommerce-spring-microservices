package com.ecommerce_microservices.product_service.mapper;

import com.ecommerce_microservices.product_service.dto.CategoryDto;
import com.ecommerce_microservices.product_service.dto.ProductDto;
import com.ecommerce_microservices.product_service.entity.Product;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class ProductMapper {
    public static ProductDto toDto(Product entity) {
        if (entity == null) {
            return null;
        }

        return new ProductDto() {

            @Override
            public String getId() {
                return entity.getId();
            }

            @Override
            public String getName() {
                return entity.getName();
            }

            @Override
            public String getDescription() {
                return entity.getDescription();
            }

            @Override
            public BigDecimal getPrice() {
                return entity.getPrice();
            }

            @Override
            public boolean isActive() {
                return entity.isActive();
            }

            @Override
            public LocalDateTime getCreatedAt() {
                return entity.getCreatedAt();
            }

            @Override
            public CategoryDto getCategory() {
                return CategoryMapper.toDto(entity.getCategory());
            }
        };
    }
}
