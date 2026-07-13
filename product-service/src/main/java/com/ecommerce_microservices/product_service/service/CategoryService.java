package com.ecommerce_microservices.product_service.service;

import com.ecommerce_microservices.product_service.dto.CategoryDto;
import com.ecommerce_microservices.product_service.dto.CreateCategoryDto;
import com.ecommerce_microservices.product_service.entity.Category;
import com.ecommerce_microservices.product_service.exception.DuplicateResourceException;
import com.ecommerce_microservices.product_service.exception.ResourceNotFoundException;
import com.ecommerce_microservices.product_service.mapper.CategoryMapper;
import com.ecommerce_microservices.product_service.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public Page<CategoryDto> findAll(Pageable pageable) {
        return categoryRepository.findAllBy(pageable, CategoryDto.class);
    }

    @Transactional(readOnly = true)
    public CategoryDto findById(String id) {
        return categoryRepository.findProjectedById(id, CategoryDto.class)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    @Transactional
    public CategoryDto create(CreateCategoryDto dto) {
        if(categoryRepository.existsByNameIgnoreCase(dto.name())){
            throw new DuplicateResourceException("This category name is already exist: "+ dto.name());
        }

        Category category = dto.toEntry();

        categoryRepository.save(category);
        return CategoryMapper.toDto(category);
    }

    @Transactional
    public CategoryDto enableCategory(String id, boolean enabled) {
        Category category = categoryRepository.findProjectedById(id, Category.class)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        category.setActive(enabled);
        categoryRepository.save(category);
        return CategoryMapper.toDto(category);
    }
}