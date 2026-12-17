
package com.opspilot.order.service;

import com.opspilot.order.entity.Order;
import com.opspilot.order.entity.OrderItem;
import com.opspilot.order.exception.OrderNotFoundException;
import com.opspilot.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;

    @Transactional
    public Order createOrder(UUID customerId, List<OrderItem> items) {

        Order order = new Order(customerId, items);

        return orderRepository.save(order);
    }

    public Order getOrder(UUID orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Transactional
    public Order cancelOrder(UUID orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        // Domain model owns the lifecycle validation.
        order.cancel();

        return orderRepository.save(order);
    }

    public Page<Order> getCustomerOrders(
            UUID customerId,
            Pageable pageable
    ) {

        return orderRepository.findByCustomerId(customerId, pageable);
    }
}
