package com.hugo.commerce.domain.fixture;

import com.hugo.commerce.domain.model.Order;
import com.hugo.commerce.domain.model.OrderStatus;
import com.hugo.commerce.domain.model.ShippingAddress;

import java.math.BigDecimal;

public class OrderFixture {

    private static final ShippingAddress DEFAULT_ADDRESS = new ShippingAddress(
        "홍길동", "010-1234-5678", "12345", "서울시 강남구", "101호"
    );

    public static Order create(Long id, Long userId) {
        return new Order(id, userId, "상품 1", BigDecimal.valueOf(10000), DEFAULT_ADDRESS);
    }

    public static Order paid(Long id, Long userId) {
        return new Order(id, userId, "상품 1", BigDecimal.valueOf(10000), OrderStatus.PAID, DEFAULT_ADDRESS);
    }

    public static ShippingAddress defaultAddress() {
        return DEFAULT_ADDRESS;
    }

}
