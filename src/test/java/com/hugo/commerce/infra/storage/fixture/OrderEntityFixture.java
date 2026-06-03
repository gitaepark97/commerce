package com.hugo.commerce.infra.storage.fixture;

import com.hugo.commerce.domain.model.OrderStatus;
import com.hugo.commerce.infra.storage.entity.EntityStatus;
import com.hugo.commerce.infra.storage.entity.OrderEntity;
import com.hugo.commerce.infra.storage.entity.ShippingAddressEmbeddable;

import java.math.BigDecimal;

public class OrderEntityFixture {

    private static final ShippingAddressEmbeddable DEFAULT_ADDRESS =
        new ShippingAddressEmbeddable("홍길동", "010-1234-5678", "12345", "서울시 강남구", "101호");

    public static OrderEntity created(Long id, Long userId) {
        return OrderEntity.builder()
            .id(id)
            .status(EntityStatus.ACTIVE)
            .userId(userId)
            .name("상품 1")
            .totalPrice(BigDecimal.valueOf(10000))
            .orderStatus(OrderStatus.CREATED)
            .shippingAddress(DEFAULT_ADDRESS)
            .build();
    }

    public static OrderEntity paid(Long id, Long userId) {
        return OrderEntity.builder()
            .id(id)
            .status(EntityStatus.ACTIVE)
            .userId(userId)
            .name("상품 1")
            .totalPrice(BigDecimal.valueOf(10000))
            .orderStatus(OrderStatus.PAID)
            .shippingAddress(DEFAULT_ADDRESS)
            .build();
    }

}
