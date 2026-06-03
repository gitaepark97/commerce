package com.hugo.commerce.infra.storage.entity;

import com.hugo.commerce.domain.model.Order;
import com.hugo.commerce.domain.model.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "orders")
public class OrderEntity extends BaseEntity {

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus orderStatus;

    @Embedded
    private ShippingAddressEmbeddable shippingAddress;

    public static OrderEntity fromDomain(Order order) {
        return OrderEntity.builder()
            .id(order.id())
            .status(EntityStatus.ACTIVE)
            .userId(order.userId())
            .name(order.name())
            .totalPrice(order.totalPrice())
            .orderStatus(order.status())
            .shippingAddress(new ShippingAddressEmbeddable(
                order.shippingAddress().recipientName(),
                order.shippingAddress().phoneNumber(),
                order.shippingAddress().zipCode(),
                order.shippingAddress().address(),
                order.shippingAddress().addressDetail()
            ))
            .build();
    }

    public Order toDomain() {
        return new Order(id, userId, name, totalPrice, orderStatus, shippingAddress.toDomain());
    }

}
