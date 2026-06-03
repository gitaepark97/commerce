package com.hugo.commerce.domain.port;

import com.hugo.commerce.domain.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    Optional<Order> findById(Long id);

    List<Order> findByUserId(Long userId, Long cursor, int limit);

    Order save(Order order);

}
