package com.ecommerce_microservices.notification_service.service;

import com.ecommerce_microservices.notification_service.dto.OrderDeleveredEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumerService {
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @Transactional
    @KafkaListener(topics = "ORDER_DELEVERED")
    public void handleOrderDelevered(String payload) throws JsonProcessingException {
        OrderDeleveredEvent event =
                objectMapper.readValue(payload, OrderDeleveredEvent.class);
        log.info("Order delevered event received: {}", payload);
        notificationService.sendEmail(event.customerEmail(), "Order delivery",
                String.format("Order %s delevered with total price %s",
                        event.orderId(),
                        event.totalAmount().setScale(2, RoundingMode.HALF_UP)));
    }
}
