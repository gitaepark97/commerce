package com.hugo.commerce.domain.fake;

import com.hugo.commerce.domain.model.CartItem;
import com.hugo.commerce.domain.port.CartItemRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FakeCartItemRepository implements CartItemRepository {

    private final Map<Long, CartItem> store = new HashMap<>();

    @Override
    public Optional<CartItem> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<CartItem> findByUserIdAndProductOptionId(Long userId, Long productOptionId) {
        return store.values().stream()
            .filter(item -> item.userId().equals(userId) && item.productOptionId().equals(productOptionId))
            .findFirst();
    }

    @Override
    public List<CartItem> findByUserId(Long userId) {
        return store.values().stream()
            .filter(item -> item.userId().equals(userId))
            .toList();
    }

    @Override
    public List<CartItem> findByIds(List<Long> ids) {
        return ids.stream()
            .map(store::get)
            .filter(item -> item != null)
            .toList();
    }

    @Override
    public CartItem save(CartItem cartItem) {
        store.put(cartItem.id(), cartItem);
        return cartItem;
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        ids.forEach(store::remove);
    }

}
