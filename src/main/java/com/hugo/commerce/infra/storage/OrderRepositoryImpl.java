package com.hugo.commerce.infra.storage;

import com.hugo.commerce.domain.model.Order;
import com.hugo.commerce.domain.port.OrderRepository;
import com.hugo.commerce.infra.storage.entity.OrderEntity;
import com.hugo.commerce.infra.storage.repository.OrderJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;

    @Override
    public Optional<Order> findById(Long id) {
        return orderJpaRepository.findById(id).map(OrderEntity::toDomain);
    }

    @Override
    public List<Order> findByUserId(Long userId, Long cursor, int limit) {
        var pageable = PageRequest.of(0, limit);
        var entities = cursor == null
            ? orderJpaRepository.findByUserId(userId, pageable)
            : orderJpaRepository.findByUserIdAndIdLessThan(userId, cursor, pageable);
        return entities.stream().map(OrderEntity::toDomain).toList();
    }

    @Override
    public Order save(Order order) {
        return orderJpaRepository.save(OrderEntity.fromDomain(order)).toDomain();
    }

}
