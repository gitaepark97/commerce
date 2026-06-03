package com.hugo.commerce.infra.storage.entity;

import com.hugo.commerce.domain.model.ShippingAddress;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class ShippingAddressEmbeddable {

    private String recipientName;
    private String phoneNumber;
    private String zipCode;
    private String address;
    private String addressDetail;

    public ShippingAddress toDomain() {
        return new ShippingAddress(recipientName, phoneNumber, zipCode, address, addressDetail);
    }

}
