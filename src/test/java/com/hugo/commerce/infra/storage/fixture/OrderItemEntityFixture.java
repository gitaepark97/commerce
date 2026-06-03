package com.hugo.commerce.infra.storage.fixture;

import com.hugo.commerce.infra.storage.entity.EntityStatus;
import com.hugo.commerce.infra.storage.entity.OrderItemEntity;

import java.math.BigDecimal;

public class OrderItemEntityFixture {

    public static OrderItemEntity create(Long id, Long orderId) {
        return OrderItemEntity.builder()
            .id(id)
            .status(EntityStatus.ACTIVE)
            .orderId(orderId)
            .productId(1L)
            .productName("상품 1")
            .thumbnailUrl("https://example.com/image.jpg")
            .shortDescription("짧은 설명")
            .productOptionId(1L)
            .productOptionName("옵션 1")
            .quantity(2)
            .unitPrice(BigDecimal.valueOf(5000))
            .totalPrice(BigDecimal.valueOf(10000))
            .build();
    }

}
