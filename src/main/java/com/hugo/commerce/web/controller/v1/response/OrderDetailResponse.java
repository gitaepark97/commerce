package com.hugo.commerce.web.controller.v1.response;

import com.hugo.commerce.domain.model.OrderDetail;
import com.hugo.commerce.domain.model.OrderItem;
import com.hugo.commerce.domain.model.OrderStatus;
import com.hugo.commerce.domain.model.ShippingAddress;

import java.math.BigDecimal;
import java.util.List;

public record OrderDetailResponse(
    Long id,
    String name,
    BigDecimal totalPrice,
    OrderStatus status,
    ShippingAddressResponse shippingAddress,
    List<OrderItemResponse> items
) {

    public record ShippingAddressResponse(
        String recipientName,
        String phoneNumber,
        String zipCode,
        String address,
        String addressDetail
    ) {

        static ShippingAddressResponse from(ShippingAddress address) {
            return new ShippingAddressResponse(
                address.recipientName(),
                address.phoneNumber(),
                address.zipCode(),
                address.address(),
                address.addressDetail()
            );
        }

    }

    public record OrderItemResponse(
        Long id,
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

        static OrderItemResponse from(OrderItem item) {
            return new OrderItemResponse(
                item.id(),
                item.productId(),
                item.productName(),
                item.thumbnailUrl(),
                item.shortDescription(),
                item.productOptionId(),
                item.productOptionName(),
                item.quantity(),
                item.unitPrice(),
                item.totalPrice()
            );
        }

    }

    public static OrderDetailResponse from(OrderDetail detail) {
        return new OrderDetailResponse(
            detail.id(),
            detail.name(),
            detail.totalPrice(),
            detail.status(),
            ShippingAddressResponse.from(detail.shippingAddress()),
            detail.items().stream().map(OrderItemResponse::from).toList()
        );
    }

}
