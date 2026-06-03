package com.hugo.commerce.web.controller.v1.response;

import com.hugo.commerce.domain.model.Order;
import com.hugo.commerce.domain.model.OrderStatus;

import java.math.BigDecimal;

public record OrderResponse(
    Long id,
    String name,
    BigDecimal totalPrice,
    OrderStatus status
) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(order.id(), order.name(), order.totalPrice(), order.status());
    }

}
