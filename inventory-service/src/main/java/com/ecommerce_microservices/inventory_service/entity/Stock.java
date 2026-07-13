package com.ecommerce_microservices.inventory_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.*;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true)
    private String productId;

    @Min(0)
    @Column(nullable = false)
    private int quantityAvailable;

    @Min(0)
    @Column(nullable = false)
    private int quantityReserved;

}
