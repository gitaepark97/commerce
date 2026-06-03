package com.hugo.commerce.domain.application;

import com.hugo.commerce.domain.application.command.CreateOrder;
import com.hugo.commerce.domain.model.CartItemDetail;
import com.hugo.commerce.domain.model.Order;
import com.hugo.commerce.domain.model.OrderItem;
import com.hugo.commerce.domain.model.OrderStatus;
import com.hugo.commerce.domain.port.OrderItemRepository;
import com.hugo.commerce.domain.port.OrderRepository;
import com.hugo.commerce.support.error.CoreException;
import com.hugo.commerce.support.error.ErrorType;
import com.hugo.commerce.support.provider.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
@Transactional
@Component
class OrderManager {

    private final IdGenerator idGenerator;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartManager cartManager;

    Long createOrder(Long userId, CreateOrder command, List<CartItemDetail> cartItems) {
        var orderId = idGenerator.generate();

        var orderItems = cartItems.stream()
            .map(item -> {
                var unitPrice = item.productOption().option().price().discountedPrice();
                var totalPrice = unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
                return new OrderItem(idGenerator.generate(), orderId, item.productOption(), item.quantity(), unitPrice, totalPrice);
            })
            .toList();

        var totalPrice = orderItems.stream()
            .map(OrderItem::totalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var order = new Order(orderId, userId, buildOrderName(orderItems), totalPrice, command.shippingAddress());
        orderRepository.save(order);
        orderItemRepository.saveAll(orderItems);
        cartManager.removeCartItems(cartItems.stream().map(CartItemDetail::id).toList());

        return orderId;
    }

    void cancelOrder(Long orderId, Long userId) {
        // 존재 여부를 노출하지 않기 위해 NOT_FOUND로 통일
        var order = orderRepository.findById(orderId)
            .filter(o -> o.userId().equals(userId))
            .orElseThrow(() -> new CoreException(ErrorType.NOT_FOUND));
        // PAID 이후 상태에서는 취소 불가 (결제 취소 흐름 별도 처리)
        if (order.status() != OrderStatus.CREATED) {
            throw new CoreException(ErrorType.ORDER_NOT_CANCELLABLE);
        }
        orderRepository.save(order.cancel());
    }

    private String buildOrderName(List<OrderItem> items) {
        if (items.size() == 1) return items.getFirst().productName();
        return items.getFirst().productName() + " 외 " + (items.size() - 1) + "건";
    }

}
