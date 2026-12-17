
package com.opspilot.order.service;

import com.opspilot.order.entity.Order;
import com.opspilot.order.entity.OrderItem;
import com.opspilot.order.entity.OrderStatus;
import com.opspilot.order.exception.OrderNotFoundException;
import com.opspilot.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void shouldCreateOrder() {

        UUID customerId = UUID.randomUUID();

        List<OrderItem> items = List.of(
                new OrderItem(
                        UUID.randomUUID(),
                        "Laptop",
                        2,
                        new BigDecimal("50000.00")
                ),
                new OrderItem(
                        UUID.randomUUID(),
                        "Mouse",
                        1,
                        new BigDecimal("1500.00")
                )
        );

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.createOrder(customerId, items);

        assertThat(result.getCustomerId()).isEqualTo(customerId);
        assertThat(result.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(result.getItems()).hasSize(2);
        assertThat(result.getTotalAmount())
                .isEqualByComparingTo("101500.00");

        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void shouldRetrieveOrder() {

        UUID customerId = UUID.randomUUID();

        Order order = new Order(
                customerId,
                List.of(new OrderItem(
                        UUID.randomUUID(),
                        "Laptop",
                        1,
                        new BigDecimal("50000.00")
                ))
        );

        when(orderRepository.findById(order.getId()))
                .thenReturn(Optional.of(order));

        Order result = orderService.getOrder(order.getId());

        assertThat(result.getId()).isEqualTo(order.getId());

        verify(orderRepository).findById(order.getId());
    }

    @Test
    void shouldThrowExceptionWhenOrderDoesNotExist() {

        UUID orderId = UUID.randomUUID();

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder(orderId))
                .isInstanceOf(OrderNotFoundException.class);

        verify(orderRepository).findById(orderId);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldCancelOrder() {

        Order order = new Order(
                UUID.randomUUID(),
                List.of(new OrderItem(
                        UUID.randomUUID(),
                        "Laptop",
                        1,
                        new BigDecimal("50000.00")
                ))
        );

        when(orderRepository.findById(order.getId()))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.cancelOrder(order.getId());

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);

        verify(orderRepository).findById(order.getId());
        verify(orderRepository).save(order);
    }

    @Test
    void shouldNotCancelMissingOrder() {

        UUID orderId = UUID.randomUUID();

        when(orderRepository.findById(orderId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                .isInstanceOf(OrderNotFoundException.class);

        verify(orderRepository, never()).save(any());
    }
}
