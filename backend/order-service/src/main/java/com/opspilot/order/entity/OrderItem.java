
package com.opspilot.order.entity;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Getter
public class OrderItem {

    private final UUID id;
    private final UUID productId;
    private final String productName;
    private final Integer quantity;
    private final BigDecimal unitPrice;

    public OrderItem(
            UUID productId,
            String productName,
            Integer quantity,
            BigDecimal unitPrice) {

        this(
                UUID.randomUUID(),
                productId,
                productName,
                quantity,
                unitPrice
        );
    }

    private OrderItem(
            UUID id,
            UUID productId,
            String productName,
            Integer quantity,
            BigDecimal unitPrice) {

        this.id = Objects.requireNonNull(id);
        this.productId = Objects.requireNonNull(productId);
        this.productName = Objects.requireNonNull(productName);
        this.quantity = Objects.requireNonNull(quantity);
        this.unitPrice = Objects.requireNonNull(unitPrice);

        validate();
    }

    public static OrderItem reconstitute(
            UUID id,
            UUID productId,
            String productName,
            Integer quantity,
            BigDecimal unitPrice) {

        return new OrderItem(
                id,
                productId,
                productName,
                quantity,
                unitPrice
        );
    }

    private void validate() {

        if (productName.isBlank()) {
            throw new IllegalArgumentException(
                    "Product name cannot be blank");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Unit price cannot be negative");
        }
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
