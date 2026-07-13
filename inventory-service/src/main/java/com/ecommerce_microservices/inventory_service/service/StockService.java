package com.ecommerce_microservices.inventory_service.service;

import com.ecommerce_microservices.inventory_service.dto.*;
import com.ecommerce_microservices.inventory_service.entity.Stock;
import com.ecommerce_microservices.inventory_service.exception.BusinessLogicException;
import com.ecommerce_microservices.inventory_service.exception.ResourceNotFoundException;
import com.ecommerce_microservices.inventory_service.repository.StockRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public Page<StockDto> findAll(Pageable pageable) {
        return stockRepository.findAllBy(pageable, StockDto.class);
    }

    @Transactional(readOnly = true)
    public StockDto findById(String id) {
        return stockRepository.findProjectedById(id, StockDto.class)
                .orElseThrow(()-> new ResourceNotFoundException("Stock not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public StockDto getByProductId(String productId) {
        return stockRepository.findProjectedByProductId(productId, StockDto.class)
                .orElseThrow(()-> new ResourceNotFoundException("Stock not found with productId: " + productId));
    }

    @Transactional
    public void updateAvailability(String id, UpdateAvailabilityRequest request) {

        int updated = stockRepository.updateAvailability(id, request.amount());

        if (updated == 0) {
            throw new BusinessLogicException("Stock not found or resulting quantity would be negative");
        }
    }

    @Transactional
    public void reserve(String productId, ReserveStockRequest request, boolean reverse) {
        int reverseMultiplier = reverse ? -1 : 1;
        int updated = stockRepository.reserve(productId, request.amount() * reverseMultiplier);

        if (updated == 0) {
            throw new BusinessLogicException("Not enough stock");
        }
    }

    @Transactional
    public void reserveOrder(@Valid ReserveOrderRequest request, boolean reverse) {
        for (ReserveOrderRequestItem item :request.items()){
            reserve(item.productId(), new ReserveStockRequest(item.quantity()), reverse);
        }
    }
    //ToDo add unique key and inbox pattern
    @KafkaListener(topics = "PRODUCT_CREATED")
    public void handleProductCreated(String payload) throws JsonProcessingException {
        ProductCreatedEvent event =
                objectMapper.readValue(payload, ProductCreatedEvent.class);
        log.info("Product created: {}", event.id());
        Stock stock = Stock.builder()
                .productId(event.id())
                .quantityAvailable(0)
                .quantityReserved(0)
                .build();
        stockRepository.save(stock);
    }

    @Transactional
    @KafkaListener(topics = "ORDER_CANCELLED")
    public void handleOrderCancelled(String payload) throws JsonProcessingException {
        ReserveOrderRequest event =
                objectMapper.readValue(payload, ReserveOrderRequest.class);
        log.info("Order cancelled event received: {}", payload);
        reserveOrder(event, true);
    }

    @Transactional
    @KafkaListener(topics = "ORDER_DELEVERED")
    public void handleOrderDelevered(String payload) throws JsonProcessingException {
        OrderDeleveredEvent event =
                objectMapper.readValue(payload, OrderDeleveredEvent.class);
        log.info("Order delevered event received: {}", payload);
        for(OrderEventItem item : event.items()){
            stockRepository.updateReservation(item.productId(), item.quantity());
        }
    }


}
