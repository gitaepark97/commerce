package com.hugo.commerce.domain.application;

import com.hugo.commerce.domain.application.command.CreateOrder;
import com.hugo.commerce.domain.model.Order;
import com.hugo.commerce.domain.model.OrderDetail;
import com.hugo.commerce.support.Page;
import com.hugo.commerce.support.PageParam;
import com.hugo.commerce.support.error.CoreException;
import com.hugo.commerce.support.error.ErrorType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class OrderService {

    private final CartFinder cartFinder;
    private final OrderFinder orderFinder;
    private final OrderManager orderManager;

    public Page<Order> getOrders(Long userId, PageParam pageParam) {
        return orderFinder.findOrders(userId, pageParam);
    }

    public OrderDetail getOrderDetail(Long userId, Long orderId) {
        return orderFinder.findOrderDetail(orderId, userId);
    }

    public Long createOrder(Long userId, CreateOrder command) {
        var cartItems = cartFinder.findCartItems(userId, command.cartItemIds());
        // 요청 항목 수와 조립된 항목 수가 다르면 일부 상품이 비활성화/삭제된 것
        if (cartItems.size() != command.cartItemIds().size()) {
            throw new CoreException(ErrorType.PRODUCT_UNAVAILABLE);
        }
        cartItems.forEach(item -> item.productOption().option().validateStock(item.quantity()));
        return orderManager.createOrder(userId, command, cartItems);
    }

    public void cancelOrder(Long userId, Long orderId) {
        orderManager.cancelOrder(orderId, userId);
    }

}
