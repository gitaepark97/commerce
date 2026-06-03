package com.hugo.commerce.domain.model;

import java.math.BigDecimal;

public record Order(
    Long id,
    Long userId,
    String name,
    BigDecimal totalPrice,
    OrderStatus status,
    ShippingAddress shippingAddress
) {

    public Order(Long id, Long userId, String name, BigDecimal totalPrice, ShippingAddress shippingAddress) {
        this(id, userId, name, totalPrice, OrderStatus.CREATED, shippingAddress);
    }

    public Order cancel() {
        return new Order(id, userId, name, totalPrice, OrderStatus.CANCELLED, shippingAddress);
    }

}
