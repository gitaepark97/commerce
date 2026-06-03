package com.hugo.commerce.web.controller.v1;

import com.hugo.commerce.domain.application.OrderService;
import com.hugo.commerce.support.Page;
import com.hugo.commerce.support.PageParam;
import com.hugo.commerce.support.auth.User;
import com.hugo.commerce.support.response.ApiResponse;
import com.hugo.commerce.web.controller.v1.request.CreateOrderRequest;
import com.hugo.commerce.web.controller.v1.response.OrderDetailResponse;
import com.hugo.commerce.web.controller.v1.response.OrderIdResponse;
import com.hugo.commerce.web.controller.v1.response.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/orders")
class OrderController {

    private final OrderService orderService;

    @GetMapping
    ApiResponse<Page<OrderResponse>> getOrders(
        User user,
        @RequestParam(required = false) Long cursor,
        @RequestParam(required = false) Integer size
    ) {
        var pageParam = new PageParam(cursor, size);
        return ApiResponse.success(orderService.getOrders(user.id(), pageParam).map(OrderResponse::from));
    }

    @GetMapping("/{orderId}")
    ApiResponse<OrderDetailResponse> getOrderDetail(User user, @PathVariable Long orderId) {
        return ApiResponse.success(OrderDetailResponse.from(orderService.getOrderDetail(user.id(), orderId)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<OrderIdResponse> createOrder(User user, @Valid @RequestBody CreateOrderRequest request) {
        var orderId = orderService.createOrder(user.id(), request.toCommand());
        return ApiResponse.success(new OrderIdResponse(orderId));
    }

    @PostMapping("/{orderId}/cancel")
    ApiResponse<Void> cancelOrder(User user, @PathVariable Long orderId) {
        orderService.cancelOrder(user.id(), orderId);
        return ApiResponse.success();
    }

}
