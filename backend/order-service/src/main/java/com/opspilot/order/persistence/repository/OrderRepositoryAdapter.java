
package com.opspilot.order.persistence.repository;

import com.opspilot.order.entity.Order;
import com.opspilot.order.persistence.entity.OrderJpaEntity;
import com.opspilot.order.persistence.mapper.OrderPersistenceMapper;
import com.opspilot.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Objects;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional
public class OrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository springDataRepository;
    private final OrderPersistenceMapper mapper;

    @Override
    public Order save(Order order) {

        Optional<OrderJpaEntity> existing =
                springDataRepository.findByIdWithItems(order.getId());

        OrderJpaEntity entity;

        if (existing.isEmpty()) {
            entity = mapper.toEntity(order);
        } else {
            entity = existing.get();

            if (!Objects.equals(order.getVersion(), entity.getVersion())) {
                throw new ObjectOptimisticLockingFailureException(
                        OrderJpaEntity.class,
                        order.getId()
                );
            }

            entity.updateStatus(
                    com.opspilot.order.persistence.entity.OrderStatusJpa
                            .valueOf(order.getStatus().name()),
                    order.getUpdatedAt()
            );
        }

        OrderJpaEntity saved =
                springDataRepository.saveAndFlush(entity);

        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(UUID orderId) {

        return springDataRepository.findByIdWithItems(orderId)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Order> findByCustomerId(
            UUID customerId,
            Pageable pageable) {

        return springDataRepository
                .findByCustomerId(customerId, pageable)
                .map(mapper::toDomain);
    }
}
