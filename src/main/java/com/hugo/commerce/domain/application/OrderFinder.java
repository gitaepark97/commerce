package com.hugo.commerce.domain.application;

import com.hugo.commerce.domain.model.Order;
import com.hugo.commerce.domain.model.OrderDetail;
import com.hugo.commerce.domain.port.OrderItemRepository;
import com.hugo.commerce.domain.port.OrderRepository;
import com.hugo.commerce.support.Page;
import com.hugo.commerce.support.PageParam;
import com.hugo.commerce.support.error.CoreException;
import com.hugo.commerce.support.error.ErrorType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional(readOnly = true)
@Component
class OrderFinder {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    OrderDetail findOrderDetail(Long orderId, Long userId) {
        var order = findAndValidate(orderId, userId);
        var items = orderItemRepository.findByOrderId(orderId);
        return new OrderDetail(order, items);
    }

    Page<Order> findOrders(Long userId, PageParam pageParam) {
        var orders = orderRepository.findByUserId(userId, pageParam.cursor(), pageParam.size() + 1);
        var hasNext = orders.size() > pageParam.size();
        return new Page<>(orders.stream().limit(pageParam.size()).toList(), hasNext);
    }

    private Order findAndValidate(Long orderId, Long userId) {
        // 존재 여부를 노출하지 않기 위해 NOT_FOUND로 통일
        return orderRepository.findById(orderId)
            .filter(order -> order.userId().equals(userId))
            .orElseThrow(() -> new CoreException(ErrorType.NOT_FOUND));
    }

}
