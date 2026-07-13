package com.ecommerce_microservices.inventory_service.controller;

import com.ecommerce_microservices.inventory_service.dto.ReserveOrderRequest;
import com.ecommerce_microservices.inventory_service.dto.ReserveStockRequest;
import com.ecommerce_microservices.inventory_service.dto.StockDto;
import com.ecommerce_microservices.inventory_service.dto.UpdateAvailabilityRequest;
import com.ecommerce_microservices.inventory_service.service.StockService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/stocks")
@RequiredArgsConstructor
public class StockController {
    private final StockService stockService;

    @GetMapping
    public ResponseEntity<Page<StockDto>> getAll(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(stockService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(stockService.findById(id));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<StockDto> getByProductId(@PathVariable String productId) {
        return ResponseEntity.ok(stockService.getByProductId(productId));
    }

    @PostMapping("/{id}/updateAvailability")
    public ResponseEntity<Void> updateAvailability(@PathVariable String id,
                                           @RequestBody @Valid UpdateAvailabilityRequest request) {
        stockService.updateAvailability(id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{productId}/reserve")
    public ResponseEntity<Void> reserve(@PathVariable String productId,
                                        @RequestBody @Valid ReserveStockRequest request) {
        stockService.reserve(productId, request, false);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reserveOrder")
    public ResponseEntity<Void> reserveOrder(@RequestBody @Valid ReserveOrderRequest request) {
        stockService.reserveOrder(request, false);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reverseReserveOrder")
    public ResponseEntity<Void> reverseReserveOrder(@RequestBody @Valid ReserveOrderRequest request) {
        stockService.reserveOrder(request, true);
        return ResponseEntity.noContent().build();
    }
}
