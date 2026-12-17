
package com.opspilot.inventory.service;

import com.opspilot.inventory.config.PostgresTestConfiguration;
import com.opspilot.inventory.dto.request.CreateProductRequest;
import com.opspilot.inventory.dto.request.ReserveStockRequest;
import com.opspilot.inventory.dto.response.InventoryResponse;
import com.opspilot.inventory.dto.response.ProductResponse;
import com.opspilot.inventory.dto.response.ReservationResponse;
import com.opspilot.inventory.entity.ReservationStatus;
import com.opspilot.inventory.exception.InsufficientStockException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
@Transactional
class InventoryServiceIntegrationTest {

    @Autowired
    private InventoryService inventoryService;

    @Test
    void shouldCreateProductAndInitializeStock() {

        ProductResponse product = inventoryService.createProduct(
                new CreateProductRequest(
                        "SKU-001",
                        "Laptop",
                        "Development laptop",
                        new BigDecimal("75000.00"),
                        10
                )
        );

        InventoryResponse stock =
                inventoryService.getInventory(product.id());

        assertThat(product.name()).isEqualTo("Laptop");
        assertThat(stock.availableQuantity()).isEqualTo(10);
        assertThat(stock.reservedQuantity()).isZero();
    }

    @Test
    void shouldReserveStockAndReduceAvailableQuantity() {

        ProductResponse product = createProduct(10);

        ReservationResponse reservation =
                inventoryService.reserveStock(
                        new ReserveStockRequest(
                                UUID.randomUUID(),
                                List.of(
                                        new ReserveStockRequest.ReservationItemRequest(
                                                product.id(), 3
                                        )
                                )
                        )
                );

        InventoryResponse stock =
                inventoryService.getInventory(product.id());

        assertThat(reservation.status())
                .isEqualTo(ReservationStatus.RESERVED);

        assertThat(stock.availableQuantity()).isEqualTo(7);
        assertThat(stock.reservedQuantity()).isEqualTo(3);
    }

    @Test
    void shouldRejectReservationWhenStockIsInsufficient() {

        ProductResponse product = createProduct(2);

        ReserveStockRequest request = new ReserveStockRequest(
                UUID.randomUUID(),
                List.of(
                        new ReserveStockRequest.ReservationItemRequest(
                                product.id(), 5
                        )
                )
        );

        assertThatThrownBy(() -> inventoryService.reserveStock(request))
                .isInstanceOf(InsufficientStockException.class);

        InventoryResponse stock =
                inventoryService.getInventory(product.id());

        assertThat(stock.availableQuantity()).isEqualTo(2);
        assertThat(stock.reservedQuantity()).isZero();
    }

    @Test
    void shouldReleaseReservationAndRestoreStock() {

        ProductResponse product = createProduct(10);

        ReservationResponse reservation =
                inventoryService.reserveStock(
                        new ReserveStockRequest(
                                UUID.randomUUID(),
                                List.of(
                                        new ReserveStockRequest.ReservationItemRequest(
                                                product.id(), 4
                                        )
                                )
                        )
                );

        ReservationResponse released =
                inventoryService.releaseReservation(
                        reservation.reservationId()
                );

        InventoryResponse stock =
                inventoryService.getInventory(product.id());

        assertThat(released.status())
                .isEqualTo(ReservationStatus.RELEASED);

        assertThat(stock.availableQuantity()).isEqualTo(10);
        assertThat(stock.reservedQuantity()).isZero();
    }

    @Test
    void shouldNotReleaseReservationTwice() {

        ProductResponse product = createProduct(10);

        ReservationResponse reservation =
                inventoryService.reserveStock(
                        new ReserveStockRequest(
                                UUID.randomUUID(),
                                List.of(
                                        new ReserveStockRequest.ReservationItemRequest(
                                                product.id(), 2
                                        )
                                )
                        )
                );

        inventoryService.releaseReservation(reservation.reservationId());

        assertThatThrownBy(() ->
                inventoryService.releaseReservation(
                        reservation.reservationId()
                )
        ).isInstanceOf(IllegalStateException.class);
    }

    private ProductResponse createProduct(int initialStock) {
        return inventoryService.createProduct(
                new CreateProductRequest(
                        "SKU-" + UUID.randomUUID(),
                        "Test product",
                        "Integration test product",
                        new BigDecimal("100.00"),
                        initialStock
                )
        );
    }
}
