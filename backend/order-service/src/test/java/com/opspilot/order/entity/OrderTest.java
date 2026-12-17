
package com.opspilot.order.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private OrderItem createItem(String price, int quantity) {
        return new OrderItem(
                UUID.randomUUID(),
                "Product",
                quantity,
                new BigDecimal(price)
        );
    }

    @Test
    void shouldCreateOrderAndCalculateTotal() {

        Order order = new Order(
                UUID.randomUUID(),
                List.of(
                        createItem("100.00", 2),
                        createItem("50.00", 3)
                )
        );

        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertEquals(
                new BigDecimal("350.00"),
                order.getTotalAmount()
        );
        assertEquals(2, order.getItems().size());
    }

    @Test
    void shouldRejectOrderWithoutItems() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(UUID.randomUUID(), List.of())
        );
    }

    @Test
    void shouldAllowValidStatusTransitions() {

        Order order = new Order(
                UUID.randomUUID(),
                List.of(createItem("100.00", 1))
        );

        order.transitionTo(OrderStatus.CONFIRMED);
        order.transitionTo(OrderStatus.PROCESSING);
        order.transitionTo(OrderStatus.COMPLETED);

        assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void shouldRejectInvalidStatusTransition() {

        Order order = new Order(
                UUID.randomUUID(),
                List.of(createItem("100.00", 1))
        );

        assertThrows(
                IllegalStateException.class,
                () -> order.transitionTo(OrderStatus.COMPLETED)
        );

        assertEquals(OrderStatus.CREATED, order.getStatus());
    }

    @Test
    void shouldAllowCancellationFromCreatedStatus() {

        Order order = new Order(
                UUID.randomUUID(),
                List.of(createItem("100.00", 1))
        );

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void shouldRejectCancellationAfterCompletion() {

        Order order = new Order(
                UUID.randomUUID(),
                List.of(createItem("100.00", 1))
        );

        order.transitionTo(OrderStatus.CONFIRMED);
        order.transitionTo(OrderStatus.PROCESSING);
        order.transitionTo(OrderStatus.COMPLETED);

        assertThrows(
                IllegalStateException.class,
                order::cancel
        );
    }

    @Test
    void shouldPreventExternalModificationOfItems() {

        Order order = new Order(
                UUID.randomUUID(),
                List.of(createItem("100.00", 1))
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> order.getItems().clear()
        );
    }

    @Test
    void shouldReconstituteExistingOrder() {

        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Instant createdAt = Instant.now().minusSeconds(3600);
        Instant updatedAt = Instant.now();
        OrderItem item = createItem("100.00", 2);

        Order order = Order.reconstitute(
                orderId,
                customerId,
                List.of(item),
                OrderStatus.CONFIRMED,
                createdAt,
                updatedAt,
                3L
        );

        assertEquals(orderId, order.getId());
        assertEquals(customerId, order.getCustomerId());
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertEquals(createdAt, order.getCreatedAt());
        assertEquals(updatedAt, order.getUpdatedAt());
        assertEquals(3L, order.getVersion());
        assertEquals(new BigDecimal("200.00"), order.getTotalAmount());
    }
}
