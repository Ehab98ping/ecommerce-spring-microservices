package com.ecommerce_microservices.product_service.mapper;

import com.ecommerce_microservices.product_service.dto.CategoryDto;
import com.ecommerce_microservices.product_service.entity.Category;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CategoryMapper {

    public static CategoryDto toDto(Category entity) {
        if (entity == null) {
            return null;
        }

        return new CategoryDto() {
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
            public boolean isActive() {
                return entity.isActive();
            }

            @Override
            public LocalDateTime getCreatedAt() {
                return entity.getCreatedAt();
            }
        };
    }
}
