
package com.opspilot.inventory.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name = "reservations")
public class ReservationEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @OneToMany(
            mappedBy = "reservation",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ReservationItemEntity> items = new ArrayList<>();

    protected ReservationEntity() {}

    public ReservationEntity(UUID orderId) {
        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.status = ReservationStatus.RESERVED;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void addItem(ReservationItemEntity item) {
        item.setReservation(this);
        items.add(item);
    }

    public void release() {
        if (status != ReservationStatus.RESERVED) {
            throw new IllegalStateException(
                    "Only active reservations can be released"
            );
        }

        status = ReservationStatus.RELEASED;
        updatedAt = Instant.now();
    }
}
