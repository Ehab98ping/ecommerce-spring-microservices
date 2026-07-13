package com.ecommerce_microservices.inventory_service.repository;

import com.ecommerce_microservices.inventory_service.entity.Stock;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, String> {

    <T> Optional<T> findProjectedById(String id, Class<T> type);

    <T> Optional<T> findProjectedByProductId(String productId, Class<T> type);

    <T> Page<T> findAllBy(Pageable pageable, Class<T> type);

    @Modifying
    @Query("""
        update Stock s
        set s.quantityAvailable = s.quantityAvailable - :quantity,
            s.quantityReserved = s.quantityReserved + :quantity
        where s.productId = :productId
        and s.quantityAvailable >= :quantity
        """)
    int reserve(@Param("productId") String productId, @Param("quantity") int quantity);


    @Modifying
    @Query("""
        update Stock s
        set s.quantityAvailable = s.quantityAvailable + :quantity
        where s.id = :id
          and s.quantityAvailable + :quantity >= 0""")
    int updateAvailability(@Param("id") String id, @Param("quantity") int quantity);

    @Modifying
    @Query("""
        update Stock s
        set s.quantityReserved = s.quantityReserved - :quantity
        where s.productId = :productId""")
    int updateReservation(@Param("productId") String productId, @Param("quantity") int quantity);
}