package com.hugo.commerce.domain.application.command;

import com.hugo.commerce.domain.model.ShippingAddress;

import java.util.List;

public record CreateOrder(
    List<Long> cartItemIds,
    ShippingAddress shippingAddress
) {

}
