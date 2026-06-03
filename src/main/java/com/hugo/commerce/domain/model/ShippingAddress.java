package com.hugo.commerce.domain.model;

public record ShippingAddress(
    String recipientName,
    String phoneNumber,
    String zipCode,
    String address,
    String addressDetail
) {

}
