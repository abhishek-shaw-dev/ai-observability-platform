
package com.opspilot.inventory.repository;

import com.opspilot.inventory.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductRepository
        extends JpaRepository<ProductEntity, UUID> {

    boolean existsBySku(String sku);
}
