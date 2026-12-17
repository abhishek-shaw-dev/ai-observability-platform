
package com.opspilot.inventory.dto.response;

import com.opspilot.inventory.entity.ReservationStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReservationResponse(
        UUID reservationId,
        UUID orderId,
        ReservationStatus status,
        List<Item> items,
        Instant createdAt
) {
    public record Item(UUID productId, int quantity) {}
}
