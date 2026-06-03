package com.hugo.commerce.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record OrderDetail(
    Long id,
    String name,
    BigDecimal totalPrice,
    OrderStatus status,
    ShippingAddress shippingAddress,
    List<OrderItem> items
) {

    public OrderDetail(Order order, List<OrderItem> items) {
        this(
            order.id(),
            order.name(),
            order.totalPrice(),
            order.status(),
            order.shippingAddress(),
            items
        );
    }

}
