
package com.opspilot.inventory.controller;

import com.opspilot.inventory.dto.request.ReserveStockRequest;
import com.opspilot.inventory.dto.response.InventoryResponse;
import com.opspilot.inventory.dto.response.ReservationResponse;
import com.opspilot.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getInventory(
            @PathVariable UUID productId
    ) {
        return ResponseEntity.ok(
                inventoryService.getInventory(productId)
        );
    }

    @PostMapping("/reservations")
    public ResponseEntity<ReservationResponse> reserveStock(
            @Valid @RequestBody ReserveStockRequest request
    ) {
        return ResponseEntity.ok(
                inventoryService.reserveStock(request)
        );
    }

    @PostMapping("/reservations/{reservationId}/release")
    public ResponseEntity<ReservationResponse> releaseReservation(
            @PathVariable UUID reservationId
    ) {
        return ResponseEntity.ok(
                inventoryService.releaseReservation(reservationId)
        );
    }
}
