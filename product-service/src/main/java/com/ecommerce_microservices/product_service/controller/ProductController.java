package com.ecommerce_microservices.product_service.controller;

import com.ecommerce_microservices.product_service.dto.ProductDto;
import com.ecommerce_microservices.product_service.dto.CreateProductDto;
import com.ecommerce_microservices.product_service.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<Page<ProductDto>> getAll(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(productService.findAll(pageable));
    }

    @GetMapping("/by-category")
    public ResponseEntity<Page<ProductDto>> getAllByCategory(
            @RequestParam String categoryId,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(productService.getAllByCategory(categoryId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ProductDto> create(@RequestBody CreateProductDto dto) {
        return ResponseEntity.ok(productService.create(dto));
    }

    @PostMapping("/{id}")
    public ResponseEntity<ProductDto> enableProduct(@PathVariable String id,
                                                      @RequestParam boolean enabled) {
        return ResponseEntity.ok(productService.enableProduct(id, enabled));
    }
}