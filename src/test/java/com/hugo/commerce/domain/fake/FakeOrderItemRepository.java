package com.hugo.commerce.domain.fake;

import com.hugo.commerce.domain.model.OrderItem;
import com.hugo.commerce.domain.port.OrderItemRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FakeOrderItemRepository implements OrderItemRepository {

    private final Map<Long, List<OrderItem>> store = new HashMap<>();

    @Override
    public List<OrderItem> findByOrderId(Long orderId) {
        return store.getOrDefault(orderId, List.of());
    }

    @Override
    public List<OrderItem> saveAll(List<OrderItem> items) {
        items.forEach(item -> store.computeIfAbsent(item.orderId(), k -> new ArrayList<>()).add(item));
        return items;
    }

}
