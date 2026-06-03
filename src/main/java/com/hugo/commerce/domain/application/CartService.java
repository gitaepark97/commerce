package com.hugo.commerce.domain.application;

import com.hugo.commerce.domain.application.command.AddCartItem;
import com.hugo.commerce.domain.application.command.ModifyCartItem;
import com.hugo.commerce.domain.model.Cart;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class CartService {

    private final CartFinder cartFinder;
    private final CartManager cartManager;
    private final ProductFinder productFinder;

    public Cart getCart(Long userId) {
        return cartFinder.findCart(userId);
    }

    public void addCartItem(Long userId, AddCartItem command) {
        var option = productFinder.findProductOption(command.productOptionId());
        cartManager.addCartItem(userId, command, option);
    }

    public void modifyCartItem(Long userId, ModifyCartItem command) {
        var cartItem = cartFinder.findCartItem(userId, command.cartItemId());
        var option = productFinder.findProductOption(cartItem.productOptionId());
        cartManager.modifyCartItem(cartItem, command.quantity(), option);
    }

    public void removeCartItem(Long userId, Long cartItemId) {
        // 삭제 전 소유권 검증
        cartFinder.findCartItem(userId, cartItemId);
        cartManager.removeCartItem(cartItemId);
    }

}
