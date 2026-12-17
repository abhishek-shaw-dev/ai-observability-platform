
package com.opspilot.inventory.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record ReserveStockRequest(

        @NotNull
        UUID orderId,

        @NotEmpty
        List<@NotNull @Valid ReservationItemRequest> items

) {

    public record ReservationItemRequest(
            @NotNull UUID productId,
            @NotNull @Min(1) Integer quantity
    ) {}
}
