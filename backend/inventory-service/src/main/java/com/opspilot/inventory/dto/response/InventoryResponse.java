
package com.opspilot.inventory.dto.response;

import java.time.Instant;
import java.util.UUID;

public record InventoryResponse(
        UUID productId,
        int availableQuantity,
        int reservedQuantity,
        Long version,
        Instant updatedAt
) {}
