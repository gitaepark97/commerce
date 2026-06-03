package com.hugo.commerce.domain.application;

import com.hugo.commerce.domain.model.Cart;
import com.hugo.commerce.domain.model.CartItem;
import com.hugo.commerce.domain.model.CartItemDetail;
import com.hugo.commerce.domain.port.CartItemRepository;
import com.hugo.commerce.support.error.CoreException;
import com.hugo.commerce.support.error.ErrorType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Transactional(readOnly = true)
@Component
class CartFinder {

    private final CartItemRepository cartItemRepository;
    private final ProductFinder productFinder;

    CartItem findCartItem(Long userId, Long cartItemId) {
        // 존재 여부를 노출하지 않기 위해 NOT_FOUND로 통일
        return cartItemRepository.findById(cartItemId)
            .filter(item -> item.userId().equals(userId))
            .orElseThrow(() -> new CoreException(ErrorType.NOT_FOUND));
    }

    Cart findCart(Long userId) {
        var items = cartItemRepository.findByUserId(userId);
        return assembleCart(userId, items);
    }

    List<CartItemDetail> findCartItems(Long userId, List<Long> cartItemIds) {
        var items = cartItemRepository.findByIds(cartItemIds);
        // 존재 여부를 노출하지 않기 위해 NOT_FOUND로 통일 (개수 불일치 = 일부 항목 없음)
        if (items.size() != cartItemIds.size() || items.stream().anyMatch(item -> !item.userId().equals(userId))) {
            throw new CoreException(ErrorType.NOT_FOUND);
        }
        return assembleItems(items);
    }

    private Cart assembleCart(Long userId, List<CartItem> items) {
        return new Cart(userId, assembleItems(items));
    }

    private List<CartItemDetail> assembleItems(List<CartItem> items) {
        // 항목별 개별 조회 대신 일괄 조회 후 Map으로 변환해 O(1) 접근
        var productOptions = productFinder.findProductOptionDetails(
                items.stream().map(CartItem::productOptionId).toList()
            )
            .stream()
            .collect(Collectors.toMap(it -> it.option().id(), Function.identity()));

        // 상품 옵션이 삭제되거나 비활성화된 장바구니 항목은 노출하지 않음
        return items.stream()
            .filter(item -> productOptions.containsKey(item.productOptionId()))
            .map(item -> new CartItemDetail(item, productOptions.get(item.productOptionId())))
            .toList();
    }

}
