package com.hugo.commerce.domain.model;

import java.math.BigDecimal;

public record OrderItem(
    Long id,
    Long orderId,
    Long productId,
    String productName,
    String thumbnailUrl,
    String shortDescription,
    Long productOptionId,
    String productOptionName,
    int quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice
) {

    public OrderItem(Long id, Long orderId, ProductOptionDetail productOption, int quantity, BigDecimal unitPrice, BigDecimal totalPrice) {
        this(
            id,
            orderId,
            productOption.option().productId(),
            productOption.product().name(),
            productOption.product().thumbnailUrl(),
            productOption.product().shortDescription(),
            productOption.option().id(),
            productOption.option().name(),
            quantity,
            unitPrice,
            totalPrice
        );
    }

}
