package com.hugo.commerce.domain.port;

import com.hugo.commerce.domain.model.CartItem;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository {

    Optional<CartItem> findById(Long id);

    Optional<CartItem> findByUserIdAndProductOptionId(Long userId, Long productOptionId);

    List<CartItem> findByUserId(Long userId);

    List<CartItem> findByIds(List<Long> ids);

    CartItem save(CartItem cartItem);

    void deleteById(Long id);

    void deleteByIds(List<Long> ids);

}
