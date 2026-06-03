package com.hugo.commerce.infra.storage.entity;

import com.hugo.commerce.domain.model.OrderItem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "order_item")
public class OrderItemEntity extends BaseEntity {

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private String thumbnailUrl;

    @Column(nullable = false)
    private String shortDescription;

    @Column(nullable = false)
    private Long productOptionId;

    @Column(nullable = false)
    private String productOptionName;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    public static OrderItemEntity fromDomain(OrderItem item) {
        return OrderItemEntity.builder()
            .id(item.id())
            .status(EntityStatus.ACTIVE)
            .orderId(item.orderId())
            .productId(item.productId())
            .productName(item.productName())
            .thumbnailUrl(item.thumbnailUrl())
            .shortDescription(item.shortDescription())
            .productOptionId(item.productOptionId())
            .productOptionName(item.productOptionName())
            .quantity(item.quantity())
            .unitPrice(item.unitPrice())
            .totalPrice(item.totalPrice())
            .build();
    }

    public OrderItem toDomain() {
        return new OrderItem(id, orderId, productId, productName, thumbnailUrl, shortDescription,
            productOptionId, productOptionName, quantity, unitPrice, totalPrice);
    }

}
