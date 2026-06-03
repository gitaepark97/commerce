package com.hugo.commerce.infra.storage;

import com.hugo.commerce.domain.model.OrderItem;
import com.hugo.commerce.domain.port.OrderItemRepository;
import com.hugo.commerce.infra.storage.entity.OrderItemEntity;
import com.hugo.commerce.infra.storage.repository.OrderItemJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderItemRepositoryImpl implements OrderItemRepository {

    private final OrderItemJpaRepository orderItemJpaRepository;

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        return orderItemJpaRepository.findByOrderId(orderId)
            .stream()
            .map(OrderItemEntity::toDomain)
            .toList();
    }

    @Override
    public List<OrderItem> saveAll(List<OrderItem> items) {
        return orderItemJpaRepository.saveAll(items.stream().map(OrderItemEntity::fromDomain).toList())
            .stream()
            .map(OrderItemEntity::toDomain)
            .toList();
    }

}
