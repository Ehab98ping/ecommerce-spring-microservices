package com.ecommerce_microservices.order_service.client;

import com.ecommerce_microservices.order_service.dto.ReserveOrderRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient("inventory-service")
public interface InventoryClient {
    @PostMapping("/api/v1/stocks/reserveOrder")
    public ResponseEntity<Void> reserveOrder(@RequestBody ReserveOrderRequest request);

    @PostMapping("/api/v1/stocks/reverseReserveOrder")
    public ResponseEntity<Void> reverseReserveOrder(@RequestBody ReserveOrderRequest request);
}
