package com.hugo.commerce.domain.fake;

import com.hugo.commerce.domain.model.Order;
import com.hugo.commerce.domain.port.OrderRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FakeOrderRepository implements OrderRepository {

    private final Map<Long, Order> store = new HashMap<>();

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Order> findByUserId(Long userId, Long cursor, int limit) {
        return store.values().stream()
            .filter(o -> o.userId().equals(userId))
            .limit(limit)
            .toList();
    }

    @Override
    public Order save(Order order) {
        store.put(order.id(), order);
        return order;
    }

}
