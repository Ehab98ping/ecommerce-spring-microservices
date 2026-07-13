package com.ecommerce_microservices.product_service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Builder
@Setter
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Outbox {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Enumerated(EnumType.STRING)
    private OutboxTopic topic;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Builder.Default
    private boolean sent = false;

    @Builder.Default
    @Column(
            nullable = false,
            columnDefinition = "timestamp with time zone"
    )
    private LocalDateTime createdAt = LocalDateTime.now();

}
