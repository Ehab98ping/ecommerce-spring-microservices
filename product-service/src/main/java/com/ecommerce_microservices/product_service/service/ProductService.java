package com.ecommerce_microservices.product_service.service;


import com.ecommerce_microservices.product_service.dto.ProductDto;
import com.ecommerce_microservices.product_service.dto.CreateProductDto;
import com.ecommerce_microservices.product_service.entity.Category;
import com.ecommerce_microservices.product_service.entity.OutboxTopic;
import com.ecommerce_microservices.product_service.entity.Product;
import com.ecommerce_microservices.product_service.exception.DuplicateResourceException;
import com.ecommerce_microservices.product_service.exception.ResourceNotFoundException;
import com.ecommerce_microservices.product_service.mapper.ProductMapper;
import com.ecommerce_microservices.product_service.repository.CategoryRepository;
import com.ecommerce_microservices.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OutboxService outboxService;


    @Transactional(readOnly = true)
    public Page<ProductDto> findAll(Pageable pageable) {
        return productRepository.findAllBy(pageable, ProductDto.class);
    }

    @Transactional(readOnly = true)
    public ProductDto findById(String id) {
        return productRepository.findProjectedById(id, ProductDto.class)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    @Transactional
    public ProductDto create(CreateProductDto dto) {
        if(productRepository.existsByNameIgnoreCase(dto.name())){
            throw new DuplicateResourceException("This product name is already exist: "+ dto.name());
        }
        Category category = categoryRepository.findProjectedById(dto.categoryId(), Category.class)
                .orElseThrow(()-> new ResourceNotFoundException("Category not found with id: " + dto.categoryId()));

        Product product = dto.toEntry(category);

        productRepository.save(product);
        ProductDto productDto = ProductMapper.toDto(product);
        outboxService.save(OutboxTopic.PRODUCT_CREATED, productDto);
        return ProductMapper.toDto(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductDto> getAllByCategory(String categoryId, Pageable pageable) {
        return productRepository.findByCategory_Id(categoryId, pageable, ProductDto.class);
    }

    @Transactional
    public ProductDto enableProduct(String id, boolean enabled) {
        Product product = productRepository.findProjectedById(id, Product.class)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        product.setActive(enabled);
        productRepository.save(product);
        return ProductMapper.toDto(product);
    }
}

