package com.ecommerce_microservices.product_service.repository;

import com.ecommerce_microservices.product_service.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, String> {

    <T> Optional<T> findProjectedById(String id, Class<T> type);

    boolean existsByNameIgnoreCase(String name);

    <T> Page<T> findAllBy(Pageable pageable, Class<T> type);

    <T> Page<T> findByCategory_Id(String categoryId, Pageable pageable,  Class<T> type);
}