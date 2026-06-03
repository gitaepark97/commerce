package com.hugo.commerce.web.controller.v1.request;

import com.hugo.commerce.domain.application.command.CreateOrder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(
    @NotEmpty List<Long> cartItemIds,
    @NotNull @Valid ShippingAddressRequest shippingAddress
) {

    public CreateOrder toCommand() {
        return new CreateOrder(cartItemIds, shippingAddress.toModel());
    }

}
