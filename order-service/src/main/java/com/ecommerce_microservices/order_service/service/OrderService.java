package com.ecommerce_microservices.order_service.service;

import com.ecommerce_microservices.order_service.client.InventoryClient;
import com.ecommerce_microservices.order_service.client.ProductClient;
import com.ecommerce_microservices.order_service.dto.*;
import com.ecommerce_microservices.order_service.entity.Order;
import com.ecommerce_microservices.order_service.entity.OrderItem;
import com.ecommerce_microservices.order_service.entity.OrderStatus;
import com.ecommerce_microservices.order_service.entity.OutboxTopic;
import com.ecommerce_microservices.order_service.exception.BusinessLogicException;
import com.ecommerce_microservices.order_service.exception.ResourceNotFoundException;
import com.ecommerce_microservices.order_service.mapper.OrderMapper;
import com.ecommerce_microservices.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;
    private final OutboxService outboxService;

    @Transactional(readOnly = true)
    public Page<OrderDto> findAll(Pageable pageable) {
        return orderRepository.findAllBy(pageable, OrderDto.class);
    }

    @Transactional(readOnly = true)
    public OrderDto findById(String id) {
        return orderRepository.findProjectedById(id, OrderDto.class)
                .orElseThrow(()-> new ResourceNotFoundException("Order not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<OrderDto> getByCustomer(String customerEmail, Pageable pageable) {
        return orderRepository.findAllProjectedByCustomerEmailIgnoreCase(customerEmail, pageable, OrderDto.class);
    }

    @Transactional
    public OrderDto create(CreateOrderDto dto) {
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        List<ReserveOrderRequestItem> reserveItems = new ArrayList<>();

        for (CreateOrderItemDto item : dto.items()) {
            ProductDto productDto = productClient.getById(item.productId()).getBody();

            if (productDto == null) {
                throw new ResourceNotFoundException("Product not found: " + item.productId());
            }
            orderItems.add(OrderItem.builder()
                    .productId(item.productId())
                    .unitPrice(productDto.price())
                    .quantity(item.quantity())
                    .build());

            reserveItems.add(new ReserveOrderRequestItem(item.productId(), item.quantity()));

            totalPrice = totalPrice.add(
                    productDto.price().multiply(BigDecimal.valueOf(item.quantity())));
        }
        Order order = Order.builder()
                .customerEmail(dto.customerEmail())
                .totalAmount(totalPrice)
                .build();
        orderItems.forEach(order::addItem);
        ReserveOrderRequest reserveOrderRequest = new ReserveOrderRequest(reserveItems);
        try {
            inventoryClient.reserveOrder(reserveOrderRequest);
            orderRepository.save(order);
        } catch (Exception e) {
            inventoryClient.reverseReserveOrder(reserveOrderRequest);
            throw e;
        }
        return OrderMapper.toDto(order);
    }

    @Transactional
    public void updateOrderStatus(String id, OrderStatus status) {
        Order order = orderRepository.findProjectedById(id, Order.class)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        if (order.getOrderStatus() == OrderStatus.ACTIVE){
            switch (status) {
                case ACTIVE -> {
                    throw new BusinessLogicException("Order already active");
                }
                case DELIVERED -> {
                    order.setOrderStatus(status);
                    orderRepository.save(order);
                    List<OrderEventItem> eventItems = order.getOrderItems().stream()
                            .map(item -> new OrderEventItem(item.getProductId(), item.getQuantity()))
                            .toList();
                    OrderDeleveredEvent event = new OrderDeleveredEvent(order.getId(), order.getCustomerEmail(),order.getTotalAmount(), eventItems);
                    outboxService.save(OutboxTopic.ORDER_DELEVERED, event);
                }
                case CANCELLED -> {
                    cancelOrder(order);
                }
            }
        } else {
            throw new BusinessLogicException("Can't update order with status: " + order.getOrderStatus());
        }
    }
    private void cancelOrder(Order order){
        OrderCancelledEvent event = new OrderCancelledEvent(
                order.getId(),
                order.getCustomerEmail(),
                order.getOrderItems()
                        .stream()
                        .map(item -> new OrderEventItem(
                                item.getProductId(),
                                item.getQuantity()
                        ))
                        .toList()
        );
        outboxService.save(OutboxTopic.ORDER_CANCELLED, event);
        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }
}
