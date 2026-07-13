package com.ecommerce_microservices.order_service.repository;

import com.ecommerce_microservices.order_service.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, String> {

    @EntityGraph(attributePaths = "orderItems")
    <T> Optional<T> findProjectedById(String id, Class<T> type);

    @EntityGraph(attributePaths = "orderItems")
    <T> Page<T> findAllProjectedByCustomerEmailIgnoreCase(String customerEmail, Pageable pageable, Class<T> type);

    @EntityGraph(attributePaths = "orderItems")
    <T> Page<T> findAllBy(Pageable pageable, Class<T> type);
}
