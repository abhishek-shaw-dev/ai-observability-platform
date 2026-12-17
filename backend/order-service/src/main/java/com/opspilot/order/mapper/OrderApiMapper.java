
package com.opspilot.order.mapper;

import com.opspilot.order.dto.request.CreateOrderRequest;
import com.opspilot.order.dto.response.OrderItemResponse;
import com.opspilot.order.dto.response.OrderResponse;
import com.opspilot.order.entity.Order;
import com.opspilot.order.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderApiMapper {

    public List<OrderItem> toDomainItems(CreateOrderRequest request) {

        return request.items()
                .stream()
                .map(item -> new OrderItem(
                        item.productId(),
                        item.productName(),
                        item.quantity(),
                        item.unitPrice()
                ))
                .toList();
    }

    public OrderResponse toResponse(Order order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                items,
                order.getTotalAmount(),
                order.getStatus(),
                order.getVersion(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
