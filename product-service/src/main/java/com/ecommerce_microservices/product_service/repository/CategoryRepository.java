package com.ecommerce_microservices.product_service.repository;

import com.ecommerce_microservices.product_service.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, String> {

    <T> Optional<T> findProjectedById(String id, Class<T> type);

    boolean existsByNameIgnoreCase(String name);

    <T> Page<T> findAllBy(Pageable pageable, Class<T> type);
}