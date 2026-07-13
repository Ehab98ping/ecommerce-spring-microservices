package com.ecommerce_microservices.product_service.dto;

import com.ecommerce_microservices.product_service.entity.Category;
import com.ecommerce_microservices.product_service.entity.Product;

import java.math.BigDecimal;

public record CreateProductDto(String name, String description, BigDecimal price, String categoryId) {
    public Product toEntry(Category category){
        Product entry = Product.builder()
                .name(name.toLowerCase())
                .description(description)
                .price(price)
                .category(category)
                .build();
        return entry;
    }
}
