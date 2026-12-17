
package com.opspilot.inventory.repository;

import com.opspilot.inventory.entity.InventoryEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository
        extends JpaRepository<InventoryEntity, UUID> {

    Optional<InventoryEntity> findByProductId(UUID productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i FROM InventoryEntity i
        WHERE i.productId IN :productIds
        ORDER BY i.productId
    """)
    List<InventoryEntity> findAllByProductIdsForUpdate(
            @Param("productIds") Collection<UUID> productIds
    );
}
