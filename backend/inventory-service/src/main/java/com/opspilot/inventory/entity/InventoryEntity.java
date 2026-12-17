
package com.opspilot.inventory.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(name = "inventory")
public class InventoryEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID productId;

    @Column(nullable = false)
    private int availableQuantity;

    @Column(nullable = false)
    private int reservedQuantity;

    @Version
    private Long version;

    @Column(nullable = false)
    private Instant updatedAt;

    protected InventoryEntity() {}

    public InventoryEntity(UUID productId, int initialStock) {
        this.id = UUID.randomUUID();
        this.productId = productId;
        this.availableQuantity = initialStock;
        this.reservedQuantity = 0;
        this.updatedAt = Instant.now();
    }

    public void reserve(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        if (availableQuantity < quantity) {
            throw new IllegalStateException("Insufficient stock");
        }

        availableQuantity -= quantity;
        reservedQuantity += quantity;
        updatedAt = Instant.now();
    }

    public void release(int quantity) {
        if (quantity <= 0 || reservedQuantity < quantity) {
            throw new IllegalStateException("Invalid stock release");
        }

        reservedQuantity -= quantity;
        availableQuantity += quantity;
        updatedAt = Instant.now();
    }
}
