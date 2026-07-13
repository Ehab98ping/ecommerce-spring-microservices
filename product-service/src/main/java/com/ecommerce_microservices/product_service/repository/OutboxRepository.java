package com.ecommerce_microservices.product_service.repository;

import com.ecommerce_microservices.product_service.entity.Outbox;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<Outbox, String> {
    @Query(value = """
        SELECT *
        FROM outbox
        WHERE sent = false
        ORDER BY created_at ASC
        FOR UPDATE SKIP LOCKED
    """, nativeQuery = true
    )
    List<Outbox> getFirst5(Pageable pageable);
}