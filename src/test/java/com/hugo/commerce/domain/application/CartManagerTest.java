package com.hugo.commerce.domain.application;

import com.hugo.commerce.domain.fake.FakeCartItemRepository;
import com.hugo.commerce.domain.fixture.ProductOptionFixture;
import com.hugo.commerce.domain.model.CartItem;
import com.hugo.commerce.support.error.CoreException;
import com.hugo.commerce.support.error.ErrorType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CartManagerTest {

    private CartManager cartManager;
    private FakeCartItemRepository cartItemRepository;

    @BeforeEach
    void setUp() {
        cartItemRepository = new FakeCartItemRepository();
        AtomicLong idSequence = new AtomicLong(1);
        cartManager = new CartManager(idSequence::getAndIncrement, cartItemRepository);
    }

    @Nested
    @DisplayName("addCartItem")
    class AddCartItem {

        @Test
        @DisplayName("장바구니 아이템 추가")
        void addsCartItem() {
            // given
            var option = ProductOptionFixture.create(200L, 100L); // stockQuantity = 100
            var command = new com.hugo.commerce.domain.application.command.AddCartItem(200L, 3);

            // when
            cartManager.addCartItem(10L, command, option);

            // then
            var items = cartItemRepository.findByUserId(10L);
            assertThat(items).hasSize(1);
            assertThat(items.getFirst().productOptionId()).isEqualTo(200L);
            assertThat(items.getFirst().quantity()).isEqualTo(3);
        }

        @Test
        @DisplayName("같은 옵션이 이미 있으면 수량을 합산")
        void mergesQuantity_whenSameOptionAlreadyExists() {
            // given
            cartItemRepository.save(new CartItem(1L, 10L, 100L, 200L, 3));
            var option = ProductOptionFixture.create(200L, 100L); // stockQuantity = 100
            var command = new com.hugo.commerce.domain.application.command.AddCartItem(200L, 2);

            // when
            cartManager.addCartItem(10L, command, option);

            // then
            var items = cartItemRepository.findByUserId(10L);
            assertThat(items).hasSize(1);
            assertThat(items.getFirst().quantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("기존 수량 포함 재고 초과 시 INSUFFICIENT_STOCK 예외 발생")
        void throwsInsufficientStock_whenTotalQuantityExceedsStock() {
            // given
            cartItemRepository.save(new CartItem(1L, 10L, 100L, 200L, 98));
            var option = ProductOptionFixture.create(200L, 100L); // stockQuantity = 100
            var command = new com.hugo.commerce.domain.application.command.AddCartItem(200L, 5);

            // when & then
            assertThatThrownBy(() -> cartManager.addCartItem(10L, command, option))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.INSUFFICIENT_STOCK));
        }

    }

    @Nested
    @DisplayName("modifyCartItem")
    class ModifyCartItem {

        @Test
        @DisplayName("장바구니 아이템 수량 수정")
        void modifiesCartItemQuantity() {
            // given
            var cartItem = new CartItem(1L, 10L, 100L, 200L, 3);
            cartItemRepository.save(cartItem);
            var option = ProductOptionFixture.create(200L, 100L); // stockQuantity = 100

            // when
            cartManager.modifyCartItem(cartItem, 5, option);

            // then
            assertThat(cartItemRepository.findByUserId(10L).getFirst().quantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("재고 초과 수량으로 수정 시 INSUFFICIENT_STOCK 예외 발생")
        void throwsInsufficientStock_whenQuantityExceedsStock() {
            // given
            var cartItem = new CartItem(1L, 10L, 100L, 200L, 3);
            cartItemRepository.save(cartItem);
            var option = ProductOptionFixture.create(200L, 100L); // stockQuantity = 100

            // when & then
            assertThatThrownBy(() -> cartManager.modifyCartItem(cartItem, 999, option))
                .isInstanceOf(CoreException.class)
                .satisfies(e -> assertThat(((CoreException) e).getErrorType()).isEqualTo(ErrorType.INSUFFICIENT_STOCK));
        }

    }

    @Nested
    @DisplayName("removeCartItem")
    class RemoveCartItem {

        @Test
        @DisplayName("장바구니 아이템 단건 삭제")
        void removesCartItem() {
            // given
            cartItemRepository.save(new CartItem(1L, 10L, 100L, 200L, 3));

            // when
            cartManager.removeCartItem(1L);

            // then
            assertThat(cartItemRepository.findByUserId(10L)).isEmpty();
        }

    }

    @Nested
    @DisplayName("removeCartItems")
    class RemoveCartItems {

        @Test
        @DisplayName("장바구니 아이템 복수 삭제")
        void removesCartItems() {
            // given
            cartItemRepository.save(new CartItem(1L, 10L, 100L, 200L, 3));
            cartItemRepository.save(new CartItem(2L, 10L, 100L, 201L, 1));

            // when
            cartManager.removeCartItems(List.of(1L, 2L));

            // then
            assertThat(cartItemRepository.findByUserId(10L)).isEmpty();
        }

    }

}
