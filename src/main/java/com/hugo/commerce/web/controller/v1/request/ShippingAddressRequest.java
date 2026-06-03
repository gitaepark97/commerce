package com.hugo.commerce.web.controller.v1.request;

import com.hugo.commerce.domain.model.ShippingAddress;
import jakarta.validation.constraints.NotBlank;

public record ShippingAddressRequest(
    @NotBlank String recipientName,
    @NotBlank String phoneNumber,
    @NotBlank String zipCode,
    @NotBlank String address,
    @NotBlank String addressDetail
) {

    public ShippingAddress toModel() {
        return new ShippingAddress(recipientName, phoneNumber, zipCode, address, addressDetail);
    }

}
