package com.hugo.commerce.domain.port;

import com.hugo.commerce.domain.model.OrderItem;

import java.util.List;

public interface OrderItemRepository {

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> saveAll(List<OrderItem> items);

}
