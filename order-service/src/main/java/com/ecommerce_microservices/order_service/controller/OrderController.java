package com.ecommerce_microservices.order_service.controller;

import com.ecommerce_microservices.order_service.dto.CreateOrderDto;
import com.ecommerce_microservices.order_service.dto.OrderDto;
import com.ecommerce_microservices.order_service.entity.OrderStatus;
import com.ecommerce_microservices.order_service.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<Page<OrderDto>> getAll(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(orderService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(orderService.findById(id));
    }

    @GetMapping("/customer")
    public ResponseEntity<Page<OrderDto>> getByCustomer(
                    @RequestParam String customerEmail,
                    @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(orderService.getByCustomer(customerEmail, pageable));
    }

    @PostMapping
    public ResponseEntity<OrderDto> create(@Valid @RequestBody CreateOrderDto dto) {
        return ResponseEntity.ok(orderService.create(dto));
    }

    @PostMapping("/{id}/{status}")
    public ResponseEntity<Void> updateOrderStatus(@PathVariable String id,
                                                      @NotNull @PathVariable OrderStatus status) {
        orderService.updateOrderStatus(id, status);
        return ResponseEntity.noContent().build();

    }
}
