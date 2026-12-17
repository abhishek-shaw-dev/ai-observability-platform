
package com.opspilot.order.controller;

import com.opspilot.order.dto.request.CreateOrderRequest;
import com.opspilot.order.dto.response.OrderResponse;
import com.opspilot.order.dto.response.PagedResponse;
import com.opspilot.order.entity.Order;
import com.opspilot.order.mapper.OrderApiMapper;
import com.opspilot.order.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final OrderService orderService;
    private final OrderApiMapper mapper;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request
    ) {

        Order order = orderService.createOrder(
                request.customerId(),
                mapper.toDomainItems(request)
        );

        return ResponseEntity
                .created(URI.create("/api/v1/orders/" + order.getId()))
                .body(mapper.toResponse(order));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable @NotNull UUID orderId
    ) {

        Order order = orderService.getOrder(orderId);

        return ResponseEntity.ok(mapper.toResponse(order));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<OrderResponse>> getCustomerOrders(
            @RequestParam @NotNull UUID customerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<OrderResponse> result = orderService
                .getCustomerOrders(customerId, pageable)
                .map(mapper::toResponse);

        PagedResponse<OrderResponse> response = new PagedResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable @NotNull UUID orderId
    ) {

        Order order = orderService.cancelOrder(orderId);

        return ResponseEntity.ok(mapper.toResponse(order));
    }
}
