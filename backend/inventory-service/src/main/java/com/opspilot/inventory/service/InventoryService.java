
package com.opspilot.inventory.service;

import com.opspilot.inventory.dto.request.CreateProductRequest;
import com.opspilot.inventory.dto.request.ReserveStockRequest;
import com.opspilot.inventory.dto.response.*;
import com.opspilot.inventory.entity.*;
import com.opspilot.inventory.exception.*;
import com.opspilot.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {

        if (productRepository.existsBySku(request.sku())) {
            throw new IllegalArgumentException(
                    "Product SKU already exists: " + request.sku()
            );
        }

        ProductEntity product = new ProductEntity(
                request.sku(),
                request.name(),
                request.description(),
                request.price()
        );

        ProductEntity saved = productRepository.save(product);

        inventoryRepository.save(
                new InventoryEntity(saved.getId(), request.initialStock())
        );

        return toProductResponse(saved);
    }

    public ProductResponse getProduct(UUID productId) {

        return productRepository.findById(productId)
                .map(this::toProductResponse)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    public Page<ProductResponse> getProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(this::toProductResponse);
    }

    public InventoryResponse getInventory(UUID productId) {

        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }

        InventoryEntity inventory = inventoryRepository
                .findByProductId(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        return toInventoryResponse(inventory);
    }

    @Transactional
    public ReservationResponse reserveStock(ReserveStockRequest request) {

        // A repeated order must not create a second reservation.
        if (reservationRepository.findByOrderId(request.orderId()).isPresent()) {
            throw new IllegalStateException(
                    "A reservation already exists for this order"
            );
        }

        // Consolidate duplicate product IDs before reserving.
        Map<UUID, Integer> quantities = request.items().stream()
                .collect(Collectors.toMap(
                        ReserveStockRequest.ReservationItemRequest::productId,
                        ReserveStockRequest.ReservationItemRequest::quantity,
                        Integer::sum
                ));

        List<UUID> productIds = quantities.keySet()
                .stream()
                .sorted()
                .toList();

        List<InventoryEntity> stocks =
                inventoryRepository.findAllByProductIdsForUpdate(productIds);

        Map<UUID, InventoryEntity> stockByProduct =
                stocks.stream().collect(Collectors.toMap(
                        InventoryEntity::getProductId,
                        Function.identity()
                ));

        // Validate all stock before changing any stock.
        for (UUID productId : productIds) {

            InventoryEntity stock = stockByProduct.get(productId);

            if (stock == null) {
                throw new ProductNotFoundException(productId);
            }

            if (stock.getAvailableQuantity() < quantities.get(productId)) {
                throw new InsufficientStockException(productId);
            }
        }

        for (UUID productId : productIds) {
            stockByProduct.get(productId).reserve(quantities.get(productId));
        }

        ReservationEntity reservation =
                new ReservationEntity(request.orderId());

        for (UUID productId : productIds) {
            reservation.addItem(
                    new ReservationItemEntity(
                            productId,
                            quantities.get(productId)
                    )
            );
        }

        ReservationEntity saved =
                reservationRepository.saveAndFlush(reservation);

        return toReservationResponse(saved);
    }

    @Transactional
    public ReservationResponse releaseReservation(UUID reservationId) {

        ReservationEntity reservation = reservationRepository
                .findById(reservationId)
                .orElseThrow(
                        () -> new ReservationNotFoundException(reservationId)
                );

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new IllegalStateException(
                    "Reservation has already been released"
            );
        }

        List<UUID> productIds = reservation.getItems()
                .stream()
                .map(ReservationItemEntity::getProductId)
                .sorted()
                .toList();

        List<InventoryEntity> stocks =
                inventoryRepository.findAllByProductIdsForUpdate(productIds);

        Map<UUID, InventoryEntity> stockByProduct = stocks.stream()
                .collect(Collectors.toMap(
                        InventoryEntity::getProductId,
                        Function.identity()
                ));

        // Validate the complete release before changing stock.
        for (ReservationItemEntity item : reservation.getItems()) {
            if (!stockByProduct.containsKey(item.getProductId())) {
                throw new IllegalStateException(
                        "Inventory missing for product: " + item.getProductId()
                );
            }
        }

        for (ReservationItemEntity item : reservation.getItems()) {
            stockByProduct.get(item.getProductId())
                    .release(item.getQuantity());
        }

        reservation.release();

        return toReservationResponse(reservation);
    }

    private ProductResponse toProductResponse(ProductEntity product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.isActive()
        );
    }

    private InventoryResponse toInventoryResponse(InventoryEntity inventory) {
        return new InventoryResponse(
                inventory.getProductId(),
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity(),
                inventory.getVersion(),
                inventory.getUpdatedAt()
        );
    }

    private ReservationResponse toReservationResponse(
            ReservationEntity reservation
    ) {
        List<ReservationResponse.Item> items =
                reservation.getItems().stream()
                        .map(item -> new ReservationResponse.Item(
                                item.getProductId(),
                                item.getQuantity()
                        ))
                        .toList();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getStatus(),
                items,
                reservation.getCreatedAt()
        );
    }
}
