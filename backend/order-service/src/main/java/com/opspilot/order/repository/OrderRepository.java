
package com.opspilot.order.repository;

import com.opspilot.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(UUID orderId);

    Page<Order> findByCustomerId(
            UUID customerId,
            Pageable pageable
    );
}
