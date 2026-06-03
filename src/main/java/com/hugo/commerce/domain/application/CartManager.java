package com.hugo.commerce.domain.application;

import com.hugo.commerce.domain.application.command.AddCartItem;
import com.hugo.commerce.domain.model.CartItem;
import com.hugo.commerce.domain.model.ProductOption;
import com.hugo.commerce.domain.port.CartItemRepository;
import com.hugo.commerce.support.provider.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Transactional
@Component
class CartManager {

    private final IdGenerator idGenerator;
    private final CartItemRepository cartItemRepository;

    void addCartItem(Long userId, AddCartItem command, ProductOption option) {
        var existing = cartItemRepository.findByUserIdAndProductOptionId(userId, command.productOptionId());
        var existingQuantity = existing.map(CartItem::quantity).orElse(0);
        // 장바구니에 이미 담긴 수량까지 포함해야 실제 보유 재고와 비교할 수 있음
        option.validateStock(existingQuantity + command.quantity());
        // 동일 옵션을 다시 담으면 새 항목 대신 기존 수량에 합산
        if (existing.isPresent()) {
            cartItemRepository.save(existing.get().applyQuantity(existingQuantity + command.quantity()));
        } else {
            cartItemRepository.save(new CartItem(idGenerator.generate(), userId, option.productId(), command.productOptionId(), command.quantity()));
        }
    }

    void modifyCartItem(CartItem cartItem, int quantity, ProductOption option) {
        option.validateStock(quantity);
        cartItemRepository.save(cartItem.applyQuantity(quantity));
    }

    void removeCartItem(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    void removeCartItems(List<Long> cartItemIds) {
        cartItemRepository.deleteByIds(cartItemIds);
    }

}
