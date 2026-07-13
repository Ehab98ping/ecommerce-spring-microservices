package com.ecommerce_microservices.product_service.dto;

import com.ecommerce_microservices.product_service.entity.Category;

public record CreateCategoryDto (String name, String description){
    public Category toEntry(){
        Category entry = Category.builder()
                .name(name.toLowerCase())
                .description(description)
                .build();
        return entry;
    }
}
