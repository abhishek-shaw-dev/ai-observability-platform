
package com.opspilot.order.persistence.mapper;

import com.opspilot.order.entity.Order;
import com.opspilot.order.entity.OrderItem;
import com.opspilot.order.entity.OrderStatus;
import com.opspilot.order.persistence.entity.OrderItemJpaEntity;
import com.opspilot.order.persistence.entity.OrderJpaEntity;
import com.opspilot.order.persistence.entity.OrderStatusJpa;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderPersistenceMapper {

    public OrderJpaEntity toEntity(Order order) {

        OrderJpaEntity entity = new OrderJpaEntity(
                order.getId(),
                order.getCustomerId(),
                OrderStatusJpa.valueOf(order.getStatus().name()),
                order.getTotalAmount(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );

        for (int i = 0; i < order.getItems().size(); i++) {

            OrderItem item = order.getItems().get(i);

            OrderItemJpaEntity itemEntity = new OrderItemJpaEntity(
                    item.getId(),
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    i
            );

            entity.addItem(itemEntity);
        }

        return entity;
    }

    public Order toDomain(OrderJpaEntity entity) {

        List<OrderItem> items = entity.getItems()
                .stream()
                .map(item -> OrderItem.reconstitute(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .toList();

        return Order.reconstitute(
                entity.getId(),
                entity.getCustomerId(),
                items,
                OrderStatus.valueOf(entity.getStatus().name()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getVersion()
        );
    }
}
