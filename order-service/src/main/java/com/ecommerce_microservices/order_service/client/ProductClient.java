package com.ecommerce_microservices.order_service.client;

import com.ecommerce_microservices.order_service.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient("product-service")
public interface ProductClient {
    @GetMapping("/api/v1/products/{id}")
    public ResponseEntity<ProductDto> getById(@PathVariable String id);
}
