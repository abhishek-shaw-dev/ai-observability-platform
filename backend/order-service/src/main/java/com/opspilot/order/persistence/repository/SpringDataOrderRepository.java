
package com.opspilot.order.persistence.repository;

import com.opspilot.order.persistence.entity.OrderJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataOrderRepository
        extends JpaRepository<OrderJpaEntity, UUID> {

    @Query("""
            SELECT DISTINCT o
            FROM OrderJpaEntity o
            LEFT JOIN FETCH o.items
            WHERE o.id = :orderId
            """)
    Optional<OrderJpaEntity> findByIdWithItems(
            @Param("orderId") UUID orderId);

    @Query(
            value = """
                    SELECT o
                    FROM OrderJpaEntity o
                    WHERE o.customerId = :customerId
                    """,
            countQuery = """
                    SELECT COUNT(o)
                    FROM OrderJpaEntity o
                    WHERE o.customerId = :customerId
                    """
    )
    Page<OrderJpaEntity> findByCustomerId(
            @Param("customerId") UUID customerId,
            Pageable pageable);
}
