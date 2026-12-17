
package com.opspilot.order.entity;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Getter
public class Order {

    private final UUID id;
    private final UUID customerId;
    private final List<OrderItem> items;

    private OrderStatus status;
    private final BigDecimal totalAmount;
    private final Instant createdAt;
    private Instant updatedAt;
    private final Long version;

    public Order(UUID customerId, List<OrderItem> items) {
        this(
                UUID.randomUUID(),
                customerId,
                items,
                OrderStatus.CREATED,
                Instant.now(),
                Instant.now(),
                null
        );
    }

    private Order(
            UUID id,
            UUID customerId,
            List<OrderItem> items,
            OrderStatus status,
            Instant createdAt,
            Instant updatedAt,
            Long version) {

        this.id = Objects.requireNonNull(id);
        this.customerId = Objects.requireNonNull(customerId);
        this.items = new ArrayList<>(Objects.requireNonNull(items));

        if (this.items.isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain at least one item");
        }

        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
        this.version = version;

        this.totalAmount = calculateTotalAmount();
    }

    public static Order reconstitute(
            UUID id,
            UUID customerId,
            List<OrderItem> items,
            OrderStatus status,
            Instant createdAt,
            Instant updatedAt,
            Long version) {

        return new Order(
                id,
                customerId,
                items,
                status,
                createdAt,
                updatedAt,
                version
        );
    }

    private BigDecimal calculateTotalAmount() {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void transitionTo(OrderStatus targetStatus) {

        Objects.requireNonNull(targetStatus);

        if (!status.canTransitionTo(targetStatus)) {
            throw new IllegalStateException(
                    "Invalid order status transition: "
                            + status + " -> " + targetStatus);
        }

        this.status = targetStatus;
        this.updatedAt = Instant.now();
    }

    public void cancel() {
        transitionTo(OrderStatus.CANCELLED);
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
