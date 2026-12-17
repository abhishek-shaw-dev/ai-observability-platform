
package com.opspilot.order.dto.response;

import com.opspilot.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID customerId,
        List<OrderItemResponse> items,
        BigDecimal totalAmount,
        OrderStatus status,
        Long version,
        Instant createdAt,
        Instant updatedAt
) {
}
