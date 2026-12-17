
package com.opspilot.order.persistence.repository;

import com.opspilot.order.config.PostgresTestConfiguration;
import com.opspilot.order.entity.Order;
import com.opspilot.order.entity.OrderItem;
import com.opspilot.order.repository.OrderRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
@Transactional
class OrderPersistenceIntegrationTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndRetrieveOrderWithItems() {

        // Arrange
        UUID customerId = UUID.randomUUID();

        OrderItem firstItem = new OrderItem(
                UUID.randomUUID(),
                "Laptop",
                2,
                new BigDecimal("50000.00")
        );

        OrderItem secondItem = new OrderItem(
                UUID.randomUUID(),
                "Mouse",
                1,
                new BigDecimal("1500.00")
        );

        Order order = new Order(
                customerId,
                List.of(firstItem, secondItem)
        );

        // Act: Save order
        Order savedOrder = orderRepository.save(order);

        // Clear first-level persistence cache
        entityManager.flush();
        entityManager.clear();

        // Retrieve from database
        Order retrievedOrder = orderRepository
                .findById(savedOrder.getId())
                .orElseThrow();

        // Assert
        assertThat(retrievedOrder.getId())
                .isEqualTo(savedOrder.getId());

        assertThat(retrievedOrder.getCustomerId())
                .isEqualTo(customerId);

        assertThat(retrievedOrder.getStatus())
                .isEqualTo(savedOrder.getStatus());

        assertThat(retrievedOrder.getTotalAmount())
                .isEqualByComparingTo("101500.00");

        assertThat(retrievedOrder.getItems())
                .hasSize(2);

        assertThat(retrievedOrder.getItems())
                .extracting(OrderItem::getProductName)
                .containsExactly("Laptop", "Mouse");

        assertThat(retrievedOrder.getItems())
                .extracting(OrderItem::getSubtotal)
                .containsExactly(
                        new BigDecimal("100000.00"),
                        new BigDecimal("1500.00")
                );

        assertThat(retrievedOrder.getVersion())
                .isNotNull();
    }
}
